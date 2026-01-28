package modelo;

import java.time.LocalDate;

public class Tarea {
    private String id;
    private String titulo;
    private String descripcion;
    private Prioridad prioridad;
    private LocalDate fechaCreacion;
    private LocalDate fechaVencimiento;
    private boolean completada;
    
    public Tarea(String id, String titulo, String descripcion, Prioridad prioridad, 
                 LocalDate fechaVencimiento) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("El ID no puede ser nulo o vacío");
        }
        if (titulo == null || titulo.trim().isEmpty()) {
            throw new IllegalArgumentException("El título no puede ser nulo o vacío");
        }
        
        this.id = id.trim();
        this.titulo = titulo.trim();
        this.descripcion = (descripcion != null) ? descripcion.trim() : "";
        this.prioridad = (prioridad != null) ? prioridad : Prioridad.MEDIA;
        this.fechaCreacion = LocalDate.now();
        this.fechaVencimiento = fechaVencimiento;
        this.completada = false;
    }
    
    // Getters y setters
    public String getId() {
        return id;
    }
    
    public String getTitulo() {
        return titulo;
    }
    
    public void setTitulo(String titulo) {
        if (titulo == null || titulo.trim().isEmpty()) {
            throw new IllegalArgumentException("El título no puede ser nulo o vacío");
        }
        this.titulo = titulo.trim();
    }
    
    public String getDescripcion() {
        return descripcion;
    }
    
    public void setDescripcion(String descripcion) {
        this.descripcion = (descripcion != null) ? descripcion.trim() : "";
    }
    
    public Prioridad getPrioridad() {
        return prioridad;
    }
    
    public void setPrioridad(Prioridad prioridad) {
        this.prioridad = (prioridad != null) ? prioridad : Prioridad.MEDIA;
    }
    
    public LocalDate getFechaCreacion() {
        return fechaCreacion;
    }
    
    public LocalDate getFechaVencimiento() {
        return fechaVencimiento;
    }
    
    public void setFechaVencimiento(LocalDate fechaVencimiento) {
        this.fechaVencimiento = fechaVencimiento;
    }
    
    public boolean isCompletada() {
        return completada;
    }
    
    public void marcarCompletada() {
        this.completada = true;
    }
    
    public void marcarPendiente() {
        this.completada = false;
    }
    
    public boolean estaVencida() {
        if (fechaVencimiento == null) {
            return false;
        }
        return LocalDate.now().isAfter(fechaVencimiento) && !completada;
    }
    
    @Override
    public String toString() {
        return String.format("%s [%s] - %s", titulo, prioridad, 
                completada ? "Completada" : "Pendiente");
    }
}
