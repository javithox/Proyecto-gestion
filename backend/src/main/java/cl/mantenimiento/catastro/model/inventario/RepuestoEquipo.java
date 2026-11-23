package cl.mantenimiento.catastro.model.inventario;
import cl.mantenimiento.catastro.model.Equipo; import jakarta.persistence.*;
@Entity @Table(name="repuesto_equipo",uniqueConstraints=@UniqueConstraint(name="uk_repuesto_equipo",columnNames={"repuesto_id","equipo_id"}))
public class RepuestoEquipo {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(optional=false,fetch=FetchType.LAZY) @JoinColumn(name="repuesto_id",nullable=false) private Repuesto repuesto;
 @ManyToOne(optional=false,fetch=FetchType.LAZY) @JoinColumn(name="equipo_id",nullable=false) private Equipo equipo;
 @Column(length=300) private String observacion;
 public Long getId(){return id;} public Repuesto getRepuesto(){return repuesto;} public void setRepuesto(Repuesto v){repuesto=v;} public Equipo getEquipo(){return equipo;} public void setEquipo(Equipo v){equipo=v;} public String getObservacion(){return observacion;} public void setObservacion(String v){observacion=v;}
}
