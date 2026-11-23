package cl.mantenimiento.catastro.model.inventario;
import jakarta.persistence.*; import org.hibernate.annotations.Check; import java.math.BigDecimal;
@Entity @Table(name="detalle_solicitud_compra") @Check(constraints="cantidad > 0 AND (precio_unitario IS NULL OR precio_unitario >= 0)")
public class DetalleSolicitudCompra {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(optional=false,fetch=FetchType.LAZY) @JoinColumn(name="solicitud_id",nullable=false) private SolicitudCompra solicitud;
 @ManyToOne(optional=false,fetch=FetchType.LAZY) @JoinColumn(name="repuesto_id",nullable=false) private Repuesto repuesto;
 @Column(nullable=false,precision=14,scale=3) private BigDecimal cantidad;
 @Column(name="precio_unitario",precision=14,scale=2) private BigDecimal precioUnitario;
 public Long getId(){return id;} public SolicitudCompra getSolicitud(){return solicitud;} public void setSolicitud(SolicitudCompra v){solicitud=v;} public Repuesto getRepuesto(){return repuesto;} public void setRepuesto(Repuesto v){repuesto=v;}
 public BigDecimal getCantidad(){return cantidad;} public void setCantidad(BigDecimal v){cantidad=v;} public BigDecimal getPrecioUnitario(){return precioUnitario;} public void setPrecioUnitario(BigDecimal v){precioUnitario=v;}
 public BigDecimal getSubtotal(){return precioUnitario==null?BigDecimal.ZERO:precioUnitario.multiply(cantidad);}
}
