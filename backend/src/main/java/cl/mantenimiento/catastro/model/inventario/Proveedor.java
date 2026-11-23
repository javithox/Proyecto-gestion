package cl.mantenimiento.catastro.model.inventario;
import jakarta.persistence.*; import java.time.OffsetDateTime;
@Entity @Table(name="proveedores", uniqueConstraints=@UniqueConstraint(name="uk_proveedores_rut",columnNames="rut"))
public class Proveedor {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false,length=20) private String rut;
 @Column(name="razon_social",nullable=false,length=160) private String razonSocial;
 @Column(length=120) private String contacto; @Column(length=30) private String telefono; @Column(length=160) private String correo;
 @Column(length=300) private String direccion; @Column(nullable=false) private boolean activo=true;
 @Column(name="creado_en",nullable=false,updatable=false) private OffsetDateTime creadoEn;
 @PrePersist void create(){creadoEn=OffsetDateTime.now();}
 public Long getId(){return id;} public String getRut(){return rut;} public void setRut(String v){rut=v==null?null:v.trim();}
 public String getRazonSocial(){return razonSocial;} public void setRazonSocial(String v){razonSocial=v==null?null:v.trim();}
 public String getContacto(){return contacto;} public void setContacto(String v){contacto=v;} public String getTelefono(){return telefono;} public void setTelefono(String v){telefono=v;}
 public String getCorreo(){return correo;} public void setCorreo(String v){correo=v;} public String getDireccion(){return direccion;} public void setDireccion(String v){direccion=v;}
 public boolean isActivo(){return activo;} public void setActivo(boolean v){activo=v;} public OffsetDateTime getCreadoEn(){return creadoEn;}
}
