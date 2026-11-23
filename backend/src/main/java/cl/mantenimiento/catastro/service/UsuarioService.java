package cl.mantenimiento.catastro.service;

import cl.mantenimiento.catastro.model.Usuario;
import org.springframework.stereotype.Service;

@Service
public class UsuarioService {

    public String resolverRolPorCodigo(String codigoEmpleado) {
        if (codigoEmpleado == null) return "EMPLEADO";
        String cod = codigoEmpleado.toUpperCase();

        if (cod.contains("JEF")) {
            return "JEFE";
        } else if (cod.contains("MAN")) {
            return "MANTENIMIENTO";
        } else {
            return "EMPLEADO";
        }
    }

    public void prepararUsuario(Usuario usuario) {
        if (usuario.getCodigoEmpleado() != null) {
            usuario.setRol(resolverRolPorCodigo(usuario.getCodigoEmpleado()));
        }
    }
}