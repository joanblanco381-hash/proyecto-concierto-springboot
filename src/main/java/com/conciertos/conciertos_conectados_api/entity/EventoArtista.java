package com.conciertos.conciertos_conectados_api.entity;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

@Entity
@Table(name = "evento_artistas")
public class EventoArtista {

    @EmbeddedId
    private EventoArtistaId id = new EventoArtistaId();

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId("idEvento")
    @JoinColumn(name = "id_evento", nullable = false)
    private Evento evento;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId("idArtista")
    @JoinColumn(name = "id_artista", nullable = false)
    private Artista artista;

    @Column(name = "orden_presentacion", nullable = false)
    private Short ordenPresentacion;

    @Column(name = "es_principal", nullable = false)
    private Boolean esPrincipal;

    public EventoArtista() {
    }

    @PrePersist
    public void prePersist() {
        if (this.ordenPresentacion == null) {
            this.ordenPresentacion = 1;
        }
        if (this.esPrincipal == null) {
            this.esPrincipal = Boolean.FALSE;
        }
    }

    public EventoArtistaId getId() {
        return id;
    }

    public void setId(EventoArtistaId id) {
        this.id = id;
    }

    public Evento getEvento() {
        return evento;
    }

    public void setEvento(Evento evento) {
        this.evento = evento;
    }

    public Artista getArtista() {
        return artista;
    }

    public void setArtista(Artista artista) {
        this.artista = artista;
    }

    public Short getOrdenPresentacion() {
        return ordenPresentacion;
    }

    public void setOrdenPresentacion(Short ordenPresentacion) {
        this.ordenPresentacion = ordenPresentacion;
    }

    public Boolean getEsPrincipal() {
        return esPrincipal;
    }

    public void setEsPrincipal(Boolean esPrincipal) {
        this.esPrincipal = esPrincipal;
    }
}
