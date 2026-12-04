package com.dam.jobtrack.service;

import com.dam.jobtrack.config.HibernateUtil;
import com.dam.jobtrack.model.Contacto;
import com.dam.jobtrack.model.Empresa;
import com.dam.jobtrack.model.EmpresaOpcion;
import jakarta.persistence.EntityManager;

import java.time.LocalDate;
import java.util.List;
import java.util.function.Supplier;
import java.util.regex.Pattern;

/** Gestión de contactos de JobTrack. Equipo de Juan Antonio Moreno Hevilla y Óscar Ramírez Toro. */
public final class ContactosService {
    private static final Pattern EMAIL = Pattern.compile("[^\\s@]+@[^\\s@]+\\.[^\\s@]+");
    private final Supplier<EntityManager> abrir;

    /** Datos del formulario y listado que se pueden usar después de cerrar la sesión. */
    public record Datos(Integer id, EmpresaOpcion empresa, String nombre, String email,
                        String telefono, String puesto, LocalDate fechaContacto, String notas) {
    }

    public ContactosService() {
        this(HibernateUtil::getEntityManager);
    }

    ContactosService(Supplier<EntityManager> abrir) {
        this.abrir = abrir;
    }

    public List<EmpresaOpcion> empresas() {
        return HibernateUtil.enTransaccion(abrir, manager -> manager.createQuery("""
                select new com.dam.jobtrack.model.EmpresaOpcion(e.id, e.nombre)
                from Empresa e order by e.nombre, e.id
                """, EmpresaOpcion.class).getResultList());
    }

    public List<Datos> listar() {
        return HibernateUtil.enTransaccion(abrir, manager -> manager.createQuery("""
                select c from Contacto c join fetch c.empresa order by c.nombre, c.id
                """, Contacto.class).getResultList().stream().map(ContactosService::datos).toList());
    }

    public Datos guardar(Datos entrada) {
        if (entrada.empresa() == null || entrada.empresa().id() == null) {
            throw new IllegalArgumentException("Selecciona la empresa del contacto.");
        }
        String nombre = ValidacionGestion.texto(entrada.nombre(), "El nombre", 150, true);
        String email = ValidacionGestion.texto(entrada.email(), "El correo electrónico", 254, true);
        if (!EMAIL.matcher(email).matches()) {
            throw new IllegalArgumentException("Introduce un correo electrónico válido.");
        }
        String telefono = ValidacionGestion.texto(entrada.telefono(), "El teléfono", 40, false);
        String puesto = ValidacionGestion.texto(entrada.puesto(), "El puesto", 150, false);
        LocalDate fecha = ValidacionGestion.fecha(entrada.fechaContacto());
        String notas = ValidacionGestion.texto(entrada.notas(), "Las notas", 16000, false);

        return HibernateUtil.enTransaccion(abrir, manager -> {
            Empresa empresa = manager.find(Empresa.class, entrada.empresa().id());
            if (empresa == null) {
                throw new IllegalArgumentException("La empresa del contacto ya no existe.");
            }
            Contacto contacto = entrada.id() == null ? new Contacto() : buscar(manager, entrada.id());
            contacto.setEmpresa(empresa);
            contacto.setNombre(nombre);
            contacto.setEmail(email);
            contacto.setTelefono(telefono);
            contacto.setCargo(puesto);
            contacto.setFechaContacto(fecha);
            contacto.setNotas(notas);
            if (entrada.id() == null) {
                manager.persist(contacto);
            }
            return datos(contacto);
        });
    }

    public void borrar(int id) {
        HibernateUtil.enTransaccion(abrir, manager -> {
            manager.remove(buscar(manager, id));
            return null;
        });
    }

    private static Contacto buscar(EntityManager manager, int id) {
        Contacto contacto = manager.find(Contacto.class, id);
        if (contacto == null) {
            throw new IllegalArgumentException("El contacto ya no existe.");
        }
        return contacto;
    }

    private static Datos datos(Contacto contacto) {
        Empresa empresa = contacto.getEmpresa();
        return new Datos(contacto.getId(), new EmpresaOpcion(empresa.getId(), empresa.getNombre()),
                contacto.getNombre(), contacto.getEmail(), contacto.getTelefono(), contacto.getCargo(),
                contacto.getFechaContacto(), contacto.getNotas());
    }
}
