package cl.mantenimiento.catastro.repository.inventario;

import cl.mantenimiento.catastro.model.inventario.Repuesto;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.util.*;

public interface RepuestoRepository extends JpaRepository<Repuesto, Long> {

    boolean existsByCodigoIgnoreCase(String codigo);
    
    boolean existsByCodigoIgnoreCaseAndIdNot(String codigo, Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select r from Repuesto r where r.id = :id")
    Optional<Repuesto> findByIdForUpdate(@Param("id") Long id);

    @Query("select r from Repuesto r where " +
           "(cast(:q as string) is null or cast(:q as string) = '' or " +
           "lower(r.codigo) like lower(concat('%', cast(:q as string), '%')) or " +
           "lower(r.nombre) like lower(concat('%', cast(:q as string), '%'))) " +
           "order by r.nombre")
    List<Repuesto> buscar(@Param("q") String q);
}