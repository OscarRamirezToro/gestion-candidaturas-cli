package com.dam.jobtrack.repository;

import com.dam.jobtrack.config.HibernateUtil;
import com.dam.jobtrack.exception.DatabaseException;
import com.dam.jobtrack.model.Empresa;
import com.dam.jobtrack.model.Nota;
import com.dam.jobtrack.model.Oferta;
import jakarta.persistence.EntityManager;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Acceso JPA/Hibernate a las ofertas mediante EntityManager y consultas HQL. */
public class OfertaRepositoryJpa implements OfertaDAO {

    private static final String HQL_BASE = "SELECT o FROM Oferta o JOIN FETCH o.empresa e ";

    public OfertaRepositoryJpa() {
    }

    @Override
    public Oferta save(Oferta entity) {
        EntityManager em = HibernateUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            Empresa empresa = resolverEmpresa(em, entity);
            entity.setEmpresa(empresa);

            if (entity.getNotas() != null && !entity.getNotas().isBlank()) {
                Nota notaInicial = new Nota(entity, entity.getNotas().trim(), LocalDateTime.now());
                entity.addNota(notaInicial);
            }

            em.persist(entity);
            em.getTransaction().commit();
            return entity;
        } catch (RuntimeException e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            if (e instanceof DatabaseException dbEx) {
                throw dbEx;
            }
            throw new DatabaseException("Error al insertar la oferta laboral", e);
        } finally {
            em.close();
        }
    }

    @Override
    public Optional<Oferta> findById(Integer id) {
        EntityManager em = HibernateUtil.getEntityManager();
        try {
            List<Oferta> resultados = em.createQuery(HQL_BASE + "WHERE o.id = :id", Oferta.class)
                    .setParameter("id", id)
                    .getResultList();
            return resultados.isEmpty() ? Optional.empty() : Optional.of(resultados.get(0));
        } catch (RuntimeException e) {
            throw new DatabaseException("Error al consultar oferta por ID: " + id, e);
        } finally {
            em.close();
        }
    }

    @Override
    public List<Oferta> findAll() {
        EntityManager em = HibernateUtil.getEntityManager();
        try {
            return em.createQuery(HQL_BASE + "ORDER BY o.fechaPostulacion DESC", Oferta.class)
                    .getResultList();
        } catch (RuntimeException e) {
            throw new DatabaseException("Error al recuperar listado de ofertas", e);
        } finally {
            em.close();
        }
    }

    @Override
    public void update(Oferta entity) {
        EntityManager em = HibernateUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            Oferta existente = em.find(Oferta.class, entity.getId());
            if (existente == null) {
                throw new DatabaseException("La oferta con ID " + entity.getId() + " no existe.");
            }
            Empresa empresa = resolverEmpresa(em, entity);
            existente.setEmpresa(empresa);
            existente.setTitulo(entity.getTitulo());
            existente.setDescripcion(entity.getDescripcion());
            existente.setEstado(entity.getEstado());
            existente.setFechaPostulacion(entity.getFechaPostulacion());
            existente.setEnlace(entity.getEnlace());
            existente.setSalario(entity.getSalario());

            em.merge(existente);
            em.getTransaction().commit();
        } catch (RuntimeException e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            if (e instanceof DatabaseException dbEx) {
                throw dbEx;
            }
            throw new DatabaseException("Error al actualizar oferta con ID: " + entity.getId(), e);
        } finally {
            em.close();
        }
    }

    @Override
    public void delete(Integer id) {
        EntityManager em = HibernateUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            Oferta oferta = em.find(Oferta.class, id);
            if (oferta != null) {
                em.remove(oferta);
            }
            em.getTransaction().commit();
        } catch (RuntimeException e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw new DatabaseException("Error al eliminar la oferta con ID: " + id, e);
        } finally {
            em.close();
        }
    }

    @Override
    public List<Oferta> findByEstado(String estado) {
        EntityManager em = HibernateUtil.getEntityManager();
        try {
            return em.createQuery(HQL_BASE + "WHERE o.estado = :estado ORDER BY o.fechaPostulacion DESC", Oferta.class)
                    .setParameter("estado", estado)
                    .getResultList();
        } catch (RuntimeException e) {
            throw new DatabaseException("Error al filtrar ofertas por estado: " + estado, e);
        } finally {
            em.close();
        }
    }

    @Override
    public List<Oferta> findByEmpresaId(Integer idEmpresa) {
        EntityManager em = HibernateUtil.getEntityManager();
        try {
            return em.createQuery(HQL_BASE + "WHERE e.id = :idEmpresa ORDER BY o.fechaPostulacion DESC", Oferta.class)
                    .setParameter("idEmpresa", idEmpresa)
                    .getResultList();
        } catch (RuntimeException e) {
            throw new DatabaseException("Error al filtrar ofertas por empresa ID: " + idEmpresa, e);
        } finally {
            em.close();
        }
    }

    @Override
    public void updateEstado(Integer idOferta, String nuevoEstado) {
        EntityManager em = HibernateUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            int actualizadas = em.createQuery("UPDATE Oferta o SET o.estado = :estado WHERE o.id = :id")
                    .setParameter("estado", nuevoEstado)
                    .setParameter("id", idOferta)
                    .executeUpdate();
            if (actualizadas == 0) {
                throw new DatabaseException("No se encontró la oferta con ID: " + idOferta);
            }
            em.getTransaction().commit();
        } catch (RuntimeException e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            if (e instanceof DatabaseException dbEx) {
                throw dbEx;
            }
            throw new DatabaseException("Error al modificar estado de la oferta ID: " + idOferta, e);
        } finally {
            em.close();
        }
    }

    @Override
    public List<Oferta> findByFiltros(String estado, String nombreEmpresa, BigDecimal salarioMin, LocalDate fechaDesde) {
        EntityManager em = HibernateUtil.getEntityManager();
        try {
            StringBuilder hql = new StringBuilder(HQL_BASE + "WHERE 1=1 ");
            Map<String, Object> parametros = new HashMap<>();

            if (estado != null && !estado.isBlank()) {
                hql.append("AND o.estado = :estado ");
                parametros.put("estado", estado);
            }
            if (nombreEmpresa != null && !nombreEmpresa.isBlank()) {
                hql.append("AND LOWER(e.nombre) LIKE LOWER(:nombreEmpresa) ");
                parametros.put("nombreEmpresa", "%" + nombreEmpresa.trim() + "%");
            }
            if (salarioMin != null) {
                hql.append("AND o.salario >= :salarioMin ");
                parametros.put("salarioMin", salarioMin);
            }
            if (fechaDesde != null) {
                hql.append("AND o.fechaPostulacion >= :fechaDesde ");
                parametros.put("fechaDesde", fechaDesde);
            }

            hql.append("ORDER BY o.fechaPostulacion DESC");

            var query = em.createQuery(hql.toString(), Oferta.class);
            parametros.forEach(query::setParameter);
            return query.getResultList();
        } catch (RuntimeException e) {
            throw new DatabaseException("Error en consulta multicriterio de ofertas", e);
        } finally {
            em.close();
        }
    }

    @Override
    public void guardarOfertaConTransaccion(Connection conn, Oferta oferta) throws SQLException {
        save(oferta);
    }

    private Empresa resolverEmpresa(EntityManager em, Oferta entity) {
        if (entity.getEmpresa() != null && entity.getEmpresa().getId() != null) {
            Empresa encontrada = em.find(Empresa.class, entity.getEmpresa().getId());
            if (encontrada != null) {
                return encontrada;
            }
        }
        if (entity.getIdEmpresa() != null) {
            Empresa encontrada = em.find(Empresa.class, entity.getIdEmpresa());
            if (encontrada != null) {
                return encontrada;
            }
        }
        throw new DatabaseException("La empresa asociada a la oferta no existe.");
    }
}