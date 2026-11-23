package cl.mantenimiento.catastro.dto;

import cl.mantenimiento.catastro.model.TipoMantenimiento;
import java.time.LocalDate;

public class OrdenTrabajoRequest {
    private Long equipoId;
    private TipoMantenimiento tipo;
    private String descripcion;
    private Long tecnicoId;
    private LocalDate fechaProgramada;

    public Long getEquipoId() { return equipoId; }
    public void setEquipoId(Long equipoId) { this.equipoId = equipoId; }

    public TipoMantenimiento getTipo() { return tipo; }
    public void setTipo(TipoMantenimiento tipo) { this.tipo = tipo; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public Long getTecnicoId() { return tecnicoId; }
    public void setTecnicoId(Long tecnicoId) { this.tecnicoId = tecnicoId; }

    public LocalDate getFechaProgramada() { return fechaProgramada; }
    public void setFechaProgramada(LocalDate fechaProgramada) { this.fechaProgramada = fechaProgramada; }
}