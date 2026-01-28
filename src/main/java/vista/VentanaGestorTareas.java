package vista;

import modelo.Tarea;
import modelo.Prioridad;
import controlador.GestorTareas;
import controlador.ValidadorTarea;
import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class VentanaGestorTareas extends JFrame {
    private GestorTareas gestor;
    private ValidadorTarea validador;
    private DefaultListModel<String> listModel;
    private JList<String> tareasList;
    private JTextField tituloField;
    private JTextArea descripcionArea;
    private JComboBox<Prioridad> prioridadCombo;
    private JTextField fechaField;
    private JLabel estadisticasLabel;
    
    public VentanaGestorTareas() {
        this.gestor = new GestorTareas();
        this.validador = new ValidadorTarea();
        initComponents();
    }
    
    private void initComponents() {
        setTitle("Gestor de Tareas");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 650);
        setLayout(new BorderLayout(10, 10));
        
        // Panel principal con margen
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // ========== PANEL SUPERIOR: ESTADÍSTICAS ==========
        JPanel statsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        statsPanel.setBorder(BorderFactory.createTitledBorder("Estadísticas"));
        estadisticasLabel = new JLabel("Total: 0 | Completadas: 0 (0%) | Pendientes: 0 | Vencidas: 0");
        estadisticasLabel.setFont(new Font("Arial", Font.BOLD, 12));
        statsPanel.add(estadisticasLabel);
        
        // ========== PANEL CENTRAL IZQUIERDA: ENTRADA DE DATOS ==========
        JPanel inputPanel = new JPanel(new GridBagLayout());
        inputPanel.setBorder(BorderFactory.createTitledBorder("Nueva Tarea"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;
        
        // Título
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        inputPanel.add(new JLabel("Título*:"), gbc);
        
        gbc.gridx = 1; gbc.gridy = 0; gbc.weightx = 1.0;
        tituloField = new JTextField(25);
        tituloField.setToolTipText("Entre 3 y 100 caracteres");
        inputPanel.add(tituloField, gbc);
        
        // Descripción
        gbc.gridx = 0; gbc.gridy = 1;
        inputPanel.add(new JLabel("Descripción:"), gbc);
        
        gbc.gridx = 1; gbc.gridy = 1;
        descripcionArea = new JTextArea(4, 25);
        descripcionArea.setLineWrap(true);
        descripcionArea.setWrapStyleWord(true);
        descripcionArea.setToolTipText("Máximo 500 caracteres (opcional)");
        JScrollPane scrollDesc = new JScrollPane(descripcionArea);
        inputPanel.add(scrollDesc, gbc);
        
        // Prioridad
        gbc.gridx = 0; gbc.gridy = 2;
        inputPanel.add(new JLabel("Prioridad:"), gbc);
        
        gbc.gridx = 1; gbc.gridy = 2;
        prioridadCombo = new JComboBox<>(Prioridad.values());
        prioridadCombo.setSelectedItem(Prioridad.MEDIA);
        inputPanel.add(prioridadCombo, gbc);
        
        // Fecha de vencimiento
        gbc.gridx = 0; gbc.gridy = 3;
        inputPanel.add(new JLabel("Fecha (dd/MM/yyyy):"), gbc);
        
        gbc.gridx = 1; gbc.gridy = 3;
        JPanel fechaPanel = new JPanel(new BorderLayout(5, 0));
        fechaField = new JTextField(10);
        fechaField.setToolTipText("Formato: dd/MM/yyyy (opcional)");
        fechaPanel.add(fechaField, BorderLayout.CENTER);
        
        // Botón para fecha actual
        JButton hoyBtn = new JButton("Hoy");
        hoyBtn.setToolTipText("Establecer fecha actual");
        hoyBtn.addActionListener(e -> {
            fechaField.setText(LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
        });
        fechaPanel.add(hoyBtn, BorderLayout.EAST);
        inputPanel.add(fechaPanel, gbc);
        
        // Botón Agregar (más grande y visible)
        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        JButton agregarBtn = new JButton("➕ AGREGAR TAREA");
        agregarBtn.setFont(new Font("Arial", Font.BOLD, 14));
        agregarBtn.setBackground(new Color(46, 125, 50)); // Verde
        agregarBtn.setForeground(Color.BLACK);
        agregarBtn.setFocusPainted(false);
        agregarBtn.setPreferredSize(new Dimension(200, 40));
        agregarBtn.addActionListener(e -> agregarTarea());
        inputPanel.add(agregarBtn, gbc);
        
        // ========== PANEL CENTRAL DERECHA: LISTA DE TAREAS ==========
        JPanel listPanel = new JPanel(new BorderLayout(5, 5));
        listPanel.setBorder(BorderFactory.createTitledBorder("Tareas Registradas"));
        
        listModel = new DefaultListModel<>();
        tareasList = new JList<>(listModel);
        tareasList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tareasList.setFont(new Font("Monospaced", Font.PLAIN, 12));
        
        // Renderer personalizado para colores
        tareasList.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                    int index, boolean isSelected, boolean cellHasFocus) {
                Component c = super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                
                String texto = value.toString();
                if (texto.contains("[VENCIDA]")) {
                    c.setForeground(Color.RED);
                    c.setFont(c.getFont().deriveFont(Font.BOLD));
                } else if (texto.contains("✓")) {
                    c.setForeground(new Color(0, 100, 0)); // Verde oscuro
                } else if (texto.contains("[CRITICA]")) {
                    c.setForeground(Color.ORANGE);
                    c.setFont(c.getFont().deriveFont(Font.BOLD));
                } else if (texto.contains("[ALTA]")) {
                    c.setForeground(new Color(200, 0, 0)); // Rojo oscuro
                }
                
                if (isSelected) {
                    c.setBackground(new Color(220, 240, 255));
                }
                
                return c;
            }
        });
        
        JScrollPane scrollList = new JScrollPane(tareasList);
        scrollList.setPreferredSize(new Dimension(450, 400));
        listPanel.add(scrollList, BorderLayout.CENTER);
        
        // ========== PANEL INFERIOR: BOTONES DE ACCIÓN ==========
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        buttonPanel.setBorder(BorderFactory.createTitledBorder("Acciones"));
        
        // Botón Completar
        JButton completarBtn = new JButton("✅ Completar");
        completarBtn.setToolTipText("Marcar tarea seleccionada como completada");
        completarBtn.addActionListener(e -> marcarCompletada());
        
        // Botón Eliminar
        JButton eliminarBtn = new JButton("🗑️ Eliminar");
        eliminarBtn.setToolTipText("Eliminar tarea seleccionada");
        eliminarBtn.setForeground(Color.RED);
        eliminarBtn.addActionListener(e -> eliminarTarea());
        
        // Botón Limpiar Completadas
        JButton limpiarBtn = new JButton("🧹 Limpiar Completadas");
        limpiarBtn.setToolTipText("Eliminar todas las tareas completadas");
        limpiarBtn.addActionListener(e -> limpiarTareasCompletadas());
        
        // Botón Limpiar Campos
        JButton limpiarCamposBtn = new JButton("✏️ Limpiar Campos");
        limpiarCamposBtn.setToolTipText("Limpiar formulario de entrada");
        limpiarCamposBtn.addActionListener(e -> limpiarCampos());
        
        buttonPanel.add(completarBtn);
        buttonPanel.add(eliminarBtn);
        buttonPanel.add(limpiarBtn);
        buttonPanel.add(limpiarCamposBtn);
        
        // ========== ORGANIZAR COMPONENTES ==========
        // Panel central dividido
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, inputPanel, listPanel);
        splitPane.setResizeWeight(0.4); // 40% izquierda, 60% derecha
        splitPane.setDividerLocation(350);
        
        mainPanel.add(statsPanel, BorderLayout.NORTH);
        mainPanel.add(splitPane, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        add(mainPanel);
        
        // Agregar algunas tareas de ejemplo
        agregarTareasEjemplo();
        actualizarLista();
        actualizarEstadisticas();
        
        // Centrar ventana
        setLocationRelativeTo(null);
    }
    
    private void agregarTarea() {
        String titulo = tituloField.getText().trim();
        String descripcion = descripcionArea.getText().trim();
        Prioridad prioridad = (Prioridad) prioridadCombo.getSelectedItem();
        String fechaTexto = fechaField.getText().trim();
        
        // Validar título
        if (!validador.validarTitulo(titulo)) {
            JOptionPane.showMessageDialog(this, 
                "❌ El título debe tener entre 3 y 100 caracteres",
                "Error de validación", JOptionPane.ERROR_MESSAGE);
            tituloField.requestFocus();
            return;
        }
        
        // Validar descripción
        if (!validador.validarDescripcion(descripcion)) {
            JOptionPane.showMessageDialog(this,
                "❌ La descripción no puede exceder los 500 caracteres",
                "Error de validación", JOptionPane.ERROR_MESSAGE);
            descripcionArea.requestFocus();
            return;
        }
        
        // Parsear fecha
        LocalDate fechaVencimiento = null;
        if (!fechaTexto.isEmpty()) {
            try {
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
                fechaVencimiento = LocalDate.parse(fechaTexto, formatter);
                
                if (!validador.validarFechaVencimiento(fechaVencimiento)) {
                    JOptionPane.showMessageDialog(this,
                        "❌ La fecha de vencimiento no puede ser en el pasado",
                        "Error de validación", JOptionPane.ERROR_MESSAGE);
                    fechaField.requestFocus();
                    return;
                }
            } catch (DateTimeParseException e) {
                JOptionPane.showMessageDialog(this,
                    "❌ Formato de fecha inválido. Use dd/MM/yyyy (ej: 25/12/2024)",
                    "Error de formato", JOptionPane.ERROR_MESSAGE);
                fechaField.requestFocus();
                fechaField.selectAll();
                return;
            }
        }
        
        // Generar ID único
        String id = "TAREA_" + System.currentTimeMillis();
        
        // Crear y agregar tarea
        try {
            Tarea tarea = new Tarea(id, titulo, descripcion, prioridad, fechaVencimiento);
            
            if (gestor.agregarTarea(tarea)) {
                actualizarLista();
                actualizarEstadisticas();
                limpiarCampos();
                
                // Mensaje de éxito con detalles
                String mensaje = String.format(
                    "✅ Tarea agregada exitosamente:\n" +
                    "• Título: %s\n" +
                    "• Prioridad: %s\n" +
                    "• Fecha: %s",
                    titulo, 
                    prioridad,
                    fechaVencimiento != null ? 
                        fechaVencimiento.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) : 
                        "Sin fecha"
                );
                
                JOptionPane.showMessageDialog(this,
                    mensaje,
                    "Éxito", JOptionPane.INFORMATION_MESSAGE);
                
                // Seleccionar la tarea recién agregada
                int lastIndex = listModel.getSize() - 1;
                if (lastIndex >= 0) {
                    tareasList.setSelectedIndex(lastIndex);
                    tareasList.ensureIndexIsVisible(lastIndex);
                }
            } else {
                JOptionPane.showMessageDialog(this,
                    "❌ Error al agregar la tarea (posible ID duplicado)",
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this,
                "❌ Error: " + e.getMessage(),
                "Error de datos", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void marcarCompletada() {
        int selectedIndex = tareasList.getSelectedIndex();
        if (selectedIndex == -1) {
            JOptionPane.showMessageDialog(this,
                "⚠️ Seleccione una tarea de la lista",
                "Advertencia", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        String item = listModel.get(selectedIndex);
        try {
            // Extraer ID de la cadena
            String[] parts = item.split(" - ");
            if (parts.length > 0) {
                String idPart = parts[0];
                String id = idPart.split(": ")[1];
                
                if (gestor.marcarTareaCompletada(id)) {
                    actualizarLista();
                    actualizarEstadisticas();
                    
                    // Mostrar mensaje con nombre de tarea
                    String nombreTarea = parts.length > 1 ? parts[1].split(" \\[")[0] : "la tarea";
                    JOptionPane.showMessageDialog(this,
                        String.format("✅ Tarea '%s' marcada como completada", nombreTarea),
                        "Éxito", JOptionPane.INFORMATION_MESSAGE);
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "❌ Error al procesar la tarea seleccionada",
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void eliminarTarea() {
        int selectedIndex = tareasList.getSelectedIndex();
        if (selectedIndex == -1) {
            JOptionPane.showMessageDialog(this,
                "⚠️ Seleccione una tarea de la lista",
                "Advertencia", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        String item = listModel.get(selectedIndex);
        try {
            // Extraer información de la tarea
            String[] parts = item.split(" - ");
            if (parts.length > 0) {
                String idPart = parts[0];
                String id = idPart.split(": ")[1];
                String nombreTarea = parts.length > 1 ? parts[1].split(" \\[")[0] : "Tarea sin nombre";
                
                int confirm = JOptionPane.showConfirmDialog(this,
                    String.format("¿Está seguro de eliminar la tarea:\n\"%s\"?", nombreTarea),
                    "Confirmar eliminación", 
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE);
                
                if (confirm == JOptionPane.YES_OPTION) {
                    if (gestor.eliminarTarea(id)) {
                        actualizarLista();
                        actualizarEstadisticas();
                        JOptionPane.showMessageDialog(this,
                            String.format("🗑️ Tarea '%s' eliminada exitosamente", nombreTarea),
                            "Éxito", JOptionPane.INFORMATION_MESSAGE);
                    }
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "❌ Error al eliminar la tarea",
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void limpiarTareasCompletadas() {
        int totalAntes = gestor.getTotalTareas();
        if (totalAntes == 0) {
            JOptionPane.showMessageDialog(this,
                "ℹ️ No hay tareas para limpiar",
                "Información", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        int completadas = gestor.getTareasCompletadas();
        if (completadas == 0) {
            JOptionPane.showMessageDialog(this,
                "ℹ️ No hay tareas completadas para eliminar",
                "Información", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        int confirm = JOptionPane.showConfirmDialog(this,
            String.format("¿Eliminar %d tarea(s) completada(s)?", completadas),
            "Confirmar limpieza", 
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);
        
        if (confirm == JOptionPane.YES_OPTION) {
            gestor.limpiarTareasCompletadas();
            actualizarLista();
            actualizarEstadisticas();
            
            int eliminadas = totalAntes - gestor.getTotalTareas();
            JOptionPane.showMessageDialog(this,
                String.format("🧹 Se eliminaron %d tarea(s) completada(s)", eliminadas),
                "Información", JOptionPane.INFORMATION_MESSAGE);
        }
    }
    
    private void actualizarLista() {
        listModel.clear();
        for (Tarea tarea : gestor.getTodasTareas()) {
            String estado = tarea.isCompletada() ? "✓" : "✗";
            String vencida = tarea.estaVencida() ? " [VENCIDA]" : "";
            String fechaStr = tarea.getFechaVencimiento() != null ? 
                tarea.getFechaVencimiento().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) : 
                "Sin fecha";
            
            // Formato mejorado para visualización
            String item = String.format("ID: %s - %s [%s] %s%s (Vence: %s)",
                tarea.getId().substring(0, Math.min(tarea.getId().length(), 12)) + "...",
                tarea.getTitulo(), 
                tarea.getPrioridad(),
                estado, 
                vencida, 
                fechaStr);
            listModel.addElement(item);
        }
    }
    
    private void actualizarEstadisticas() {
        int total = gestor.getTotalTareas();
        int completadas = gestor.getTareasCompletadas();
        double porcentaje = gestor.getPorcentajeCompletadas();
        int vencidas = gestor.obtenerTareasVencidas().size();
        int pendientes = total - completadas;
        
        // Colorizar estadísticas
        String stats = String.format(
            "<html><b>Total:</b> %d | <font color='green'><b>Completadas:</b> %d (%.1f%%)</font> | " +
            "<b>Pendientes:</b> %d | <font color='%s'><b>Vencidas:</b> %d</font></html>",
            total, completadas, porcentaje, pendientes,
            vencidas > 0 ? "red" : "black", vencidas);
        
        estadisticasLabel.setText(stats);
    }
    
    private void limpiarCampos() {
        tituloField.setText("");
        descripcionArea.setText("");
        prioridadCombo.setSelectedItem(Prioridad.MEDIA);
        fechaField.setText("");
        tituloField.requestFocus();
    }
    
    private void agregarTareasEjemplo() {
        LocalDate hoy = LocalDate.now();
        
        try {
            Tarea t1 = new Tarea("TAREA_1", "Revisar documentación del proyecto", 
                "Revisar la documentación técnica y de usuario del sistema GestorTareas", 
                Prioridad.ALTA, hoy.plusDays(7));
            
            Tarea t2 = new Tarea("TAREA_2", "Comprar suministros de oficina", 
                "Compra de materiales: papel, tinta, carpetas, etc.", 
                Prioridad.MEDIA, hoy.plusDays(3));
            
            Tarea t3 = new Tarea("TAREA_3", "Enviar reporte mensual de actividades", 
                "Preparar y enviar el reporte de actividades del mes al departamento de gerencia", 
                Prioridad.CRITICA, hoy.plusDays(1));
            
            Tarea t4 = new Tarea("TAREA_4", "Reunión de equipo de desarrollo", 
                "Reunión semanal para revisar avances y planificar próximas tareas", 
                Prioridad.MEDIA, hoy.plusDays(2));
            
            gestor.agregarTarea(t1);
            gestor.agregarTarea(t2);
            gestor.agregarTarea(t3);
            gestor.agregarTarea(t4);
            
            // Marcar algunas como completadas de ejemplo
            gestor.marcarTareaCompletada("TAREA_1");
            gestor.marcarTareaCompletada("TAREA_4");
        } catch (Exception e) {
            System.err.println("Error al agregar tareas de ejemplo: " + e.getMessage());
        }
    }
    
    public static void main(String[] args) {
        try {
            // Establecer Look and Feel del sistema
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            System.err.println("Error al establecer Look and Feel: " + e.getMessage());
        }
        
        SwingUtilities.invokeLater(() -> {
            VentanaGestorTareas ventana = new VentanaGestorTareas();
            ventana.setVisible(true);
            
            // Mostrar mensaje de bienvenida
            JOptionPane.showMessageDialog(ventana,
                "¡Bienvenido al Gestor de Tareas!\n\n" +
                "Características:\n" +
                "• Agrega nuevas tareas con título, descripción y prioridad\n" +
                "• Marca tareas como completadas\n" +
                "• Elimina tareas individualmente\n" +
                "• Limpia todas las tareas completadas\n" +
                "• Visualiza estadísticas en tiempo real\n\n" +
                "Se han cargado 4 tareas de ejemplo para comenzar.",
                "Bienvenida",
                JOptionPane.INFORMATION_MESSAGE);
        });
    }
}