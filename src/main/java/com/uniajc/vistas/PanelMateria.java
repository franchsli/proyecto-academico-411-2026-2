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

public class PanelMateria extends JPanel {

    private final DefaultTableModel modeloTabla;
    private final transient TableRowSorter<DefaultTableModel> sorter;
    private final JTable tabla;
    private final JTextField txtBuscar;
    private final JComboBox<String> cmbCriterio;

    public PanelMateria(VentanaPrincipal ventana) {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        JLabel titulo = new JLabel("GESTIÓN DE MATERIAS");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 17));
        add(titulo, BorderLayout.NORTH);

        // --- Formulario de registro ---
        JPanel formulario = new JPanel(new GridLayout(2, 4, 8, 8));
        formulario.setBorder(BorderFactory.createTitledBorder("Registrar materia"));

        JTextField txtCodigo = new JTextField();
        JTextField txtNombre = new JTextField();
        JTextField txtCreditos = new JTextField();
        JButton btnGuardar = new JButton("Registrar");
        JButton btnLimpiarCampos = new JButton("Limpiar campos");

        formulario.add(new JLabel("Código:"));
        formulario.add(txtCodigo);
        formulario.add(new JLabel("Nombre de la materia:"));
        formulario.add(txtNombre);
        formulario.add(new JLabel("Créditos:"));
        formulario.add(txtCreditos);
        formulario.add(btnGuardar);
        formulario.add(btnLimpiarCampos);

        // --- Barra de filtro ---
        JPanel panelFiltro = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        panelFiltro.setBorder(BorderFactory.createTitledBorder("Buscar / Filtrar materia"));

        cmbCriterio = new JComboBox<>(new String[]{"Todos", "Código", "Materia", "Créditos"});
        txtBuscar = new JTextField(20);
        JButton btnLimpiarFiltro = new JButton("Quitar filtro");

        panelFiltro.add(new JLabel("Buscar por:"));
        panelFiltro.add(cmbCriterio);
        panelFiltro.add(txtBuscar);
        panelFiltro.add(btnLimpiarFiltro);

        // --- Tabla ---
        modeloTabla = new DefaultTableModel(new Object[]{"Código", "Materia", "Créditos"}, 0) {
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
        JButton btnEliminar = new JButton("Eliminar seleccionada");
        accionesIzquierda.add(btnEliminar);

        JPanel accionesDerecha = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        JButton btnVolver = new JButton("Volver al Menú");
        btnVolver.addActionListener(e -> ventana.mostrarVista(VentanaPrincipal.VISTA_MENU));
        accionesDerecha.add(btnVolver);

        pie.add(accionesIzquierda, BorderLayout.WEST);
        pie.add(accionesDerecha, BorderLayout.EAST);

        // --- Eventos ---
        btnGuardar.addActionListener(e -> {
            String codigo = txtCodigo.getText().trim();
            String nombre = txtNombre.getText().trim();
            String creditosTexto = txtCreditos.getText().trim();

            if (codigo.isEmpty() || nombre.isEmpty() || creditosTexto.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Completa Código, Materia y Créditos.", "Validación", JOptionPane.WARNING_MESSAGE);
                return;
            }

            int creditos;
            try {
                creditos = Integer.parseInt(creditosTexto);
                if (creditos <= 0) {
                    JOptionPane.showMessageDialog(this, "Los créditos deben ser un número mayor que 0.", "Validación", JOptionPane.WARNING_MESSAGE);
                    return;
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Ingresa un número válido para los créditos.", "Validación", JOptionPane.WARNING_MESSAGE);
                return;
            }

            modeloTabla.addRow(new Object[]{codigo, nombre, creditos});
            txtCodigo.setText("");
            txtNombre.setText("");
            txtCreditos.setText("");
            txtCodigo.requestFocus();
        });

        btnLimpiarCampos.addActionListener(e -> {
            txtCodigo.setText("");
            txtNombre.setText("");
            txtCreditos.setText("");
            txtCodigo.requestFocus();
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
            JOptionPane.showMessageDialog(this, "Selecciona una materia en la tabla para eliminar.", "Aviso", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int confirmacion = JOptionPane.showConfirmDialog(
                this,
                "¿Seguro que deseas eliminar la materia seleccionada?",
                "Confirmar eliminación",
                JOptionPane.YES_NO_OPTION
        );
        if (confirmacion == JOptionPane.YES_OPTION) {
            int filaModelo = tabla.convertRowIndexToModel(filaVista);
            modeloTabla.removeRow(filaModelo);
        }
    }
}