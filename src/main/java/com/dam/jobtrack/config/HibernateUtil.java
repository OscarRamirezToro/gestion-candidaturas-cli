package com.dam.jobtrack.config;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

import java.util.function.Function;
import java.util.function.Supplier;

public final class HibernateUtil {
    private static SessionFactory sessionFactory;

    private HibernateUtil() {
    }

    public static synchronized SessionFactory getSessionFactory() {
        if (sessionFactory == null || sessionFactory.isClosed()) {
            Configuration configuracion = new Configuration().configure("hibernate.cfg.xml");
            configuracion.getProperties().put("hibernate.connection.datasource", DatabaseConfig.getDataSource());
            sessionFactory = configuracion.buildSessionFactory();
        }
        return sessionFactory;
    }

    public static EntityManager getEntityManager() {
        return getSessionFactory().createEntityManager();
    }

    /** Ejecuta una operación JPA y revierte sus cambios si falla. */
    public static <T> T enTransaccion(Supplier<EntityManager> abrir, Function<EntityManager, T> operacion) {
        try (EntityManager manager = abrir.get()) {
            EntityTransaction transaccion = manager.getTransaction();
            transaccion.begin();
            try {
                T resultado = operacion.apply(manager);
                transaccion.commit();
                return resultado;
            } catch (RuntimeException error) {
                if (transaccion.isActive()) {
                    try {
                        transaccion.rollback();
                    } catch (RuntimeException errorRollback) {
                        error.addSuppressed(errorRollback);
                    }
                }
                throw error;
            }
        }
    }

    public static synchronized void shutdown() {
        if (sessionFactory != null && !sessionFactory.isClosed()) {
            sessionFactory.close();
        }
    }
}
