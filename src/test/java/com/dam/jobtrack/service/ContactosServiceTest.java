package com.dam.jobtrack.service;

import com.dam.jobtrack.model.Empresa;
import com.dam.jobtrack.model.EmpresaOpcion;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Pruebas de contactos. Equipo de Juan Antonio Moreno Hevilla y Óscar Ramírez Toro. */
class ContactosServiceTest extends PruebaHibernate {
    @Test
    void guardaEditaYBorraContactosEnTransaccionesDistintas() {
        Empresa origen = empresa("Órbita Digital");
        Empresa destino = empresa("Ábaco Sistemas");
        ContactosService servicio = new ContactosService(fabrica::createEntityManager);
        assertEquals(List.of("Ábaco Sistemas", "Órbita Digital").stream().sorted().toList(),
                servicio.empresas().stream().map(EmpresaOpcion::nombre).sorted().toList());

        var alta = servicio.guardar(datos(null, origen, " ana@example.com ", "Técnica"));
        assertNotNull(alta.id());
        assertEquals("ana@example.com", alta.email());
        assertEquals(List.of(alta), servicio.listar());

        var editado = servicio.guardar(datos(alta.id(), destino, "ana@example.com", "Coordinadora"));
        assertEquals(List.of(editado), servicio.listar());
        assertEquals(destino.getId(), editado.empresa().id());
        assertEquals("Coordinadora", editado.puesto());

        servicio.borrar(alta.id());
        assertTrue(servicio.listar().isEmpty());
        assertThrows(IllegalArgumentException.class, () -> servicio.borrar(alta.id()));
    }

    @Test
    void rechazaCorreoIncorrectoYEmpresaInexistente() {
        ContactosService servicio = new ContactosService(fabrica::createEntityManager);
        Empresa empresa = empresa("Prueba");
        Empresa inexistente = new Empresa(999, "Sin registrar", null, null, LocalDate.now());

        assertThrows(IllegalArgumentException.class, () -> servicio.guardar(datos(null, empresa, "correo", null)));
        assertThrows(IllegalArgumentException.class,
                () -> servicio.guardar(datos(null, inexistente, "ana@example.com", null)));
        assertTrue(servicio.listar().isEmpty());
    }

    private ContactosService.Datos datos(Integer id, Empresa empresa, String correo, String puesto) {
        return new ContactosService.Datos(id, new EmpresaOpcion(empresa.getId(), empresa.getNombre()),
                "Ana Muñoz", correo, null, puesto, LocalDate.of(2026, 11, 18), "Seguimiento de la reunión");
    }
}
