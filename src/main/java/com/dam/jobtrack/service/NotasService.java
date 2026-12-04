package com.dam.jobtrack.service;

import com.dam.jobtrack.config.HibernateUtil;
import com.dam.jobtrack.model.Nota;
import com.dam.jobtrack.model.Oferta;
import jakarta.persistence.EntityManager;

import java.time.LocalDateTime;
import java.util.List;
import java.util.function.Supplier;

/** Gestión de notas de JobTrack. Equipo de Juan Antonio Moreno Hevilla y Óscar Ramírez Toro. */
public final class NotasService {
    private final Supplier<EntityManager> abrir;

    /** Nota para mostrar y editar en el detalle de una candidatura. */
    public record Datos(Integer id, String contenido, LocalDateTime fechaCreacion) {
    }

    public NotasService() {
        this(HibernateUtil::getEntityManager);
    }

    NotasService(Supplier<EntityManager> abrir) {
        this.abrir = abrir;
    }

    /** Devuelve las notas de la oferta, empezando por la más reciente. */
    public List<Datos> listarPorOferta(int idOferta) {
        return HibernateUtil.enTransaccion(abrir, manager -> manager.createQuery("""
                select n from Nota n where n.oferta.id = :oferta
                order by n.fechaCreacion desc, n.id desc
                """, Nota.class).setParameter("oferta", idOferta)
                .getResultList().stream().map(NotasService::datos).toList());
    }

    /** Crea o edita una nota de la oferta indicada. */
    public Datos guardar(int idOferta, Datos entrada) {
        String contenido = ValidacionGestion.texto(entrada.contenido(), "El contenido", 16000, true);
        LocalDateTime fecha = entrada.fechaCreacion();
        ValidacionGestion.fecha(fecha == null ? null : fecha.toLocalDate());

        return HibernateUtil.enTransaccion(abrir, manager -> {
            if (entrada.id() == null) {
                Oferta oferta = manager.find(Oferta.class, idOferta);
                if (oferta == null) {
                    throw new IllegalArgumentException("La candidatura ya no existe.");
                }
                Nota nota = new Nota(oferta, contenido, fecha);
                manager.persist(nota);
                return datos(nota);
            }
            Nota nota = buscar(manager, idOferta, entrada.id());
            nota.setContenido(contenido);
            nota.setFechaCreacion(fecha);
            return datos(nota);
        });
    }

    /** Borra la nota si pertenece a la oferta abierta en la interfaz. */
    public void borrar(int idOferta, int idNota) {
        HibernateUtil.enTransaccion(abrir, manager -> {
            manager.remove(buscar(manager, idOferta, idNota));
            return null;
        });
    }

    private static Nota buscar(EntityManager manager, int idOferta, int idNota) {
        Nota nota = manager.find(Nota.class, idNota);
        if (nota == null || nota.getOferta().getId() != idOferta) {
            throw new IllegalArgumentException("La nota ya no existe en esta candidatura.");
        }
        return nota;
    }

    private static Datos datos(Nota nota) {
        return new Datos(nota.getId(), nota.getContenido(), nota.getFechaCreacion());
    }
}
