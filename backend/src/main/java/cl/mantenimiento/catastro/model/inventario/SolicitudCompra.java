package cl.mantenimiento.catastro.model.inventario;
import cl.mantenimiento.catastro.model.Usuario; import jakarta.persistence.*; import java.time.LocalDate; import java.time.OffsetDateTime; import java.util.ArrayList; import java.util.List;
@Entity @Table(name="solicitudes_compra",uniqueConstraints=@UniqueConstraint(name="uk_solicitud_numero",columnNames="numero_solicitud"))
public class SolicitudCompra {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(name="numero_solicitud",nullable=false,length=30) private String numeroSolicitud;
 @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="proveedor_id") private Proveedor proveedor;
 @ManyToOne(optional=false,fetch=FetchType.LAZY) @JoinColumn(name="usuario_solicitante_id",nullable=false) private Usuario solicitante;
 @Enumerated(EnumType.STRING) @Column(nullable=false,length=20) private EstadoSolicitud estado=EstadoSolicitud.PENDIENTE;
 @Column(name="fecha_solicitud",nullable=false) private LocalDate fechaSolicitud;
 @Column(name="fecha_requerida") private LocalDate fechaRequerida;
 @Column(length=1000) private String observaciones;
 @OneToMany(mappedBy="solicitud",cascade=CascadeType.ALL,orphanRemoval=true) private List<DetalleSolicitudCompra> detalles=new ArrayList<>();
 @Column(name="creado_en",nullable=false,updatable=false) private OffsetDateTime creadoEn;
 @PrePersist void create(){creadoEn=OffsetDateTime.now();if(fechaSolicitud==null)fechaSolicitud=LocalDate.now();}
 public Long getId(){return id;} public String getNumeroSolicitud(){return numeroSolicitud;} public void setNumeroSolicitud(String v){numeroSolicitud=v;} public Proveedor getProveedor(){return proveedor;} public void setProveedor(Proveedor v){proveedor=v;}
 public Usuario getSolicitante(){return solicitante;} public void setSolicitante(Usuario v){solicitante=v;} public EstadoSolicitud getEstado(){return estado;} public void setEstado(EstadoSolicitud v){estado=v;}
 public LocalDate getFechaSolicitud(){return fechaSolicitud;} public void setFechaSolicitud(LocalDate v){fechaSolicitud=v;} public LocalDate getFechaRequerida(){return fechaRequerida;} public void setFechaRequerida(LocalDate v){fechaRequerida=v;}
 public String getObservaciones(){return observaciones;} public void setObservaciones(String v){observaciones=v;} public List<DetalleSolicitudCompra> getDetalles(){return detalles;} public OffsetDateTime getCreadoEn(){return creadoEn;}
 public enum EstadoSolicitud { PENDIENTE, APROBADA, RECHAZADA, ENVIADA, RECIBIDA, CANCELADA }
}
