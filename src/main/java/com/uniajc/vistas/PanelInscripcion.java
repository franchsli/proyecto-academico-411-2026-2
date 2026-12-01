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

public class PanelInscripcion extends JPanel {

    private final DefaultTableModel modeloTabla;
    private final transient TableRowSorter<DefaultTableModel> sorter;
    private final JTable tabla;
    private final JTextField txtBuscar;
    private final JComboBox<String> cmbCriterio;

    public PanelInscripcion(VentanaPrincipal ventana) {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        JLabel titulo = new JLabel("GESTIÓN DE INSCRIPCIONES Y NOTAS");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 17));
        add(titulo, BorderLayout.NORTH);

        // --- Formulario de registro ---
        JPanel formulario = new JPanel(new GridLayout(2, 4, 8, 8));
        formulario.setBorder(BorderFactory.createTitledBorder("Registrar inscripción / nota"));

        JTextField txtEstudiante = new JTextField();
        JTextField txtGrupo = new JTextField();
        JTextField txtNota = new JTextField();
        JButton btnGuardar = new JButton("Registrar");
        JButton btnLimpiarCampos = new JButton("Limpiar campos");

        formulario.add(new JLabel("ID / Cód. Estudiante:"));
        formulario.add(txtEstudiante);
        formulario.add(new JLabel("Código de grupo:"));
        formulario.add(txtGrupo);
        formulario.add(new JLabel("Nota (0.0 - 5.0):"));
        formulario.add(txtNota);
        formulario.add(btnGuardar);
        formulario.add(btnLimpiarCampos);

        // --- Barra de filtro ---
        JPanel panelFiltro = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        panelFiltro.setBorder(BorderFactory.createTitledBorder("Buscar / Filtrar inscripción"));

        cmbCriterio = new JComboBox<>(new String[]{"Todos", "Estudiante", "Grupo", "Nota"});
        txtBuscar = new JTextField(20);
        JButton btnLimpiarFiltro = new JButton("Quitar filtro");

        panelFiltro.add(new JLabel("Buscar por:"));
        panelFiltro.add(cmbCriterio);
        panelFiltro.add(txtBuscar);
        panelFiltro.add(btnLimpiarFiltro);

        // --- Tabla ---
        modeloTabla = new DefaultTableModel(new Object[]{"Estudiante", "Grupo", "Nota"}, 0) {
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

        // --- Pie ---
        JPanel pie = new JPanel(new BorderLayout());
        JPanel accionesIzquierda = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        JButton btnEliminar = new JButton("Eliminar registro");
        accionesIzquierda.add(btnEliminar);

        JPanel accionesDerecha = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        JButton btnVolver = new JButton("Volver al Menú");
        btnVolver.addActionListener(e -> ventana.mostrarVista(VentanaPrincipal.VISTA_MENU));
        accionesDerecha.add(btnVolver);

        pie.add(accionesIzquierda, BorderLayout.WEST);
        pie.add(accionesDerecha, BorderLayout.EAST);

        // --- Eventos ---
        btnGuardar.addActionListener(e -> {
            String estudiante = txtEstudiante.getText().trim();
            String grupo = txtGrupo.getText().trim();
            String notaTexto = txtNota.getText().trim().replace(',', '.');

            if (estudiante.isEmpty() || grupo.isEmpty() || notaTexto.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Completa Estudiante, Grupo y Nota.", "Validación", JOptionPane.WARNING_MESSAGE);
                return;
            }

            double nota;
            try {
                nota = Double.parseDouble(notaTexto);
                if (nota < 0.0 || nota > 5.0) {
                    JOptionPane.showMessageDialog(this, "La nota debe estar entre 0.0 y 5.0.", "Validación", JOptionPane.WARNING_MESSAGE);
                    return;
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Ingresa una nota numérica válida (ej. 4.2).", "Validación", JOptionPane.WARNING_MESSAGE);
                return;
            }

            modeloTabla.addRow(new Object[]{estudiante, grupo, String.format("%.1f", nota)});
            txtEstudiante.setText("");
            txtGrupo.setText("");
            txtNota.setText("");
            txtEstudiante.requestFocus();
        });

        btnLimpiarCampos.addActionListener(e -> {
            txtEstudiante.setText("");
            txtGrupo.setText("");
            txtNota.setText("");
            txtEstudiante.requestFocus();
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
            JOptionPane.showMessageDialog(this, "Selecciona una inscripción en la tabla para eliminar.", "Aviso", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int confirmacion = JOptionPane.showConfirmDialog(
                this,
                "¿Seguro que deseas eliminar la inscripción seleccionada?",
                "Confirmar eliminación",
                JOptionPane.YES_NO_OPTION
        );
        if (confirmacion == JOptionPane.YES_OPTION) {
            int filaModelo = tabla.convertRowIndexToModel(filaVista);
            modeloTabla.removeRow(filaModelo);
        }
    }
}