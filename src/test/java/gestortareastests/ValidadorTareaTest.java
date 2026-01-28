package gestortareastests;


import modelo.Tarea;
import modelo.Prioridad;
import org.junit.jupiter.api.Test;
import controlador.ValidadorTarea;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;
import java.time.LocalDate;

class ValidadorTareaTest {
    private ValidadorTarea validador;
    private Tarea tareaValida;
    
    @BeforeEach
    void setUp() {
        validador = new ValidadorTarea();
        tareaValida = new Tarea("TEST_001", "Tarea válida", 
            "Descripción válida", Prioridad.MEDIA, LocalDate.now().plusDays(5));
    }
    
    @Test
    void testValidarTituloValido() {
        assertTrue(validador.validarTitulo("Título válido"));
        assertTrue(validador.validarTitulo("123"));
        assertTrue(validador.validarTitulo("A".repeat(100)));
    }
    
    @Test
    void testValidarTituloInvalido() {
        assertFalse(validador.validarTitulo(null));
        assertFalse(validador.validarTitulo(""));
        assertFalse(validador.validarTitulo("  "));
        assertFalse(validador.validarTitulo("AB"));
        assertFalse(validador.validarTitulo("A".repeat(101)));
    }
    
    @Test
    void testValidarDescripcionValida() {
        assertTrue(validador.validarDescripcion(null));
        assertTrue(validador.validarDescripcion(""));
        assertTrue(validador.validarDescripcion("Descripción normal"));
        assertTrue(validador.validarDescripcion("A".repeat(500)));
    }
    
    @Test
    void testValidarDescripcionInvalida() {
        assertFalse(validador.validarDescripcion("A".repeat(501)));
    }
    
    @Test
    void testValidarFechaVencimientoValida() {
        assertTrue(validador.validarFechaVencimiento(null));
        assertTrue(validador.validarFechaVencimiento(LocalDate.now()));
        assertTrue(validador.validarFechaVencimiento(LocalDate.now().plusDays(1)));
    }
    
    @Test
    void testValidarFechaVencimientoInvalida() {
        assertFalse(validador.validarFechaVencimiento(LocalDate.now().minusDays(1)));
        assertFalse(validador.validarFechaVencimiento(LocalDate.now().minusYears(1)));
    }
    
    @Test
    void testValidarTareaCompletaValida() {
        assertTrue(validador.validarTareaCompleta(tareaValida));
    }
    
    @Test
    void testValidarTareaCompletaInvalida() {
        Tarea tareaInvalida = new Tarea("TEST_002", "AB", // Título muy corto
            "Desc", Prioridad.MEDIA, LocalDate.now().plusDays(5));
        assertFalse(validador.validarTareaCompleta(tareaInvalida));
    }
    
    @Test
    void testValidarTareaNula() {
        assertFalse(validador.validarTareaCompleta(null));
    }
    
    @Test
    void testObtenerErroresValidacionTareaValida() {
        String errores = validador.obtenerErroresValidacion(tareaValida);
        assertEquals("", errores);
    }
    
    @Test
    void testObtenerErroresValidacionTareaInvalida() {
        Tarea tareaInvalida = new Tarea("TEST_003", "AB", 
            "A".repeat(501), Prioridad.MEDIA, LocalDate.now().minusDays(1));
        
        String errores = validador.obtenerErroresValidacion(tareaInvalida);
        assertTrue(errores.contains("título"));
        assertTrue(errores.contains("descripción"));
        assertTrue(errores.contains("vencimiento"));
    }
    
    @Test
    void testObtenerErroresValidacionTareaNula() {
        String errores = validador.obtenerErroresValidacion(null);
        assertEquals("La tarea no puede ser nula", errores);
    }
}
