package cl.mantenimiento.catastro.service;

import cl.mantenimiento.catastro.dto.EquipoRequest;
import cl.mantenimiento.catastro.model.Criticidad;
import cl.mantenimiento.catastro.model.Equipo;
import cl.mantenimiento.catastro.model.EstadoEquipo;
import cl.mantenimiento.catastro.repository.EquipoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EquipoServiceTest {

    @Mock
    private EquipoRepository repository;

    @InjectMocks
    private EquipoService service;

    private EquipoRequest request;

    @BeforeEach
    void setUp() {
        request = new EquipoRequest(
            "EQ-001", "Compresor", "Equipo principal", "Atlas", "X10",
            "SN-123", null, Criticidad.ALTA, EstadoEquipo.OPERATIVO,
            "Taller central", "No exponer a humedad"
        );
    }

    @Test
    @DisplayName("Debe crear un equipo con datos válidos")
    void crear_Exito() {
        when(repository.existsByCodigoIgnoreCase("EQ-001")).thenReturn(false);
        when(repository.save(any(Equipo.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Equipo resultado = service.crear(request);

        assertEquals("EQ-001", resultado.getCodigo());
        assertEquals("Compresor", resultado.getNombre());
        assertEquals(EstadoEquipo.OPERATIVO, resultado.getEstado());
        verify(repository).save(any(Equipo.class));
    }

    @Test
    @DisplayName("Debe rechazar la creación si el código ya existe")
    void crear_CodigoDuplicado_Conflict() {
        when(repository.existsByCodigoIgnoreCase("EQ-001")).thenReturn(true);

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
            () -> service.crear(request));

        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("Debe actualizar un equipo existente")
    void actualizar_Exito() {
        Equipo equipo = new Equipo();
        equipo.setCodigo("ANTIGUO");
        when(repository.findById(7L)).thenReturn(Optional.of(equipo));
        when(repository.existsByCodigoIgnoreCaseAndIdNot("EQ-001", 7L)).thenReturn(false);
        when(repository.save(equipo)).thenReturn(equipo);

        Equipo resultado = service.actualizar(7L, request);

        assertEquals("EQ-001", resultado.getCodigo());
        assertEquals("Taller central", resultado.getUbicacion());
        verify(repository).save(equipo);
    }

    @Test
    @DisplayName("Debe lanzar 404 si el equipo a actualizar no existe")
    void actualizar_NoExiste_NotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
            () -> service.actualizar(99L, request));

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
    }

    @Test
    @DisplayName("Debe cambiar el estado de un equipo")
    void cambiarEstado_Exito() {
        Equipo equipo = new Equipo();
        when(repository.findById(3L)).thenReturn(Optional.of(equipo));
        when(repository.save(equipo)).thenReturn(equipo);

        Equipo resultado = service.cambiarEstado(3L, EstadoEquipo.DETENIDO);

        assertEquals(EstadoEquipo.DETENIDO, resultado.getEstado());
        verify(repository).save(equipo);
    }
}
