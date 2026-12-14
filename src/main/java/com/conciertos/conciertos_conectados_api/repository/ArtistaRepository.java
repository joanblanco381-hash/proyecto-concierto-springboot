package com.conciertos.conciertos_conectados_api.repository;

import com.conciertos.conciertos_conectados_api.entity.Artista;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ArtistaRepository extends JpaRepository<Artista, Long> {

    Optional<Artista> findByNombreIgnoreCase(String nombre);

    boolean existsByNombreIgnoreCase(String nombre);
}
