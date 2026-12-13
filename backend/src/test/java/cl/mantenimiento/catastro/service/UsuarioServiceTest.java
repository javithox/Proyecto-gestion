package cl.mantenimiento.catastro.service;

import cl.mantenimiento.catastro.model.Usuario;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UsuarioServiceTest {

    private UsuarioService service;

    @BeforeEach
    void setUp() {
        service = new UsuarioService();
    }

    @Test
    @DisplayName("Debe asignar rol JEFE cuando el código contiene JEF")
    void resolverRolPorCodigo_Jefe() {
        assertEquals("JEFE", service.resolverRolPorCodigo("JEF-100"));
    }

    @Test
    @DisplayName("Debe asignar rol MANTENIMIENTO cuando el código contiene MAN")
    void resolverRolPorCodigo_Mantenimiento() {
        assertEquals("MANTENIMIENTO", service.resolverRolPorCodigo("MAN-200"));
    }

    @Test
    @DisplayName("Debe asignar EMPLEADO para código desconocido y manejar código nulo")
    void resolverRolPorCodigo_EmpleadoONulo() {
        assertEquals("EMPLEADO", service.resolverRolPorCodigo("TEC-300"));
        assertEquals("EMPLEADO", service.resolverRolPorCodigo(null));
    }

    @Test
    @DisplayName("Debe preparar el rol de un usuario a partir de su código")
    void prepararUsuario_Exito() {
        Usuario usuario = new Usuario();
        usuario.setCodigoEmpleado("MANT-01");

        service.prepararUsuario(usuario);

        assertEquals("MANTENIMIENTO", usuario.getRol());
    }
}
