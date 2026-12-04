package com.dam.jobtrack.repository;

import com.dam.jobtrack.config.HibernateUtil;
import com.dam.jobtrack.exception.DatabaseException;
import com.dam.jobtrack.model.Empresa;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceException;

import java.util.List;
import java.util.Optional;

/** Acceso JPA/Hibernate al directorio de empresas mediante EntityManager. */
public final class EmpresaRepositoryJpa implements DAO<Empresa, Integer> {

    public EmpresaRepositoryJpa() {
    }

    @Override
    public List<Empresa> findAll() {
        EntityManager em = HibernateUtil.getEntityManager();
        try {
            return em.createQuery("FROM Empresa e ORDER BY e.nombre ASC", Empresa.class)
                    .getResultList();
        } catch (RuntimeException error) {
            throw new DatabaseException("No se pudieron consultar las empresas.", error);
        } finally {
            em.close();
        }
    }

    @Override
    public Optional<Empresa> findById(Integer id) {
        EntityManager em = HibernateUtil.getEntityManager();
        try {
            return Optional.ofNullable(em.find(Empresa.class, id));
        } catch (RuntimeException error) {
            throw new DatabaseException("No se pudo consultar la empresa.", error);
        } finally {
            em.close();
        }
    }

    @Override
    public Empresa save(Empresa empresa) {
        EntityManager em = HibernateUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            comprobarNombreDuplicado(em, empresa.getNombre(), null);
            em.persist(empresa);
            em.getTransaction().commit();
            return empresa;
        } catch (RuntimeException error) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            if (error instanceof DatabaseException dbEx) {
                throw dbEx;
            }
            throw new DatabaseException("No se pudo guardar la empresa.", error);
        } finally {
            em.close();
        }
    }

    @Override
    public void update(Empresa empresa) {
        EntityManager em = HibernateUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            Empresa existente = em.find(Empresa.class, empresa.getId());
            if (existente == null) {
                throw new DatabaseException("La empresa ya no existe.");
            }
            comprobarNombreDuplicado(em, empresa.getNombre(), empresa.getId());
            existente.setNombre(empresa.getNombre());
            existente.setSector(empresa.getSector());
            existente.setWeb(empresa.getWeb());
            existente.setFechaRegistro(empresa.getFechaRegistro());
            em.merge(existente);
            em.getTransaction().commit();
        } catch (RuntimeException error) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            if (error instanceof DatabaseException dbEx) {
                throw dbEx;
            }
            throw new DatabaseException("No se pudo actualizar la empresa.", error);
        } finally {
            em.close();
        }
    }

    @Override
    public void delete(Integer id) {
        EntityManager em = HibernateUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            Empresa empresa = em.find(Empresa.class, id);
            if (empresa == null) {
                throw new DatabaseException("La empresa ya no existe.");
            }
            Long ofertasVinculadas = em.createQuery(
                            "SELECT COUNT(o) FROM Oferta o WHERE o.empresa.id = :idEmpresa", Long.class)
                    .setParameter("idEmpresa", id)
                    .getSingleResult();
            if (ofertasVinculadas > 0) {
                throw new DatabaseException("La empresa tiene candidaturas vinculadas. Reasígnalas antes de borrarla.");
            }
            em.remove(empresa);
            em.getTransaction().commit();
        } catch (RuntimeException error) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            if (error instanceof DatabaseException dbEx) {
                throw dbEx;
            }
            throw new DatabaseException("No se pudo borrar la empresa.", error);
        } finally {
            em.close();
        }
    }

    private void comprobarNombreDuplicado(EntityManager em, String nombre, Integer idExcluir) {
        String hql = idExcluir == null
                ? "SELECT COUNT(e) FROM Empresa e WHERE LOWER(e.nombre) = LOWER(:nombre)"
                : "SELECT COUNT(e) FROM Empresa e WHERE LOWER(e.nombre) = LOWER(:nombre) AND e.id <> :id";
        var query = em.createQuery(hql, Long.class).setParameter("nombre", nombre.trim());
        if (idExcluir != null) {
            query.setParameter("id", idExcluir);
        }
        if (query.getSingleResult() > 0) {
            throw new DatabaseException("Ya existe una empresa con ese nombre.");
        }
    }
}