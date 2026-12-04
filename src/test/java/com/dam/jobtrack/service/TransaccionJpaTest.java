package com.dam.jobtrack.service;

import com.dam.jobtrack.config.HibernateUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import org.junit.jupiter.api.Test;
import org.mockito.MockMakers;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.withSettings;

/** Prueba de rollback. Equipo de Juan Antonio Moreno Hevilla y Óscar Ramírez Toro. */
class TransaccionJpaTest {
    @Test
    void revierteLaOperacionYLiberaElEntityManagerSiFalla() {
        EntityManager manager = mock(EntityManager.class, withSettings().mockMaker(MockMakers.PROXY));
        EntityTransaction transaccion = mock(EntityTransaction.class, withSettings().mockMaker(MockMakers.PROXY));
        when(manager.getTransaction()).thenReturn(transaccion);
        when(transaccion.isActive()).thenReturn(true);
        IllegalStateException error = new IllegalStateException("Fallo de prueba");

        assertSame(error, assertThrows(IllegalStateException.class,
                () -> HibernateUtil.enTransaccion(() -> manager, em -> { throw error; })));
        verify(transaccion).begin();
        verify(transaccion).rollback();
        verify(transaccion, never()).commit();
        verify(manager).close();
    }
}
