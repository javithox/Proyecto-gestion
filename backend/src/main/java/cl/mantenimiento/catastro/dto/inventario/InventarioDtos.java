package cl.mantenimiento.catastro.dto.inventario;
import jakarta.validation.Valid; import jakarta.validation.constraints.*; import java.math.BigDecimal; import java.time.LocalDate; import java.time.OffsetDateTime; import java.util.List;
public final class InventarioDtos {
 private InventarioDtos(){}
 public record RepuestoRequest(@NotBlank @Size(max=40) String codigo,@NotBlank @Size(max=140) String nombre,@Size(max=1200) String descripcion,@NotBlank @Size(max=80) String categoria,@NotBlank @Size(max=30) String unidadMedida,@NotNull @DecimalMin("0") BigDecimal stockMinimo,@NotNull @DecimalMin("0") BigDecimal stockMaximo,@DecimalMin("0") BigDecimal precioReferencia){}
 public record RepuestoView(Long id,String codigo,String nombre,String descripcion,String categoria,String unidadMedida,BigDecimal stockActual,BigDecimal stockMinimo,BigDecimal stockMaximo,BigDecimal precioReferencia,boolean activo,String nivelStock,OffsetDateTime creadoEn){}
 public record ProveedorRequest(@NotBlank @Size(max=20) String rut,@NotBlank @Size(max=160) String razonSocial,@Size(max=120) String contacto,@Size(max=30) String telefono,@Email @Size(max=160) String correo,@Size(max=300) String direccion){}
 public record ProveedorView(Long id,String rut,String razonSocial,String contacto,String telefono,String correo,String direccion,boolean activo){}
 public record AsociacionRequest(@NotNull Long repuestoId,@NotNull Long proveedorId,@Size(max=80) String codigoProveedor,@NotNull @DecimalMin("0") BigDecimal precioCompra,@Min(0) Integer plazoEntregaDias,boolean proveedorPrincipal){}
 public record AsociacionView(Long id,Long repuestoId,String codigoRepuesto,String nombreRepuesto,Long proveedorId,String proveedor,String codigoProveedor,BigDecimal precioCompra,Integer plazoEntregaDias,boolean proveedorPrincipal){}
 public record MovimientoRequest(@NotNull Long repuestoId,@NotNull Tipo tipo,@NotNull @DecimalMin(value="0") BigDecimal cantidad,@Size(max=100) String referencia,@Size(max=1000) String observacion){}
 public enum Tipo { ENTRADA,SALIDA,AJUSTE }
 public record MovimientoView(Long id,Long repuestoId,String codigoRepuesto,String nombreRepuesto,String usuario,Tipo tipo,BigDecimal cantidad,BigDecimal stockAnterior,BigDecimal stockResultante,String referencia,String observacion,OffsetDateTime fechaMovimiento){}
 public record DetalleRequest(@NotNull Long repuestoId,@NotNull @DecimalMin(value="0.001") BigDecimal cantidad,@DecimalMin("0") BigDecimal precioUnitario){}
 public record SolicitudRequest(Long proveedorId,LocalDate fechaRequerida,@Size(max=1000) String observaciones,@NotEmpty List<@Valid DetalleRequest> detalles){}
 public record DetalleView(Long id,Long repuestoId,String codigoRepuesto,String nombreRepuesto,BigDecimal cantidad,BigDecimal precioUnitario,BigDecimal subtotal){}
 public record SolicitudView(Long id,String numeroSolicitud,Long proveedorId,String proveedor,String solicitante,String estado,LocalDate fechaSolicitud,LocalDate fechaRequerida,String observaciones,List<DetalleView> detalles){}
 public record Resumen(long totalRepuestos,long bajoStock,long agotados,long proveedores,long solicitudesPendientes){}
}
