package cl.mantenimiento.catastro.repository.inventario;
import cl.mantenimiento.catastro.model.inventario.SolicitudCompra; import org.springframework.data.jpa.repository.JpaRepository; import java.util.List;
public interface SolicitudCompraRepository extends JpaRepository<SolicitudCompra,Long> { List<SolicitudCompra> findAllByOrderByCreadoEnDesc(); }
