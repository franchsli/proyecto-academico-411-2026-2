package com.uniajc.vistas;

import java.awt.CardLayout;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;

public class VentanaPrincipal extends JFrame {

    public static final String VISTA_MENU = "MENU";
    public static final String VISTA_ESTUDIANTE = "ESTUDIANTE";
    public static final String VISTA_DOCENTE = "DOCENTE";
    public static final String VISTA_MATERIA = "MATERIA";
    public static final String VISTA_GRUPO = "GRUPO";
    public static final String VISTA_INSCRIPCION = "INSCRIPCION";

    private final CardLayout cardLayout;
    private final JPanel contenedorVistas;

    public VentanaPrincipal() {
        setTitle("Sistema de Gestión Académica - UNIAJC");
        setSize(700, 460);
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        cardLayout = new CardLayout();
        contenedorVistas = new JPanel(cardLayout);

        PanelMenu panelMenu = new PanelMenu(this);
        PanelEstudiante panelEstudiante = new PanelEstudiante(this);
        PanelDocente panelDocente = new PanelDocente(this);
        PanelMateria panelMateria = new PanelMateria(this);
        PanelGrupo panelGrupo = new PanelGrupo(this);
        PanelInscripcion panelInscripcion = new PanelInscripcion(this);

        contenedorVistas.add(panelMenu, VISTA_MENU);
        contenedorVistas.add(panelEstudiante, VISTA_ESTUDIANTE);
        contenedorVistas.add(panelDocente, VISTA_DOCENTE);
        contenedorVistas.add(panelMateria, VISTA_MATERIA);
        contenedorVistas.add(panelGrupo, VISTA_GRUPO);
        contenedorVistas.add(panelInscripcion, VISTA_INSCRIPCION);

        add(contenedorVistas);
        mostrarVista(VISTA_MENU);
    }

    public void mostrarVista(String nombreVista) {
        cardLayout.show(contenedorVistas, nombreVista);
        contenedorVistas.revalidate();
        contenedorVistas.repaint();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new VentanaPrincipal().setVisible(true));
    }
}