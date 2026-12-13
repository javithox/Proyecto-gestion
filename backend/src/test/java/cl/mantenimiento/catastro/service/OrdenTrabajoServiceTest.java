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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.lang.reflect.Field;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrdenTrabajoServiceTest {

    @Mock
    private OrdenTrabajoRepository ordenTrabajoRepository;

    @Mock
    private EquipoRepository equipoRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private OrdenTrabajoService ordenTrabajoService;

    private Equipo equipoBase;

    @BeforeEach
    void setUp() {
        // Se ejecuta antes de CADA @Test para tener datos limpios
        equipoBase = new Equipo();
        setEntityId(equipoBase, 10L);
        equipoBase.setEstado(EstadoEquipo.OPERATIVO);
    }

    private void setEntityId(Object entity, Long id) {
        try {
            Field field = entity.getClass().getDeclaredField("id");
            field.setAccessible(true);
            field.set(entity, id);
        } catch (ReflectiveOperationException ex) {
            throw new AssertionError("No fue posible asignar el ID de prueba", ex);
        }
    }

    // =========================================================================
    // GRUPO 1: PRUEBAS DE CREACIÓN DE ORDEN DE TRABAJO (crearOrden)
    // =========================================================================
    @Nested
    @DisplayName("Pruebas para crearOrden()")
    class CrearOrdenTests {

        @Test
        @DisplayName("Debe crear OT CORRECTIVA, poner equipo en DETENIDO y generar código OT-")
        void crearOrden_CorrectivaConTecnico_Exito() {
            // ARRANGE
            OrdenTrabajoRequest request = new OrdenTrabajoRequest();
            request.setEquipoId(10L);
            request.setTecnicoId(5L);
            request.setTipo(TipoMantenimiento.CORRECTIVO);
            request.setDescripcion("Falla en bomba hidráulica");
            request.setFechaProgramada(LocalDate.now().plusDays(1));

            Usuario tecnico = new Usuario();
            setEntityId(tecnico, 5L);

            when(equipoRepository.findById(10L)).thenReturn(Optional.of(equipoBase));
            when(usuarioRepository.findById(5L)).thenReturn(Optional.of(tecnico));
            when(ordenTrabajoRepository.save(any(OrdenTrabajo.class))).thenAnswer(inv -> inv.getArgument(0));

            // ACT
            OrdenTrabajo resultado = ordenTrabajoService.crearOrden(request);

            // ASSERT
            assertNotNull(resultado);
            assertTrue(resultado.getCodigo().startsWith("OT-"));
            assertEquals(11, resultado.getCodigo().length()); // "OT-" (3) + 8 chars UUID
            assertEquals(EstadoOT.PENDIENTE, resultado.getEstado());
            assertEquals(tecnico, resultado.getTecnicoAsignado());
            assertEquals(EstadoEquipo.DETENIDO, equipoBase.getEstado());

            verify(equipoRepository, times(1)).save(equipoBase);
            verify(ordenTrabajoRepository, times(1)).save(any(OrdenTrabajo.class));
        }

        @Test
        @DisplayName("Debe crear OT PREVENTIVA y poner equipo en EN_MANTENIMIENTO")
        void crearOrden_PreventivaSinTecnico_Exito() {
            // ARRANGE
            OrdenTrabajoRequest request = new OrdenTrabajoRequest();
            request.setEquipoId(10L);
            request.setTipo(TipoMantenimiento.PREVENTIVO);
            request.setDescripcion("Revisión mensual");

            when(equipoRepository.findById(10L)).thenReturn(Optional.of(equipoBase));
            when(ordenTrabajoRepository.save(any(OrdenTrabajo.class))).thenAnswer(inv -> inv.getArgument(0));

            // ACT
            OrdenTrabajo resultado = ordenTrabajoService.crearOrden(request);

            // ASSERT
            assertEquals(EstadoEquipo.EN_MANTENIMIENTO, equipoBase.getEstado());
            assertNull(resultado.getTecnicoAsignado());
            verify(usuarioRepository, never()).findById(any());
        }

        @Test
        @DisplayName("Debe lanzar 400 BAD_REQUEST cuando equipoId es null")
        void crearOrden_EquipoIdNull_LanzaBadRequest() {
            // ARRANGE
            OrdenTrabajoRequest request = new OrdenTrabajoRequest();
            request.setEquipoId(null);

            // ACT & ASSERT
            ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                    () -> ordenTrabajoService.crearOrden(request));

            assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
            verify(ordenTrabajoRepository, never()).save(any());
        }
    }

    // =========================================================================
    // GRUPO 2: PRUEBAS DE CAMBIO DE ESTADO (actualizarEstado)
    // =========================================================================
    @Nested
    @DisplayName("Pruebas para actualizarEstado()")
    class ActualizarEstadoTests {

        @Test
        @DisplayName("Debe pasar de PENDIENTE a EN_PROCESO y cambiar equipo a EN_MANTENIMIENTO")
        void actualizarEstado_PendienteAEnProceso_Exito() {
            // ARRANGE
            OrdenTrabajo ot = new OrdenTrabajo();
            ot.setId(1L);
            ot.setEstado(EstadoOT.PENDIENTE);
            ot.setEquipo(equipoBase);

            when(ordenTrabajoRepository.findById(1L)).thenReturn(Optional.of(ot));
            when(ordenTrabajoRepository.save(any(OrdenTrabajo.class))).thenAnswer(inv -> inv.getArgument(0));

            // ACT
            OrdenTrabajo resultado = ordenTrabajoService.actualizarEstado(1L, EstadoOT.EN_PROCESO);

            // ASSERT
            assertEquals(EstadoOT.EN_PROCESO, resultado.getEstado());
            assertNull(resultado.getFechaCierre());
            assertEquals(EstadoEquipo.EN_MANTENIMIENTO, equipoBase.getEstado());
            verify(equipoRepository, times(1)).save(equipoBase);
        }

        @Test
        @DisplayName("Debe pasar a COMPLETADA, asignar fechaCierre y dejar equipo OPERATIVO si no hay más OTs activas")
        void actualizarEstado_CompletadaSinOtrasActivas_LiberaEquipo() {
            // ARRANGE
            equipoBase.setEstado(EstadoEquipo.EN_MANTENIMIENTO);
            OrdenTrabajo ot = new OrdenTrabajo();
            ot.setId(1L);
            ot.setEstado(EstadoOT.EN_PROCESO);
            ot.setEquipo(equipoBase);

            when(ordenTrabajoRepository.findById(1L)).thenReturn(Optional.of(ot));
            when(ordenTrabajoRepository.findByEquipoId(10L)).thenReturn(List.of(ot)); // Solo existe esta OT
            when(ordenTrabajoRepository.save(any(OrdenTrabajo.class))).thenAnswer(inv -> inv.getArgument(0));

            // ACT
            OrdenTrabajo resultado = ordenTrabajoService.actualizarEstado(1L, EstadoOT.COMPLETADA);

            // ASSERT
            assertEquals(EstadoOT.COMPLETADA, resultado.getEstado());
            assertNotNull(resultado.getFechaCierre());
            assertEquals(EstadoEquipo.OPERATIVO, equipoBase.getEstado());
            verify(equipoRepository, times(1)).save(equipoBase);
        }

        @Test
        @DisplayName("Debe mantener equipo EN_MANTENIMIENTO al completar OT si existe otra OT activa")
        void actualizarEstado_CompletadaConOtraOtActiva_MantieneEquipoEnMantenimiento() {
            // ARRANGE
            equipoBase.setEstado(EstadoEquipo.EN_MANTENIMIENTO);
            OrdenTrabajo otActual = new OrdenTrabajo();
            otActual.setId(1L);
            otActual.setEstado(EstadoOT.EN_PROCESO);
            otActual.setEquipo(equipoBase);

            OrdenTrabajo otraOtActiva = new OrdenTrabajo();
            otraOtActiva.setId(2L);
            otraOtActiva.setEstado(EstadoOT.PENDIENTE);
            otraOtActiva.setEquipo(equipoBase);

            when(ordenTrabajoRepository.findById(1L)).thenReturn(Optional.of(otActual));
            when(ordenTrabajoRepository.findByEquipoId(10L)).thenReturn(List.of(otActual, otraOtActiva));
            when(ordenTrabajoRepository.save(any(OrdenTrabajo.class))).thenAnswer(inv -> inv.getArgument(0));

            // ACT
            OrdenTrabajo resultado = ordenTrabajoService.actualizarEstado(1L, EstadoOT.COMPLETADA);

            // ASSERT
            assertEquals(EstadoOT.COMPLETADA, resultado.getEstado());
            assertEquals(EstadoEquipo.EN_MANTENIMIENTO, equipoBase.getEstado()); // NO cambia a OPERATIVO
            verify(equipoRepository, never()).save(equipoBase);
        }

        @Test
        @DisplayName("Debe lanzar 409 CONFLICT si intentan modificar una orden ya COMPLETADA")
        void actualizarEstado_OrdenYaCompletada_LanzaConflict() {
            // ARRANGE
            OrdenTrabajo ot = new OrdenTrabajo();
            ot.setId(1L);
            ot.setEstado(EstadoOT.COMPLETADA);

            when(ordenTrabajoRepository.findById(1L)).thenReturn(Optional.of(ot));

            // ACT & ASSERT
            ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                    () -> ordenTrabajoService.actualizarEstado(1L, EstadoOT.EN_PROCESO));

            assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
            verify(ordenTrabajoRepository, never()).save(any());
        }

        @Test
        @DisplayName("Debe lanzar 400 BAD_REQUEST si intentan retroceder de EN_PROCESO a PENDIENTE")
        void actualizarEstado_EnProcesoAPendiente_LanzaBadRequest() {
            // ARRANGE
            OrdenTrabajo ot = new OrdenTrabajo();
            ot.setId(1L);
            ot.setEstado(EstadoOT.EN_PROCESO);

            when(ordenTrabajoRepository.findById(1L)).thenReturn(Optional.of(ot));

            // ACT & ASSERT
            ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                    () -> ordenTrabajoService.actualizarEstado(1L, EstadoOT.PENDIENTE));

            assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
            verify(ordenTrabajoRepository, never()).save(any());
        }

        @Test
        @DisplayName("Debe lanzar 404 NOT_FOUND cuando la orden no existe")
        void actualizarEstado_OrdenNoExiste_LanzaNotFound() {
            // ARRANGE
            when(ordenTrabajoRepository.findById(99L)).thenReturn(Optional.empty());

            // ACT & ASSERT
            ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                    () -> ordenTrabajoService.actualizarEstado(99L, EstadoOT.EN_PROCESO));

            assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
        }
    }
}