package cl.mantenimiento.catastro.model.inventario;
import jakarta.persistence.*; import java.math.BigDecimal;
@Entity @Table(name="repuesto_proveedor", uniqueConstraints=@UniqueConstraint(name="uk_repuesto_proveedor",columnNames={"repuesto_id","proveedor_id"}))
public class RepuestoProveedor {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(optional=false,fetch=FetchType.LAZY) @JoinColumn(name="repuesto_id",nullable=false) private Repuesto repuesto;
 @ManyToOne(optional=false,fetch=FetchType.LAZY) @JoinColumn(name="proveedor_id",nullable=false) private Proveedor proveedor;
 @Column(name="codigo_proveedor",length=80) private String codigoProveedor;
 @Column(name="precio_compra",nullable=false,precision=14,scale=2) private BigDecimal precioCompra;
 @Column(name="plazo_entrega_dias") private Integer plazoEntregaDias;
 @Column(name="proveedor_principal",nullable=false) private boolean proveedorPrincipal;
 public Long getId(){return id;} public Repuesto getRepuesto(){return repuesto;} public void setRepuesto(Repuesto v){repuesto=v;} public Proveedor getProveedor(){return proveedor;} public void setProveedor(Proveedor v){proveedor=v;}
 public String getCodigoProveedor(){return codigoProveedor;} public void setCodigoProveedor(String v){codigoProveedor=v;} public BigDecimal getPrecioCompra(){return precioCompra;} public void setPrecioCompra(BigDecimal v){precioCompra=v;}
 public Integer getPlazoEntregaDias(){return plazoEntregaDias;} public void setPlazoEntregaDias(Integer v){plazoEntregaDias=v;} public boolean isProveedorPrincipal(){return proveedorPrincipal;} public void setProveedorPrincipal(boolean v){proveedorPrincipal=v;}
}
