package gestortareastests;

import modelo.Tarea;
import modelo.Prioridad;
import org.junit.jupiter.api.Test;

import controlador.GestorTareas;

import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

class GestorTareasTest {
    private GestorTareas gestor;
    private Tarea tarea1;
    private Tarea tarea2;
    private Tarea tarea3;
    
    @BeforeEach
    void setUp() {
        gestor = new GestorTareas();
        
        tarea1 = new Tarea("T001", "Tarea Alta", 
            "Descripción 1", Prioridad.ALTA, LocalDate.now().plusDays(3));
        
        tarea2 = new Tarea("T002", "Tarea Media", 
            "Descripción 2", Prioridad.MEDIA, LocalDate.now().plusDays(5));
        
        tarea3 = new Tarea("T003", "Tarea Baja", 
            "Descripción 3", Prioridad.BAJA, LocalDate.now().plusDays(1));
    }
    
    @Test
    void testAgregarTareaValida() {
        assertTrue(gestor.agregarTarea(tarea1));
        assertEquals(1, gestor.getTotalTareas());
    }
    
    @Test
    void testAgregarTareaNula() {
        assertFalse(gestor.agregarTarea(null));
        assertEquals(0, gestor.getTotalTareas());
    }
    
    @Test
    void testAgregarTareaDuplicada() {
        gestor.agregarTarea(tarea1);
        Tarea tareaDuplicada = new Tarea("T001", "Otra tarea", 
            "Desc", Prioridad.MEDIA, LocalDate.now());
        assertFalse(gestor.agregarTarea(tareaDuplicada));
        assertEquals(1, gestor.getTotalTareas());
    }
    
    @Test
    void testEliminarTareaExistente() {
        gestor.agregarTarea(tarea1);
        assertTrue(gestor.eliminarTarea("T001"));
        assertEquals(0, gestor.getTotalTareas());
    }
    
    @Test
    void testEliminarTareaInexistente() {
        gestor.agregarTarea(tarea1);
        assertFalse(gestor.eliminarTarea("T999"));
        assertEquals(1, gestor.getTotalTareas());
    }
    
    @Test
    void testEliminarTareaConIdNulo() {
        assertFalse(gestor.eliminarTarea(null));
        assertFalse(gestor.eliminarTarea(""));
    }
    
    @Test
    void testObtenerTareaPorIdExistente() {
        gestor.agregarTarea(tarea1);
        Optional<Tarea> resultado = gestor.obtenerTareaPorId("T001");
        assertTrue(resultado.isPresent());
        assertEquals("Tarea Alta", resultado.get().getTitulo());
    }
    
    @Test
    void testObtenerTareaPorIdInexistente() {
        gestor.agregarTarea(tarea1);
        Optional<Tarea> resultado = gestor.obtenerTareaPorId("T999");
        assertFalse(resultado.isPresent());
    }
    
    @Test
    void testObtenerTareasPorPrioridad() {
        gestor.agregarTarea(tarea1); // ALTA
        gestor.agregarTarea(tarea2); // MEDIA
        gestor.agregarTarea(tarea3); // BAJA
        
        List<Tarea> tareasAltas = gestor.obtenerTareasPorPrioridad(Prioridad.ALTA);
        assertEquals(1, tareasAltas.size());
        assertEquals("Tarea Alta", tareasAltas.get(0).getTitulo());
    }
    
    @Test
    void testObtenerTareasPendientes() {
        gestor.agregarTarea(tarea1);
        gestor.agregarTarea(tarea2);
        gestor.marcarTareaCompletada("T001");
        
        List<Tarea> pendientes = gestor.obtenerTareasPendientes();
        assertEquals(1, pendientes.size());
        assertEquals("Tarea Media", pendientes.get(0).getTitulo());
    }
    
    @Test
    void testMarcarTareaCompletadaExistente() {
        gestor.agregarTarea(tarea1);
        assertTrue(gestor.marcarTareaCompletada("T001"));
        assertEquals(1, gestor.getTareasCompletadas());
    }
    
    @Test
    void testMarcarTareaCompletadaInexistente() {
        assertFalse(gestor.marcarTareaCompletada("T999"));
    }
    
    @Test
    void testGetPorcentajeCompletadas() {
        assertEquals(0.0, gestor.getPorcentajeCompletadas());
        
        gestor.agregarTarea(tarea1);
        gestor.agregarTarea(tarea2);
        gestor.marcarTareaCompletada("T001");
        
        assertEquals(50.0, gestor.getPorcentajeCompletadas());
    }
    
    @Test
    void testLimpiarTareasCompletadas() {
        gestor.agregarTarea(tarea1);
        gestor.agregarTarea(tarea2);
        gestor.marcarTareaCompletada("T001");
        
        assertEquals(2, gestor.getTotalTareas());
        gestor.limpiarTareasCompletadas();
        assertEquals(1, gestor.getTotalTareas());
        assertEquals("Tarea Media", gestor.getTodasTareas().get(0).getTitulo());
    }
    
    @Test
    void testObtenerTareasVencidas() {
        // Crear tarea con fecha válida para pasar validación
        Tarea tareaVencida = new Tarea("T004", "Tarea vencida", 
            "Desc", Prioridad.MEDIA, LocalDate.now().plusDays(5));
        
        // Agregar al gestor (pasa validación)
        gestor.agregarTarea(tareaVencida);
        
        // Ahora cambiar la fecha a pasada (fuera de la validación)
        tareaVencida.setFechaVencimiento(LocalDate.now().minusDays(1));
        
        gestor.agregarTarea(tarea1);
        
        List<Tarea> vencidas = gestor.obtenerTareasVencidas();
        assertEquals(1, vencidas.size());
        assertEquals("Tarea vencida", vencidas.get(0).getTitulo());
    }
}
