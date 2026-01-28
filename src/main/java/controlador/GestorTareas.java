package controlador;

import modelo.Tarea;
import modelo.Prioridad;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class GestorTareas {
    private List<Tarea> tareas;
    private ValidadorTarea validador;
    
    public GestorTareas() {
        this.tareas = new ArrayList<>();
        this.validador = new ValidadorTarea();
    }
    
    public boolean agregarTarea(Tarea tarea) {
        if (tarea == null || !validador.validarTareaCompleta(tarea)) {
            return false;
        }
        
        // Verificar que no exista una tarea con el mismo ID
        if (obtenerTareaPorId(tarea.getId()).isPresent()) {
            return false;
        }
        
        return tareas.add(tarea);
    }
    
    public boolean eliminarTarea(String id) {
        if (id == null || id.trim().isEmpty()) {
            return false;
        }
        
        return tareas.removeIf(t -> t.getId().equals(id.trim()));
    }
    
    public Optional<Tarea> obtenerTareaPorId(String id) {
        if (id == null || id.trim().isEmpty()) {
            return Optional.empty();
        }
        
        return tareas.stream()
                .filter(t -> t.getId().equals(id.trim()))
                .findFirst();
    }
    
    public List<Tarea> obtenerTareasPorPrioridad(Prioridad prioridad) {
        if (prioridad == null) {
            return new ArrayList<>();
        }
        
        return tareas.stream()
                .filter(t -> t.getPrioridad() == prioridad)
                .collect(Collectors.toList());
    }
    
    public List<Tarea> obtenerTareasPendientes() {
        return tareas.stream()
                .filter(t -> !t.isCompletada())
                .collect(Collectors.toList());
    }
    
    public List<Tarea> obtenerTareasVencidas() {
        return tareas.stream()
                .filter(Tarea::estaVencida)
                .collect(Collectors.toList());
    }
    
    public boolean marcarTareaCompletada(String id) {
        Optional<Tarea> tarea = obtenerTareaPorId(id);
        if (tarea.isPresent()) {
            tarea.get().marcarCompletada();
            return true;
        }
        return false;
    }
    
    public int getTotalTareas() {
        return tareas.size();
    }
    
    public int getTareasCompletadas() {
        return (int) tareas.stream()
                .filter(Tarea::isCompletada)
                .count();
    }
    
    public double getPorcentajeCompletadas() {
        if (tareas.isEmpty()) {
            return 0.0;
        }
        return (getTareasCompletadas() * 100.0) / tareas.size();
    }
    
    public List<Tarea> getTodasTareas() {
        return new ArrayList<>(tareas);
    }
    
    public void limpiarTareasCompletadas() {
        tareas.removeIf(Tarea::isCompletada);
    }
}
