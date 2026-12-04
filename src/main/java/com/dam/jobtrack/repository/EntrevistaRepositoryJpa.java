package com.dam.jobtrack.repository;

import com.dam.jobtrack.config.HibernateUtil;
import com.dam.jobtrack.exception.DatabaseException;
import com.dam.jobtrack.model.Entrevista;
import com.dam.jobtrack.model.Oferta;
import jakarta.persistence.EntityManager;

import java.util.List;
import java.util.Optional;

/** Acceso JPA/Hibernate a las entrevistas mediante EntityManager. */
public final class EntrevistaRepositoryJpa implements DAO<Entrevista, Integer> {

    private static final String HQL_BASE = """
            SELECT i FROM Entrevista i
            JOIN FETCH i.ofertaObj o
            JOIN FETCH o.empresa e
            """;

    public EntrevistaRepositoryJpa() {
    }

    @Override
    public List<Entrevista> findAll() {
        return listar(null);
    }

    public List<Entrevista> findByOferta(Integer ofertaId) {
        return listar(ofertaId);
    }

    private List<Entrevista> listar(Integer ofertaId) {
        EntityManager em = HibernateUtil.getEntityManager();
        try {
            String hql = HQL_BASE
                    + (ofertaId == null ? "" : " WHERE o.id = :ofertaId")
                    + " ORDER BY i.fecha ASC, i.id ASC";
            var query = em.createQuery(hql, Entrevista.class);
            if (ofertaId != null) {
                query.setParameter("ofertaId", ofertaId);
            }
            return query.getResultList();
        } catch (RuntimeException error) {
            throw new DatabaseException("No se pudieron consultar las entrevistas.", error);
        } finally {
            em.close();
        }
    }

    @Override
    public Optional<Entrevista> findById(Integer id) {
        EntityManager em = HibernateUtil.getEntityManager();
        try {
            List<Entrevista> resultados = em.createQuery(HQL_BASE + " WHERE i.id = :id", Entrevista.class)
                    .setParameter("id", id)
                    .getResultList();
            return resultados.isEmpty() ? Optional.empty() : Optional.of(resultados.get(0));
        } catch (RuntimeException error) {
            throw new DatabaseException("No se pudo consultar la entrevista.", error);
        } finally {
            em.close();
        }
    }

    @Override
    public Entrevista save(Entrevista entrevista) {
        EntityManager em = HibernateUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            Oferta oferta = resolverOferta(em, entrevista);
            entrevista.setOfertaObj(oferta);
            em.persist(entrevista);
            em.getTransaction().commit();
            return entrevista;
        } catch (RuntimeException error) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            if (error instanceof DatabaseException dbEx) {
                throw dbEx;
            }
            throw new DatabaseException("No se pudo guardar la entrevista.", error);
        } finally {
            em.close();
        }
    }

    @Override
    public void update(Entrevista entrevista) {
        EntityManager em = HibernateUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            Entrevista existente = em.find(Entrevista.class, entrevista.getId());
            if (existente == null) {
                throw new DatabaseException("La entrevista ya no existe.");
            }
            Oferta oferta = resolverOferta(em, entrevista);
            existente.setOfertaObj(oferta);
            existente.setFecha(entrevista.getFecha());
            existente.setTipo(entrevista.getTipo());
            existente.setNotas(entrevista.getNotas());
            existente.setResultado(entrevista.getResultado());
            em.merge(existente);
            em.getTransaction().commit();
        } catch (RuntimeException error) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            if (error instanceof DatabaseException dbEx) {
                throw dbEx;
            }
            throw new DatabaseException("No se pudo guardar la entrevista.", error);
        } finally {
            em.close();
        }
    }

    @Override
    public void delete(Integer id) {
        EntityManager em = HibernateUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            Entrevista entrevista = em.find(Entrevista.class, id);
            if (entrevista == null) {
                throw new DatabaseException("La entrevista ya no existe.");
            }
            em.remove(entrevista);
            em.getTransaction().commit();
        } catch (RuntimeException error) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            if (error instanceof DatabaseException dbEx) {
                throw dbEx;
            }
            throw new DatabaseException("No se pudo borrar la entrevista.", error);
        } finally {
            em.close();
        }
    }

    private Oferta resolverOferta(EntityManager em, Entrevista entrevista) {
        Integer idOferta = entrevista.getIdOferta();
        Oferta oferta = em.find(Oferta.class, idOferta);
        if (oferta == null) {
            throw new DatabaseException("La candidatura asociada ya no está disponible.");
        }
        return oferta;
    }
}