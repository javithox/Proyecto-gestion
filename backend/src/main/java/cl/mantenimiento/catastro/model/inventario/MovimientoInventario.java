package cl.mantenimiento.catastro.model.inventario;
import cl.mantenimiento.catastro.model.Usuario; import jakarta.persistence.*; import org.hibernate.annotations.Check; import java.math.BigDecimal; import java.time.OffsetDateTime;
@Entity @Table(name="movimientos_inventario") @Check(constraints="cantidad > 0 AND stock_anterior >= 0 AND stock_resultante >= 0")
public class MovimientoInventario {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(optional=false,fetch=FetchType.LAZY) @JoinColumn(name="repuesto_id",nullable=false) private Repuesto repuesto;
 @ManyToOne(optional=false,fetch=FetchType.LAZY) @JoinColumn(name="usuario_id",nullable=false) private Usuario usuario;
 @Enumerated(EnumType.STRING) @Column(name="tipo_movimiento",nullable=false,length=20) private TipoMovimiento tipo;
 @Column(nullable=false,precision=14,scale=3) private BigDecimal cantidad;
 @Column(name="stock_anterior",nullable=false,precision=14,scale=3) private BigDecimal stockAnterior;
 @Column(name="stock_resultante",nullable=false,precision=14,scale=3) private BigDecimal stockResultante;
 @Column(length=100) private String referencia; @Column(length=1000) private String observacion;
 @Column(name="fecha_movimiento",nullable=false) private OffsetDateTime fechaMovimiento;
 @PrePersist void create(){fechaMovimiento=OffsetDateTime.now();}
 public Long getId(){return id;} public Repuesto getRepuesto(){return repuesto;} public void setRepuesto(Repuesto v){repuesto=v;} public Usuario getUsuario(){return usuario;} public void setUsuario(Usuario v){usuario=v;}
 public TipoMovimiento getTipo(){return tipo;} public void setTipo(TipoMovimiento v){tipo=v;} public BigDecimal getCantidad(){return cantidad;} public void setCantidad(BigDecimal v){cantidad=v;}
 public BigDecimal getStockAnterior(){return stockAnterior;} public void setStockAnterior(BigDecimal v){stockAnterior=v;} public BigDecimal getStockResultante(){return stockResultante;} public void setStockResultante(BigDecimal v){stockResultante=v;}
 public String getReferencia(){return referencia;} public void setReferencia(String v){referencia=v;} public String getObservacion(){return observacion;} public void setObservacion(String v){observacion=v;} public OffsetDateTime getFechaMovimiento(){return fechaMovimiento;}
 public enum TipoMovimiento { ENTRADA, SALIDA, AJUSTE }
}
