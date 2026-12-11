package com.gotham.ingest;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EventServiceTest {

    @Mock
    EventoRepository repository;

    @Mock
    EventPublisher publisher;

    @InjectMocks
    EventService service;

    @Test
    void guardar_conTipoValido_guardaYpublica() {
        Evento evento = new Evento("test", "payload");
        Evento guardado = new Evento("test", "payload");
        guardado.setId(1L);
        when(repository.save(any(Evento.class))).thenReturn(guardado);

        Evento resultado = service.guardar(evento);

        assertEquals(1L, resultado.getId());
        assertEquals("test", resultado.getTipo());
        verify(repository).save(evento);
        verify(publisher).publicar(guardado);
    }

    @Test
    void guardar_sinTipo_lanzaExcepcionYnoPublica() {
        Evento evento = new Evento(null, "payload");

        assertThrows(IllegalArgumentException.class, () -> service.guardar(evento));
        verify(repository, never()).save(any());
        verify(publisher, never()).publicar(any());
    }

    @Test
    void guardar_conTipoVacio_lanzaExcepcionYnoPublica() {
        Evento evento = new Evento("   ", "payload");

        assertThrows(IllegalArgumentException.class, () -> service.guardar(evento));
        verify(repository, never()).save(any());
        verify(publisher, never()).publicar(any());
    }

    @Test
    void guardar_siRepositoryFalla_noPublica() {
        Evento evento = new Evento("test", "payload");
        when(repository.save(any(Evento.class)))
                .thenThrow(new RuntimeException("DB caída"));

        assertThrows(RuntimeException.class, () -> service.guardar(evento));
        verify(publisher, never()).publicar(any());
    }
}