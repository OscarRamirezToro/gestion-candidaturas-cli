package com.dam.jobtrack.service;

import com.dam.jobtrack.config.HibernateUtil;
import jakarta.persistence.EntityManager;

import java.time.YearMonth;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.function.Supplier;
import java.util.stream.Collectors;

/** Estadísticas de JobTrack. Equipo de Juan Antonio Moreno Hevilla y Óscar Ramírez Toro. */
public final class EstadisticasService {
    private final Supplier<EntityManager> abrir;

    public record Recuento(String grupo, long total) {
    }

    public record Resumen(List<Recuento> porEmpresa, List<Recuento> porEstado, List<Recuento> porMes) {
        public long total() {
            return porEstado.stream().mapToLong(Recuento::total).sum();
        }

        public long aceptadas() {
            return porEstado.stream()
                    .filter(fila -> "Aceptada".equals(fila.grupo()))
                    .mapToLong(Recuento::total)
                    .sum();
        }

        public double porcentajeExito() {
            long total = total();
            return total == 0 ? 0 : aceptadas() * 100.0 / total;
        }

    }

    public EstadisticasService() {
        this(HibernateUtil::getEntityManager);
    }

    EstadisticasService(Supplier<EntityManager> abrir) {
        this.abrir = abrir;
    }

    /** Agrupa las ofertas de la base por empresa, estado y año-mes de postulación. */
    public Resumen consultar() {
        return HibernateUtil.enTransaccion(abrir, manager -> new Resumen(
                recuentos(manager, """
                        select o.empresa.nombre, count(o) from Oferta o
                        group by o.empresa.id, o.empresa.nombre
                        order by count(o) desc, o.empresa.nombre
                        """),
                agruparEstados(recuentos(manager, """
                        select o.estado, count(o) from Oferta o
                        group by o.estado
                        """)),
                manager.createQuery("""
                        select extract(year from o.fechaPostulacion), extract(month from o.fechaPostulacion), count(o)
                        from Oferta o
                        group by extract(year from o.fechaPostulacion), extract(month from o.fechaPostulacion)
                        order by extract(year from o.fechaPostulacion), extract(month from o.fechaPostulacion)
                        """, Object[].class).getResultList().stream()
                        .map(fila -> new Recuento(YearMonth.of(((Number) fila[0]).intValue(),
                                ((Number) fila[1]).intValue()).toString(), (Long) fila[2]))
                        .toList()));
    }

    private static List<Recuento> recuentos(EntityManager manager, String consulta) {
        return manager.createQuery(consulta, Object[].class).getResultList().stream()
                .map(fila -> new Recuento((String) fila[0], (Long) fila[1]))
                .toList();
    }

    private static List<Recuento> agruparEstados(List<Recuento> datos) {
        return datos.stream().collect(Collectors.toMap(
                        fila -> estadoVisible(fila.grupo()), Recuento::total, Long::sum))
                .entrySet().stream()
                .map(fila -> new Recuento(fila.getKey(), fila.getValue()))
                .sorted(Comparator.comparingLong(Recuento::total).reversed().thenComparing(Recuento::grupo))
                .toList();
    }

    private static String estadoVisible(String estado) {
        String valor = estado.strip();
        return switch (valor.toLowerCase(Locale.ROOT)) {
            case "enviada", "pendiente" -> "Enviada";
            case "en proceso", "entrevista" -> "En proceso";
            case "aceptada", "aceptado" -> "Aceptada";
            case "rechazada", "rechazado" -> "Rechazada";
            default -> valor;
        };
    }
}
