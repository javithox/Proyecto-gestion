package cl.mantenimiento.catastro.repository.inventario;
import cl.mantenimiento.catastro.model.inventario.Proveedor; import org.springframework.data.jpa.repository.JpaRepository; import java.util.*;
public interface ProveedorRepository extends JpaRepository<Proveedor,Long> { boolean existsByRutIgnoreCase(String rut); boolean existsByRutIgnoreCaseAndIdNot(String rut,Long id); List<Proveedor> findAllByOrderByRazonSocialAsc(); }
