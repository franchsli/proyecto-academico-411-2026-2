package com.uniajc.vistas;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

public class PanelMenu extends JPanel {

    public PanelMenu(VentanaPrincipal ventana) {
        setLayout(new BorderLayout(15, 15));
        setBorder(BorderFactory.createEmptyBorder(25, 40, 25, 40));

        JLabel titulo = new JLabel("SISTEMA DE GESTIÓN ACADÉMICA", SwingConstants.CENTER);
        titulo.setFont(new Font("SansSerif", Font.BOLD, 20));
        add(titulo, BorderLayout.NORTH);

        JPanel panelBotones = new JPanel(new GridLayout(6, 1, 10, 10));

        JButton btnEstudiantes = new JButton("1. Gestión de Estudiantes");
        JButton btnDocentes = new JButton("2. Gestión de Docentes");
        JButton btnMaterias = new JButton("3. Gestión de Materias");
        JButton btnGrupos = new JButton("4. Gestión de Grupos");
        JButton btnInscripciones = new JButton("5. Gestión de Inscripciones y Notas");
        JButton btnSalir = new JButton("6. Salir");

        btnEstudiantes.addActionListener(e -> ventana.mostrarVista(VentanaPrincipal.VISTA_ESTUDIANTE));
        btnDocentes.addActionListener(e -> ventana.mostrarVista("DOCENTE"));
        btnMaterias.addActionListener(e -> ventana.mostrarVista("MATERIA"));
        btnGrupos.addActionListener(e -> ventana.mostrarVista("GRUPO"));
        btnInscripciones.addActionListener(e -> ventana.mostrarVista("INSCRIPCION"));
        btnSalir.addActionListener(e -> System.exit(0));

        panelBotones.add(btnEstudiantes);
        panelBotones.add(btnDocentes);
        panelBotones.add(btnMaterias);
        panelBotones.add(btnGrupos);
        panelBotones.add(btnInscripciones);
        panelBotones.add(btnSalir);

        add(panelBotones, BorderLayout.CENTER);
    }
}