package com.gotham.ingest;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class EventService {

    private final EventoRepository repository;
    private final EventPublisher publisher;

    public EventService(EventoRepository repository, EventPublisher publisher) {
        this.repository = repository;
        this.publisher = publisher;
    }

    @Transactional
    public Evento guardar(Evento evento) {
        if (evento.getTipo() == null || evento.getTipo().isBlank()) {
            throw new IllegalArgumentException("El campo 'tipo' es obligatorio");
        }
        Evento guardado = repository.save(evento);
        publisher.publicar(guardado);
        return guardado;
    }

    public List<Evento> listar() {
        return repository.findAll();
    }
}