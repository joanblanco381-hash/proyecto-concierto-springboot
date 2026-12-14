package com.conciertos.conciertos_conectados_api.repository;

import com.conciertos.conciertos_conectados_api.entity.Localidad;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface LocalidadRepository extends JpaRepository<Localidad, Long> {

    List<Localidad> findByEventoIdEvento(Long idEvento);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT l FROM Localidad l JOIN FETCH l.evento WHERE l.idLocalidad = :id")
    Optional<Localidad> findByIdForUpdate(@Param("id") Long id);

    boolean existsByEventoIdEventoAndEntradasDisponiblesGreaterThan(Long idEvento, Integer cantidad);
}
