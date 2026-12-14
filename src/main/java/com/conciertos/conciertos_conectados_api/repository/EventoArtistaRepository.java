package com.conciertos.conciertos_conectados_api.repository;

import com.conciertos.conciertos_conectados_api.entity.EventoArtista;
import com.conciertos.conciertos_conectados_api.entity.EventoArtistaId;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EventoArtistaRepository extends JpaRepository<EventoArtista, EventoArtistaId> {

    List<EventoArtista> findByEventoIdEventoOrderByOrdenPresentacionAsc(Long idEvento);

    boolean existsByArtistaIdArtista(Long idArtista);
}
