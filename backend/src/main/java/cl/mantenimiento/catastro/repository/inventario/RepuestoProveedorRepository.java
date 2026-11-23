package cl.mantenimiento.catastro.repository.inventario;
import cl.mantenimiento.catastro.model.inventario.RepuestoProveedor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
public interface RepuestoProveedorRepository extends JpaRepository<RepuestoProveedor,Long> {
 boolean existsByRepuesto_IdAndProveedor_Id(Long repuestoId,Long proveedorId);
 @Query("select rp from RepuestoProveedor rp join fetch rp.repuesto r join fetch rp.proveedor p order by r.nombre, p.razonSocial")
 List<RepuestoProveedor> listarTodosConRelaciones();
}
