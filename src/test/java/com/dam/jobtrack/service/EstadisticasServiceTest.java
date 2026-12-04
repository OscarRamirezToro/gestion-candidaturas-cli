package com.dam.jobtrack.service;

import com.dam.jobtrack.model.Empresa;
import com.dam.jobtrack.service.EstadisticasService.Recuento;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Pruebas de estadísticas. Equipo de Juan Antonio Moreno Hevilla y Óscar Ramírez Toro. */
class EstadisticasServiceTest extends PruebaHibernate {
    @Test
    void agrupaPorEmpresaEstadoYMesYCalculaLaTasa() {
        Empresa orbita = empresa("Órbita Digital");
        Empresa lumen = empresa("Lumen Software");
        oferta(orbita, "Aceptada", LocalDate.of(2025, 11, 18));
        oferta(orbita, "aceptado", LocalDate.of(2026, 11, 18));
        oferta(lumen, "En proceso", LocalDate.of(2026, 11, 20));
        oferta(lumen, "Rechazada", LocalDate.of(2026, 12, 1));

        var resumen = new EstadisticasService(fabrica::createEntityManager).consultar();
        assertEquals(4, resumen.total());
        assertEquals(2, resumen.aceptadas());
        assertEquals(50.0, resumen.porcentajeExito());
        assertEquals(List.of(new Recuento("Lumen Software", 2), new Recuento("Órbita Digital", 2)),
                resumen.porEmpresa());
        assertEquals(3, resumen.porEstado().size());
        assertEquals(new Recuento("Aceptada", 2), resumen.porEstado().getFirst());
        assertTrue(resumen.porEstado().contains(new Recuento("En proceso", 1)));
        assertEquals(List.of(new Recuento("2025-11", 1), new Recuento("2026-11", 2), new Recuento("2026-12", 1)),
                resumen.porMes());
    }

    @Test
    void unListadoVacioTieneTasaCero() {
        var resumen = new EstadisticasService(fabrica::createEntityManager).consultar();
        assertEquals(new EstadisticasService.Resumen(List.of(), List.of(), List.of()), resumen);
        assertEquals(0.0, resumen.porcentajeExito());
    }
}
