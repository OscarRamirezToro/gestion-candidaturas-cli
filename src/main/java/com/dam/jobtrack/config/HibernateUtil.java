package com.dam.jobtrack.config;

import jakarta.persistence.EntityManager;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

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

    public static synchronized void shutdown() {
        if (sessionFactory != null && !sessionFactory.isClosed()) {
            sessionFactory.close();
        }
    }
}
