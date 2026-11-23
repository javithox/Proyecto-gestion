package cl.mantenimiento.catastro.repository.inventario;
import cl.mantenimiento.catastro.model.inventario.MovimientoInventario; import org.springframework.data.jpa.repository.JpaRepository; import java.util.List;
public interface MovimientoInventarioRepository extends JpaRepository<MovimientoInventario,Long> { List<MovimientoInventario> findTop200ByOrderByFechaMovimientoDesc(); List<MovimientoInventario> findTop200ByRepuesto_IdOrderByFechaMovimientoDesc(Long id); }
