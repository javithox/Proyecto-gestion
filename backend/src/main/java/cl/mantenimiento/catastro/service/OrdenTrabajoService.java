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
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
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
        Equipo equipo = equipoRepository.findById(dto.getEquipoId())
                .orElseThrow(() -> new IllegalArgumentException("Equipo no encontrado"));

        OrdenTrabajo ot = new OrdenTrabajo();
        ot.setCodigo("OT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        ot.setEquipo(equipo);
        ot.setTipo(dto.getTipo());
        ot.setDescripcion(dto.getDescripcion());
        ot.setFechaProgramada(dto.getFechaProgramada());
        ot.setEstado(EstadoOT.PENDIENTE);

        if (dto.getTecnicoId() != null) {
            Usuario tecnico = usuarioRepository.findById(dto.getTecnicoId())
                    .orElseThrow(() -> new IllegalArgumentException("Técnico no encontrado"));
            ot.setTecnicoAsignado(tecnico);
        }

        // Sincronización automática: Cambia el estado del equipo al crear la OT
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
        OrdenTrabajo ot = ordenTrabajoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Orden de trabajo no encontrada"));

        ot.setEstado(nuevoEstado);
        Equipo equipo = ot.getEquipo();

        // Sincronización automática: Cambia el estado del equipo según la evolución de la OT
        if (nuevoEstado == EstadoOT.COMPLETADA || nuevoEstado == EstadoOT.CANCELADA) {
            ot.setFechaCierre(LocalDateTime.now());
            equipo.setEstado(EstadoEquipo.OPERATIVO);
            equipoRepository.save(equipo);
        } else if (nuevoEstado == EstadoOT.EN_PROCESO) {
            equipo.setEstado(EstadoEquipo.EN_MANTENIMIENTO);
            equipoRepository.save(equipo);
        }

        return ordenTrabajoRepository.save(ot);
    }
    @Transactional
    public OrdenTrabajo actualizarEstadoConValidacion(Long otId, EstadoOT nuevoEstado, Usuario usuario) {
        String cod = usuario.getCodigoEmpleado() != null ? usuario.getCodigoEmpleado().toUpperCase() : "";
        boolean esAdminOJefe = "ADMIN".equalsIgnoreCase(usuario.getRol()) || cod.contains("JEF");
        boolean esMantenimiento = cod.contains("MAN") || "MANTENIMIENTO".equalsIgnoreCase(usuario.getRol());

        if (!esAdminOJefe && !esMantenimiento) {
            throw new IllegalStateException("Acceso denegado: Los usuarios 'EMP' solo tienen acceso de lectura.");
        }

        // Procesa el cambio de estado y la sincronización con el equipo
        return actualizarEstado(otId, nuevoEstado);
    }
}