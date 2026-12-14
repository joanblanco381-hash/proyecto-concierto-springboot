package com.conciertos.conciertos_conectados_api.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class EventoArtistaId implements Serializable {

    @Column(name = "id_evento")
    private Long idEvento;

    @Column(name = "id_artista")
    private Long idArtista;

    public EventoArtistaId() {
    }

    public EventoArtistaId(Long idEvento, Long idArtista) {
        this.idEvento = idEvento;
        this.idArtista = idArtista;
    }

    public Long getIdEvento() {
        return idEvento;
    }

    public void setIdEvento(Long idEvento) {
        this.idEvento = idEvento;
    }

    public Long getIdArtista() {
        return idArtista;
    }

    public void setIdArtista(Long idArtista) {
        this.idArtista = idArtista;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof EventoArtistaId that)) {
            return false;
        }
        return Objects.equals(idEvento, that.idEvento) && Objects.equals(idArtista, that.idArtista);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idEvento, idArtista);
    }
}
