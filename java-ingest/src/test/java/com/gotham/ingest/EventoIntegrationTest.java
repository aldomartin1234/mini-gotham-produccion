package com.gotham.ingest;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class EventoIntegrationTest {

    @Autowired
    TestRestTemplate rest;

    @Autowired
    EventoRepository repository;

    @MockBean
    EventPublisher publisher;

    @BeforeEach
    void limpiarBase() {
        repository.deleteAll();
        doNothing().when(publisher).publicar(any(Evento.class));
    }

    @Test
    void crearEvento_guardaEnPostgresYdevuelve201() {
        Evento evento = new Evento("integration", "payload de integración");

        ResponseEntity<Evento> response =
                rest.postForEntity("/events", evento, Evento.class);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertNotNull(response.getBody().getId());

        Long id = response.getBody().getId();
        Evento guardado = repository.findById(id).orElse(null);
        assertNotNull(guardado);
        assertEquals("integration", guardado.getTipo());
    }

    @Test
    void crearEvento_sinTipo_devuelve400() {
        Evento evento = new Evento(null, "sin tipo");

        ResponseEntity<String> response =
                rest.postForEntity("/events", evento, String.class);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    void listarEventos_devuelveLosCreados() {
        rest.postForEntity("/events", new Evento("lista", "uno"), Evento.class);
        rest.postForEntity("/events", new Evento("lista", "dos"), Evento.class);

        ResponseEntity<List> response = rest.getForEntity("/events", List.class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(2, response.getBody().size());
    }
}