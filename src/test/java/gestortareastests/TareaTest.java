package gestortareastests;

import org.junit.jupiter.api.Test;

import modelo.Prioridad;
import modelo.Tarea;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;
import java.time.LocalDate;

class TareaTest {
    private Tarea tarea;
    
    @BeforeEach
    void setUp() {
        tarea = new Tarea("TEST_001", "Tarea de prueba", 
            "Descripción de prueba", Prioridad.ALTA, LocalDate.now().plusDays(7));
    }
    
    @Test
    void testCreacionTareaValida() {
        assertNotNull(tarea);
        assertEquals("TEST_001", tarea.getId());
        assertEquals("Tarea de prueba", tarea.getTitulo());
        assertEquals(Prioridad.ALTA, tarea.getPrioridad());
        assertFalse(tarea.isCompletada());
    }
    
    @Test
    void testCreacionTareaConTituloNulo() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Tarea("TEST_002", null, "Desc", Prioridad.MEDIA, LocalDate.now());
        });
    }
    
    @Test
    void testCreacionTareaConTituloVacio() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Tarea("TEST_003", "   ", "Desc", Prioridad.MEDIA, LocalDate.now());
        });
    }
    
    @Test
    void testCreacionTareaConIdNulo() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Tarea(null, "Título", "Desc", Prioridad.MEDIA, LocalDate.now());
        });
    }
    
    @Test
    void testMarcarCompletada() {
        assertFalse(tarea.isCompletada());
        tarea.marcarCompletada();
        assertTrue(tarea.isCompletada());
    }
    
    @Test
    void testMarcarPendiente() {
        tarea.marcarCompletada();
        assertTrue(tarea.isCompletada());
        tarea.marcarPendiente();
        assertFalse(tarea.isCompletada());
    }
    
    @Test
    void testEstaVencida() {
        // Tarea con fecha en el pasado y no completada
        Tarea tareaVencida = new Tarea("TEST_004", "Tarea vencida", 
            "Desc", Prioridad.MEDIA, LocalDate.now().minusDays(1));
        assertTrue(tareaVencida.estaVencida());
        
        // Tarea completada no está vencida aunque la fecha haya pasado
        tareaVencida.marcarCompletada();
        assertFalse(tareaVencida.estaVencida());
    }
    
    @Test
    void testSetTituloValido() {
        tarea.setTitulo("Nuevo título");
        assertEquals("Nuevo título", tarea.getTitulo());
    }
    
    @Test
    void testSetTituloInvalido() {
        assertThrows(IllegalArgumentException.class, () -> {
            tarea.setTitulo("");
        });
    }
    
    @Test
    void testSetDescripcionNula() {
        tarea.setDescripcion(null);
        assertEquals("", tarea.getDescripcion());
    }
    
    @Test
    void testSetPrioridadNula() {
        tarea.setPrioridad(null);
        assertEquals(Prioridad.MEDIA, tarea.getPrioridad()); // Valor por defecto
    }
    
    @Test
    void testToString() {
        String str = tarea.toString();
        assertTrue(str.contains("Tarea de prueba"));
        assertTrue(str.contains("ALTA"));
    }
}
