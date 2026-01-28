package gestortareastests;

import org.junit.jupiter.api.Test;
import vista.VentanaGestorTareas;
import static org.junit.jupiter.api.Assertions.*;
import javax.swing.*;

class VentanaGestorTareasTest {
    
    @Test
    void testVentanaSeCreaCorrectamente() {
        // Esta prueba verifica que la ventana se puede crear sin errores
        assertDoesNotThrow(() -> {
            VentanaGestorTareas ventana = new VentanaGestorTareas();
            assertNotNull(ventana);
            assertEquals("Gestor de Tareas", ventana.getTitle());
        });
    }
    
    @Test
    void testComponentesInicializados() {
        // Prueba de integración básica para la UI
        VentanaGestorTareas ventana = new VentanaGestorTareas();
        
        // Verificar que los componentes principales existen
        assertNotNull(ventana.getContentPane());
        
        // La ventana debe ser visible cuando se muestra
        ventana.setVisible(true);
        assertTrue(ventana.isVisible());
        ventana.setVisible(false);
    }
}
