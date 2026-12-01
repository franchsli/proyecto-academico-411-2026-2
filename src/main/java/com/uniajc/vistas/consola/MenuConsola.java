package com.uniajc.vistas.consola;

import java.util.Scanner;

public class  MenuConsola {

    private final Scanner scanner;

    public MenuConsola() {
        this.scanner = new Scanner(System.in);
    }

    public void iniciar() {
        ConsolaEstudiante consolaEstudiante = new ConsolaEstudiante(scanner);
        ConsolaDocente consolaDocente = new ConsolaDocente(scanner);
        ConsolaMateria consolaMateria = new ConsolaMateria(scanner);
        ConsolaGrupo consolaGrupo = new ConsolaGrupo(scanner);
        ConsolaInscripcion consolaInscripcion = new ConsolaInscripcion(scanner);

        int opcion = -1;
        while (opcion != 0) {
            System.out.println("\n==========================================");
            System.out.println("       SISTEMA ACADÉMICO - MODO CONSOLA");
            System.out.println("==========================================");
            System.out.println("1. Gestión de Estudiantes");
            System.out.println("2. Gestión de Docentes");
            System.out.println("3. Gestión de Materias");
            System.out.println("4. Gestión de Grupos");
            System.out.println("5. Gestión de Inscripciones y Notas");
            System.out.println("0. Salir");
            System.out.print("Elige una opción: ");

            opcion = leerEntero(scanner);

            switch (opcion) {
                case 1 -> consolaEstudiante.mostrarMenu();
                case 2 -> consolaDocente.mostrarMenu();
                case 3 -> consolaMateria.mostrarMenu();
                case 4 -> consolaGrupo.mostrarMenu();
                case 5 -> consolaInscripcion.mostrarMenu();
                case 0 -> System.out.println("Cerrando consola...");
                default -> System.out.println("Opción no válida. Intenta de nuevo.");
            }
        }
    }

    public static int leerEntero(Scanner scanner) {
        try {
            return Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    public static double leerDouble(Scanner scanner) {
        try {
            return Double.parseDouble(scanner.nextLine().trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            return -1.0;
        }
    }
}
