package com.dam.jobtrack.repository;

import com.dam.jobtrack.config.HibernateUtil;
import com.dam.jobtrack.exception.DatabaseException;
import com.dam.jobtrack.model.Nota;
import com.dam.jobtrack.model.Oferta;
import jakarta.persistence.EntityManager;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/** Acceso JPA/Hibernate a las notas de seguimiento mediante EntityManager. */
public final class NotaRepositoryJpa implements DAO<Nota, Integer> {

    public NotaRepositoryJpa() {
    }

    @Override
    public List<Nota> findAll() {
        EntityManager em = HibernateUtil.getEntityManager();
        try {
            return em.createQuery("FROM Nota n ORDER BY n.fechaCreacion DESC", Nota.class)
                    .getResultList();
        } catch (RuntimeException error) {
            throw new DatabaseException("No se pudieron consultar las notas.", error);
        } finally {
            em.close();
        }
    }

    public List<Nota> findByOferta(Integer ofertaId) {
        EntityManager em = HibernateUtil.getEntityManager();
        try {
            return em.createQuery(
                            "FROM Nota n WHERE n.oferta.id = :ofertaId ORDER BY n.fechaCreacion DESC", Nota.class)
                    .setParameter("ofertaId", ofertaId)
                    .getResultList();
        } catch (RuntimeException error) {
            throw new DatabaseException("No se pudieron consultar las notas de la oferta.", error);
        } finally {
            em.close();
        }
    }

    @Override
    public Optional<Nota> findById(Integer id) {
        EntityManager em = HibernateUtil.getEntityManager();
        try {
            return Optional.ofNullable(em.find(Nota.class, id));
        } catch (RuntimeException error) {
            throw new DatabaseException("No se pudo consultar la nota.", error);
        } finally {
            em.close();
        }
    }

    @Override
    public Nota save(Nota nota) {
        EntityManager em = HibernateUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            if (nota.getOferta() == null || nota.getOferta().getId() == null) {
                throw new DatabaseException("La nota debe estar asociada a una oferta válida.");
            }
            Oferta ofertaGestionada = em.find(Oferta.class, nota.getOferta().getId());
            if (ofertaGestionada == null) {
                throw new DatabaseException("La oferta asociada no existe.");
            }
            if (nota.getFechaCreacion() == null) {
                nota.setFechaCreacion(LocalDateTime.now());
            }
            nota.setOferta(ofertaGestionada);
            em.persist(nota);
            em.getTransaction().commit();
            return nota;
        } catch (RuntimeException error) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            if (error instanceof DatabaseException dbEx) {
                throw dbEx;
            }
            throw new DatabaseException("No se pudo guardar la nota.", error);
        } finally {
            em.close();
        }
    }

    @Override
    public void update(Nota nota) {
        EntityManager em = HibernateUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            Nota existente = em.find(Nota.class, nota.getId());
            if (existente == null) {
                throw new DatabaseException("La nota ya no existe.");
            }
            existente.setContenido(nota.getContenido());
            em.merge(existente);
            em.getTransaction().commit();
        } catch (RuntimeException error) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            if (error instanceof DatabaseException dbEx) {
                throw dbEx;
            }
            throw new DatabaseException("No se pudo actualizar la nota.", error);
        } finally {
            em.close();
        }
    }

    @Override
    public void delete(Integer id) {
        EntityManager em = HibernateUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            Nota nota = em.find(Nota.class, id);
            if (nota == null) {
                throw new DatabaseException("La nota ya no existe.");
            }
            em.remove(nota);
            em.getTransaction().commit();
        } catch (RuntimeException error) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            if (error instanceof DatabaseException dbEx) {
                throw dbEx;
            }
            throw new DatabaseException("No se pudo eliminar la nota.", error);
        } finally {
            em.close();
        }
    }
}