package cl.mantenimiento.catastro.model.inventario;

import jakarta.persistence.*;
import org.hibernate.annotations.Check;
import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Entity
@Table(name="repuestos", uniqueConstraints=@UniqueConstraint(name="uk_repuestos_codigo", columnNames="codigo"))
@Check(constraints="stock_actual >= 0 AND stock_minimo >= 0 AND stock_maximo >= stock_minimo")
public class Repuesto {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false,length=40) private String codigo;
 @Column(nullable=false,length=140) private String nombre;
 @Column(length=1200) private String descripcion;
 @Column(nullable=false,length=80) private String categoria;
 @Column(name="unidad_medida",nullable=false,length=30) private String unidadMedida;
 @Column(name="stock_actual",nullable=false,precision=14,scale=3) private BigDecimal stockActual=BigDecimal.ZERO;
 @Column(name="stock_minimo",nullable=false,precision=14,scale=3) private BigDecimal stockMinimo=BigDecimal.ZERO;
 @Column(name="stock_maximo",nullable=false,precision=14,scale=3) private BigDecimal stockMaximo=BigDecimal.ZERO;
 @Column(name="precio_referencia",precision=14,scale=2) private BigDecimal precioReferencia;
 @Column(nullable=false) private boolean activo=true;
 @Column(name="creado_en",nullable=false,updatable=false) private OffsetDateTime creadoEn;
 @Column(name="actualizado_en",nullable=false) private OffsetDateTime actualizadoEn;
 @PrePersist void create(){ creadoEn=actualizadoEn=OffsetDateTime.now(); }
 @PreUpdate void update(){ actualizadoEn=OffsetDateTime.now(); }
 public Long getId(){return id;} public String getCodigo(){return codigo;} public void setCodigo(String v){codigo=clean(v);}
 public String getNombre(){return nombre;} public void setNombre(String v){nombre=clean(v);} public String getDescripcion(){return descripcion;} public void setDescripcion(String v){descripcion=blank(v);}
 public String getCategoria(){return categoria;} public void setCategoria(String v){categoria=clean(v);} public String getUnidadMedida(){return unidadMedida;} public void setUnidadMedida(String v){unidadMedida=clean(v);}
 public BigDecimal getStockActual(){return stockActual;} public void setStockActual(BigDecimal v){stockActual=v;} public BigDecimal getStockMinimo(){return stockMinimo;} public void setStockMinimo(BigDecimal v){stockMinimo=v;}
 public BigDecimal getStockMaximo(){return stockMaximo;} public void setStockMaximo(BigDecimal v){stockMaximo=v;} public BigDecimal getPrecioReferencia(){return precioReferencia;} public void setPrecioReferencia(BigDecimal v){precioReferencia=v;}
 public boolean isActivo(){return activo;} public void setActivo(boolean v){activo=v;} public OffsetDateTime getCreadoEn(){return creadoEn;} public OffsetDateTime getActualizadoEn(){return actualizadoEn;}
 private static String clean(String s){return s==null?null:s.trim();} private static String blank(String s){return s==null||s.isBlank()?null:s.trim();}
}
