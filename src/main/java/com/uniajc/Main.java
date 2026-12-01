package com.uniajc;

import com.uniajc.vistas.VentanaPrincipal;
import com.uniajc.vistas.consola.MenuConsola;
import java.util.Scanner;
import javax.swing.SwingUtilities;

public class Main {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("=== SISTEMA ACADÉMICO ===");
        System.out.println("1. Consola (Scanner)");
        System.out.println("2. Interfaz Gráfica (Swing)");
        System.out.print("Selecciona una opción: ");

        String opcion = scanner.nextLine().trim();
        scanner.close();

        if ("1".equals(opcion)) {
            new MenuConsola().iniciar();
        } else {
            SwingUtilities.invokeLater(() -> {
                VentanaPrincipal ventana = new VentanaPrincipal();
                ventana.setVisible(true);
            });
        }
    }
}