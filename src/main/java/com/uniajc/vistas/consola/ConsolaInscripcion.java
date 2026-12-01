package com.uniajc.vistas.consola;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class ConsolaInscripcion {

    private final Scanner scanner;
    private final List<String[]> registros = new ArrayList<>();

    public ConsolaInscripcion(Scanner scanner) {
        this.scanner = scanner;
    }

    public void mostrarMenu() {
        int opcion = -1;
        while (opcion != 0) {
            System.out.println("\n--- GESTIÓN DE INSCRIPCIONES Y NOTAS (SCANNER) ---");
            System.out.println("1. Registrar inscripción / nota");
            System.out.println("2. Listar todas");
            System.out.println("3. Buscar por Estudiante, Grupo o Nota");
            System.out.println("4. Eliminar inscripción");
            System.out.println("0. Volver al menú principal");
            System.out.print("Opción: ");

            opcion = MenuConsola.leerEntero(scanner);

            switch (opcion) {
                case 1 -> registrar();
                case 2 -> listar(registros);
                case 3 -> buscar();
                case 4 -> eliminar();
                case 0 -> System.out.println("Volviendo al menú principal...");
                default -> System.out.println("Opción no válida.");
            }
        }
    }

    private void registrar() {
        System.out.print("ID / Cód. Estudiante: ");
        String estudiante = scanner.nextLine().trim();
        System.out.print("Código de grupo: ");
        String grupo = scanner.nextLine().trim();
        System.out.print("Nota (0.0 - 5.0): ");
        double nota = MenuConsola.leerDouble(scanner);

        if (estudiante.isEmpty() || grupo.isEmpty() || nota < 0.0 || nota > 5.0) {
            System.out.println("Verifica los datos: campos obligatorios y nota entre 0.0 y 5.0.");
            return;
        }

        registros.add(new String[]{estudiante, grupo, String.format("%.1f", nota)});
        System.out.println("Inscripción registrada con éxito.");
    }

    private void listar(List<String[]> lista) {
        if (lista.isEmpty()) {
            System.out.println("No hay inscripciones registradas.");
            return;
        }
        System.out.println("\nEstudiante\tGrupo\t\t\tNota");
        System.out.println("--------------------------------------------------------");
        for (String[] fila : lista) {
            System.out.printf("%-15s %-23s %-10s%n", fila[0], fila[1], fila[2]);
        }
    }

    private void buscar() {
        System.out.print("Texto a buscar (estudiante, grupo o nota): ");
        String termino = scanner.nextLine().trim().toLowerCase();

        List<String[]> coincidencias = new ArrayList<>();
        for (String[] fila : registros) {
            if (fila[0].toLowerCase().contains(termino)
                    || fila[1].toLowerCase().contains(termino)
                    || fila[2].toLowerCase().contains(termino)) {
                coincidencias.add(fila);
            }
        }
        listar(coincidencias);
    }

    private void eliminar() {
        System.out.print("Ingresa el ID / código del estudiante de la inscripción a eliminar: ");
        String estudianteEliminar = scanner.nextLine().trim();

        boolean eliminado = registros.removeIf(fila -> fila[0].equalsIgnoreCase(estudianteEliminar));
        if (eliminado) {
            System.out.println("Inscripción eliminada.");
        } else {
            System.out.println("No se encontró ninguna inscripción para ese estudiante.");
        }
    }
}