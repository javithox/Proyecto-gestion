package cl.mantenimiento.catastro.repository;

import cl.mantenimiento.catastro.model.EstadoOT;
import cl.mantenimiento.catastro.model.OrdenTrabajo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrdenTrabajoRepository extends JpaRepository<OrdenTrabajo, Long> {
    List<OrdenTrabajo> findByEquipoId(Long equipoId);
    List<OrdenTrabajo> findByEstado(EstadoOT estado);
}