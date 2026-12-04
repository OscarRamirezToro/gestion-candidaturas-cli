package com.dam.jobtrack.service;

import com.dam.jobtrack.config.HibernateUtil;
import com.dam.jobtrack.exception.DatabaseException;
import com.dam.jobtrack.model.Empresa;
import com.dam.jobtrack.model.Nota;
import com.dam.jobtrack.model.Oferta;
import com.dam.jobtrack.repository.OfertaDAO;
import jakarta.persistence.EntityManager;

import javax.sql.DataSource;
import java.io.BufferedReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

public class OfertaService {

    private final OfertaDAO ofertaDAO;
    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public OfertaService(OfertaDAO ofertaDAO) {
        this.ofertaDAO = ofertaDAO;
    }

    @Deprecated
    public OfertaService(OfertaDAO ofertaDAO, DataSource dataSource) {
        this.ofertaDAO = ofertaDAO;
    }

    public List<Oferta> obtenerTodas() {
        return ofertaDAO.findAll();
    }

    public Optional<Oferta> obtenerPorId(Integer id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("El identificador proporcionado no es válido.");
        }
        return ofertaDAO.findById(id);
    }

    public Oferta registrarOferta(Oferta oferta) {
        validarOferta(oferta);
        return ofertaDAO.save(oferta);
    }

    public void actualizarOferta(Oferta oferta) {
        if (oferta.getId() == null) {
            throw new IllegalArgumentException("No se puede actualizar una oferta sin ID.");
        }
        validarOferta(oferta);
        ofertaDAO.update(oferta);
    }

    public void eliminarOferta(Integer id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("Identificador inválido para borrado.");
        }
        ofertaDAO.delete(id);
    }

    public void cambiarEstado(Integer idOferta, String nuevoEstado) {
        if (nuevoEstado == null || nuevoEstado.isBlank()) {
            throw new IllegalArgumentException("El nuevo estado no puede estar vacío.");
        }
        ofertaDAO.updateEstado(idOferta, nuevoEstado);
    }

    public List<Oferta> filtrarOfertas(String estado, String empresa, BigDecimal salarioMin, LocalDate fechaDesde) {
        return ofertaDAO.findByFiltros(estado, empresa, salarioMin, fechaDesde);
    }

    /**
     * Importa masivamente postulaciones desde un fichero CSV dentro de una única transacción JPA.
     * Si falla una fila, se revierte toda la importación mediante rollback().
     */
    public int importarDesdeCsv(String rutaCsv) {
        int registrosImportados = 0;
        EntityManager em = HibernateUtil.getEntityManager();

        try (BufferedReader br = Files.newBufferedReader(Path.of(rutaCsv), StandardCharsets.UTF_8)) {
            em.getTransaction().begin();

            String linea = br.readLine();
            if (linea != null && linea.startsWith("\uFEFF")) {
                linea = linea.substring(1);
            }

            for (; linea != null; linea = br.readLine()) {
                if (linea.isBlank() || linea.startsWith("#") || linea.toLowerCase().startsWith("titulo")) {
                    continue;
                }

                String[] campos = linea.contains(";") ? linea.split(";") : linea.split(",");
                if (campos.length < 4) {
                    continue;
                }

                String titulo = campos[0].trim();
                String nombreEmpresa = campos[1].trim();
                String estado = campos[2].trim();
                LocalDate fecha = LocalDate.parse(campos[3].trim(), FORMATO_FECHA);
                BigDecimal salario = (campos.length > 4 && !campos[4].isBlank())
                        ? new BigDecimal(campos[4].trim())
                        : null;
                String notas = (campos.length > 5) ? campos[5].trim() : "";

                Empresa empresa = obtenerOInsertarEmpresaJpa(em, nombreEmpresa);

                Oferta nuevaOferta = new Oferta();
                nuevaOferta.setEmpresa(empresa);
                nuevaOferta.setTitulo(titulo);
                nuevaOferta.setDescripcion("");
                nuevaOferta.setEstado(estado);
                nuevaOferta.setFechaPostulacion(fecha);
                nuevaOferta.setEnlace("");
                nuevaOferta.setSalario(salario);

                if (!notas.isBlank()) {
                    nuevaOferta.addNota(new Nota(nuevaOferta, notas, LocalDateTime.now()));
                }

                em.persist(nuevaOferta);
                registrosImportados++;
            }

            em.getTransaction().commit();
            return registrosImportados;

        } catch (IOException e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw new DatabaseException("Error al procesar el archivo CSV de importación", e);
        } catch (RuntimeException e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw new DatabaseException("Error durante la importación CSV. Transacción revertida.", e);
        } finally {
            em.close();
        }
    }

    private Empresa obtenerOInsertarEmpresaJpa(EntityManager em, String nombreEmpresa) {
        List<Empresa> existentes = em.createQuery(
                        "FROM Empresa e WHERE LOWER(e.nombre) = LOWER(:nombre)", Empresa.class)
                .setParameter("nombre", nombreEmpresa)
                .getResultList();

        if (!existentes.isEmpty()) {
            return existentes.get(0);
        }

        Empresa nueva = new Empresa(null, nombreEmpresa, "Tecnología", "", LocalDate.now());
        em.persist(nueva);
        return nueva;
    }

    private void validarOferta(Oferta oferta) {
        if (oferta == null) {
            throw new IllegalArgumentException("La oferta no puede ser nula.");
        }
        if (oferta.getTitulo() == null || oferta.getTitulo().isBlank()) {
            throw new IllegalArgumentException("El título del puesto es obligatorio.");
        }
        if (oferta.getIdEmpresa() == null || oferta.getIdEmpresa() <= 0) {
            throw new IllegalArgumentException("La oferta debe tener asignada una empresa válida.");
        }
        if (oferta.getEstado() == null || oferta.getEstado().isBlank()) {
            throw new IllegalArgumentException("El estado de la postulación es obligatorio.");
        }
        if (oferta.getFechaPostulacion() == null) {
            throw new IllegalArgumentException("La fecha de postulación es obligatoria.");
        }
        if (oferta.getSalario() != null && oferta.getSalario().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("El salario no puede ser un valor negativo.");
        }
    }
}