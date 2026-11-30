package com.uniajc.vistas;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.regex.Pattern;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.RowFilter;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

public class PanelDocente extends JPanel {

    private final DefaultTableModel modeloTabla;
    private final transient TableRowSorter<DefaultTableModel> sorter;
    private final JTable tabla;
    private final JTextField txtBuscar;
    private final JComboBox<String> cmbCriterio;

    public PanelDocente(VentanaPrincipal ventana) {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        JLabel titulo = new JLabel("GESTIÓN DE DOCENTES");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 17));
        add(titulo, BorderLayout.NORTH);

        // --- Formulario de registro ---
        JPanel formulario = new JPanel(new GridLayout(2, 4, 8, 8));
        formulario.setBorder(BorderFactory.createTitledBorder("Registrar docente"));

        JTextField txtId = new JTextField();
        JTextField txtNombre = new JTextField();
        JTextField txtEspecialidad = new JTextField();
        JButton btnGuardar = new JButton("Registrar");
        JButton btnLimpiarCampos = new JButton("Limpiar campos");

        formulario.add(new JLabel("ID / Documento:"));
        formulario.add(txtId);
        formulario.add(new JLabel("Nombre completo:"));
        formulario.add(txtNombre);
        formulario.add(new JLabel("Especialidad:"));
        formulario.add(txtEspecialidad);
        formulario.add(btnGuardar);
        formulario.add(btnLimpiarCampos);

        // --- Barra de filtro ---
        JPanel panelFiltro = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        panelFiltro.setBorder(BorderFactory.createTitledBorder("Buscar / Filtrar"));

        cmbCriterio = new JComboBox<>(new String[]{"Todos", "ID", "Nombre", "Especialidad"});
        txtBuscar = new JTextField(20);
        JButton btnLimpiarFiltro = new JButton("Quitar filtro");

        panelFiltro.add(new JLabel("Buscar por:"));
        panelFiltro.add(cmbCriterio);
        panelFiltro.add(txtBuscar);
        panelFiltro.add(btnLimpiarFiltro);

        // --- Tabla con ordenamiento y filtro ---
        modeloTabla = new DefaultTableModel(new Object[]{"ID", "Nombre", "Especialidad"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        sorter = new TableRowSorter<>(modeloTabla);
        tabla = new JTable(modeloTabla);
        tabla.setRowSorter(sorter);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollTabla = new JScrollPane(tabla);

        // --- Acciones inferiores ---
        JPanel pie = new JPanel(new BorderLayout());
        JPanel accionesIzquierda = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        JButton btnEliminar = new JButton("Eliminar seleccionado");
        accionesIzquierda.add(btnEliminar);

        JPanel accionesDerecha = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        JButton btnVolver = new JButton("Volver al Menú");
        btnVolver.addActionListener(e -> ventana.mostrarVista(VentanaPrincipal.VISTA_MENU));
        accionesDerecha.add(btnVolver);

        pie.add(accionesIzquierda, BorderLayout.WEST);
        pie.add(accionesDerecha, BorderLayout.EAST);

        // --- Eventos ---
        btnGuardar.addActionListener(e -> {
            String id = txtId.getText().trim();
            String nombre = txtNombre.getText().trim();
            String especialidad = txtEspecialidad.getText().trim();

            if (id.isEmpty() || nombre.isEmpty() || especialidad.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Completa ID, Nombre y Especialidad.", "Validación", JOptionPane.WARNING_MESSAGE);
                return;
            }

            modeloTabla.addRow(new Object[]{id, nombre, especialidad});
            txtId.setText("");
            txtNombre.setText("");
            txtEspecialidad.setText("");
            txtId.requestFocus();
        });

        btnLimpiarCampos.addActionListener(e -> {
            txtId.setText("");
            txtNombre.setText("");
            txtEspecialidad.setText("");
            txtId.requestFocus();
        });

        btnEliminar.addActionListener(e -> eliminarFilaSeleccionada());

        btnLimpiarFiltro.addActionListener(e -> {
            txtBuscar.setText("");
            cmbCriterio.setSelectedIndex(0);
            aplicarFiltro();
        });

        cmbCriterio.addActionListener(e -> aplicarFiltro());
        txtBuscar.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                aplicarFiltro();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                aplicarFiltro();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                aplicarFiltro();
            }
        });

        JPanel bloqueSuperior = new JPanel(new BorderLayout(6, 6));
        bloqueSuperior.add(formulario, BorderLayout.NORTH);
        bloqueSuperior.add(panelFiltro, BorderLayout.SOUTH);

        add(bloqueSuperior, BorderLayout.NORTH);
        add(scrollTabla, BorderLayout.CENTER);
        add(pie, BorderLayout.SOUTH);
    }

    private void aplicarFiltro() {
        String texto = txtBuscar.getText().trim();
        if (texto.isEmpty()) {
            sorter.setRowFilter(null);
            return;
        }

        String regex = "(?i)" + Pattern.quote(texto);
        int indice = cmbCriterio.getSelectedIndex();
        if (indice == 0) {
            sorter.setRowFilter(RowFilter.regexFilter(regex, 0, 1, 2));
        } else {
            sorter.setRowFilter(RowFilter.regexFilter(regex, indice - 1));
        }
    }

    private void eliminarFilaSeleccionada() {
        int filaVista = tabla.getSelectedRow();
        if (filaVista == -1) {
            JOptionPane.showMessageDialog(this, "Selecciona un docente en la tabla para eliminar.", "Aviso", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int confirmacion = JOptionPane.showConfirmDialog(
                this,
                "¿Seguro que deseas eliminar el docente seleccionado?",
                "Confirmar eliminación",
                JOptionPane.YES_NO_OPTION
        );
        if (confirmacion == JOptionPane.YES_OPTION) {
            int filaModelo = tabla.convertRowIndexToModel(filaVista);
            modeloTabla.removeRow(filaModelo);
        }
    }
}