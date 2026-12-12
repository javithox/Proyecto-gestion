package cl.mantenimiento.catastro.service;

import cl.mantenimiento.catastro.dto.OrdenTrabajoRequest;
import cl.mantenimiento.catastro.model.Equipo;
import cl.mantenimiento.catastro.model.EstadoEquipo;
import cl.mantenimiento.catastro.model.EstadoOT;
import cl.mantenimiento.catastro.model.OrdenTrabajo;
import cl.mantenimiento.catastro.model.TipoMantenimiento;
import cl.mantenimiento.catastro.model.Usuario;
import cl.mantenimiento.catastro.repository.EquipoRepository;
import cl.mantenimiento.catastro.repository.OrdenTrabajoRepository;
import cl.mantenimiento.catastro.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Service
public class OrdenTrabajoService {

    private final OrdenTrabajoRepository ordenTrabajoRepository;
    private final EquipoRepository equipoRepository;
    private final UsuarioRepository usuarioRepository;

    public OrdenTrabajoService(OrdenTrabajoRepository ordenTrabajoRepository,
                               EquipoRepository equipoRepository,
                               UsuarioRepository usuarioRepository) {
        this.ordenTrabajoRepository = ordenTrabajoRepository;
        this.equipoRepository = equipoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    public List<OrdenTrabajo> listarTodas() {
        return ordenTrabajoRepository.findAll();
    }

    @Transactional
    public OrdenTrabajo crearOrden(OrdenTrabajoRequest dto) {
        if (dto.getEquipoId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Debes indicar el equipo de la orden.");
        }
        Long equipoId = dto.getEquipoId();
        Equipo equipo = equipoRepository.findById(Objects.requireNonNull(equipoId))
                .orElseThrow(() -> new IllegalArgumentException("Equipo no encontrado"));

        OrdenTrabajo ot = new OrdenTrabajo();
        ot.setCodigo("OT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        ot.setEquipo(equipo);
        ot.setTipo(dto.getTipo());
        ot.setDescripcion(dto.getDescripcion());
        ot.setFechaProgramada(dto.getFechaProgramada());
        ot.setEstado(EstadoOT.PENDIENTE);

        if (dto.getTecnicoId() != null) {
            Long tecnicoId = dto.getTecnicoId();
            Usuario tecnico = usuarioRepository.findById(Objects.requireNonNull(tecnicoId))
                    .orElseThrow(() -> new IllegalArgumentException("Técnico no encontrado"));
            ot.setTecnicoAsignado(tecnico);
        }

        if (dto.getTipo() == TipoMantenimiento.CORRECTIVO) {
            equipo.setEstado(EstadoEquipo.DETENIDO);
        } else {
            equipo.setEstado(EstadoEquipo.EN_MANTENIMIENTO);
        }
        equipoRepository.save(equipo);

        return ordenTrabajoRepository.save(ot);
    }

    @Transactional
    public OrdenTrabajo actualizarEstado(Long id, EstadoOT nuevoEstado) {
        if (id == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Falta el identificador de la orden.");
        }
        Long ordenId = id;
        OrdenTrabajo ot = ordenTrabajoRepository.findById(ordenId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Orden de trabajo no encontrada."));

        EstadoOT estadoActual = ot.getEstado();
        if (estadoActual == nuevoEstado) {
            return ot;
        }

        if (estadoActual == EstadoOT.COMPLETADA || estadoActual == EstadoOT.CANCELADA) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Una orden finalizada no puede cambiar de estado.");
        }

        boolean transicionValida = estadoActual == EstadoOT.PENDIENTE
                || (estadoActual == EstadoOT.EN_PROCESO && nuevoEstado != EstadoOT.PENDIENTE);
        if (!transicionValida) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La transición de estado solicitada no está permitida.");
        }

        ot.setEstado(nuevoEstado);
        Equipo equipo = ot.getEquipo();

        if (nuevoEstado == EstadoOT.COMPLETADA || nuevoEstado == EstadoOT.CANCELADA) {
            ot.setFechaCierre(LocalDateTime.now());
            boolean tieneOtraActiva = ordenTrabajoRepository.findByEquipoId(equipo.getId()).stream()
                    .anyMatch(otra -> !otra.getId().equals(ot.getId())
                            && (otra.getEstado() == EstadoOT.PENDIENTE
                                || otra.getEstado() == EstadoOT.EN_PROCESO));
            if (!tieneOtraActiva) {
                equipo.setEstado(EstadoEquipo.OPERATIVO);
                equipoRepository.save(equipo);
            }
        } else {
            ot.setFechaCierre(null);
            if (nuevoEstado == EstadoOT.EN_PROCESO) {
                equipo.setEstado(EstadoEquipo.EN_MANTENIMIENTO);
                equipoRepository.save(equipo);
            }
        }

        return ordenTrabajoRepository.save(ot);
    }
}