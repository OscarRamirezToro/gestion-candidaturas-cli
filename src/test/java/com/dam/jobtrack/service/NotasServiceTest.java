package com.dam.jobtrack.service;

import com.dam.jobtrack.model.Empresa;
import com.dam.jobtrack.model.Oferta;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Pruebas de notas. Equipo de Juan Antonio Moreno Hevilla y Óscar Ramírez Toro. */
class NotasServiceTest extends PruebaHibernate {
    private static final LocalDateTime FECHA = LocalDateTime.of(2026, 11, 18, 15, 30);

    @Test
    void guardaOrdenaEditaYBorraLasNotasDeUnaCandidatura() {
        Oferta oferta = oferta(empresa("Lumen Software"), "En proceso", FECHA.toLocalDate());
        NotasService servicio = new NotasService(fabrica::createEntityManager);
        var primera = servicio.guardar(oferta.getId(), new NotasService.Datos(null, "Primera comunicación", FECHA));
        var reciente = servicio.guardar(oferta.getId(),
                new NotasService.Datos(null, "Prueba técnica", FECHA.plusDays(1)));
        assertEquals(List.of(reciente, primera), servicio.listarPorOferta(oferta.getId()));

        var cambio = servicio.guardar(oferta.getId(),
                new NotasService.Datos(primera.id(), "Entrevista el miércoles", FECHA));
        servicio.borrar(oferta.getId(), reciente.id());
        assertEquals(List.of(cambio), servicio.listarPorOferta(oferta.getId()));
    }

    @Test
    void impideModificarOBorrarLaNotaDeOtraCandidatura() {
        Empresa empresa = empresa("Lumen Software");
        Oferta una = oferta(empresa, "Enviada", FECHA.toLocalDate());
        Oferta otra = oferta(empresa, "En proceso", FECHA.toLocalDate());
        NotasService servicio = new NotasService(fabrica::createEntityManager);
        var nota = servicio.guardar(una.getId(), new NotasService.Datos(null, "Solo de la primera", FECHA));

        assertThrows(IllegalArgumentException.class, () -> servicio.guardar(otra.getId(), nota));
        assertThrows(IllegalArgumentException.class, () -> servicio.borrar(otra.getId(), nota.id()));
        assertThrows(IllegalArgumentException.class,
                () -> servicio.guardar(otra.getId(), new NotasService.Datos(null, " ", FECHA)));
        assertEquals(List.of(nota), servicio.listarPorOferta(una.getId()));
        assertTrue(servicio.listarPorOferta(otra.getId()).isEmpty());
    }
}
