package com.dam.jobtrack.service;

import com.dam.jobtrack.config.HibernateUtil;
import com.dam.jobtrack.model.Empresa;
import com.dam.jobtrack.model.Oferta;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;

import java.time.LocalDate;
import java.util.UUID;

/** Base de pruebas de JobTrack. Equipo de Juan Antonio Moreno Hevilla y Óscar Ramírez Toro. */
abstract class PruebaHibernate {
    protected SessionFactory fabrica;

    @BeforeEach
    void crearBase() {
        fabrica = new Configuration().configure("hibernate.cfg.xml")
                .setProperty("hibernate.connection.driver_class", "org.h2.Driver")
                .setProperty("hibernate.connection.url", "jdbc:h2:mem:" + UUID.randomUUID() + ";MODE=MySQL")
                .setProperty("hibernate.hbm2ddl.auto", "create-drop")
                .buildSessionFactory();
    }

    @AfterEach
    void cerrarBase() {
        if (fabrica != null) {
            fabrica.close();
        }
    }

    protected Empresa empresa(String nombre) {
        return HibernateUtil.enTransaccion(fabrica::createEntityManager, manager -> {
            Empresa empresa = new Empresa(null, nombre, "Tecnología", null, LocalDate.of(2026, 10, 20));
            manager.persist(empresa);
            return empresa;
        });
    }

    protected Oferta oferta(Empresa empresa, String estado, LocalDate fecha) {
        return HibernateUtil.enTransaccion(fabrica::createEntityManager, manager -> {
            Oferta oferta = new Oferta();
            oferta.setEmpresa(manager.getReference(Empresa.class, empresa.getId()));
            oferta.setTitulo("Desarrolladora Java");
            oferta.setEstado(estado);
            oferta.setFechaPostulacion(fecha);
            manager.persist(oferta);
            return oferta;
        });
    }
}
