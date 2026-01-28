package controlador;

import modelo.Tarea;

import java.time.LocalDate;

public class ValidadorTarea {
    
    public boolean validarTitulo(String titulo) {
        if (titulo == null || titulo.trim().isEmpty()) {
            return false;
        }
        return titulo.trim().length() >= 3 && titulo.trim().length() <= 100;
    }
    
    public boolean validarDescripcion(String descripcion) {
        if (descripcion == null) {
            return true; // Descripción es opcional
        }
        return descripcion.trim().length() <= 500;
    }
    
    public boolean validarFechaVencimiento(LocalDate fecha) {
        if (fecha == null) {
            return true; // Fecha es opcional
        }
        return !fecha.isBefore(LocalDate.now());
    }
    
    public boolean validarTareaCompleta(Tarea tarea) {
        if (tarea == null) {
            return false;
        }
        
        return validarTitulo(tarea.getTitulo()) &&
               validarDescripcion(tarea.getDescripcion()) &&
               validarFechaVencimiento(tarea.getFechaVencimiento());
    }
    
    public String obtenerErroresValidacion(Tarea tarea) {
        if (tarea == null) {
            return "La tarea no puede ser nula";
        }
        
        StringBuilder errores = new StringBuilder();
        
        if (!validarTitulo(tarea.getTitulo())) {
            errores.append("El título debe tener entre 3 y 100 caracteres\n");
        }
        
        if (!validarDescripcion(tarea.getDescripcion())) {
            errores.append("La descripción no puede exceder los 500 caracteres\n");
        }
        
        if (!validarFechaVencimiento(tarea.getFechaVencimiento())) {
            errores.append("La fecha de vencimiento no puede ser en el pasado\n");
        }
        
        return errores.toString().trim();
    }
}
