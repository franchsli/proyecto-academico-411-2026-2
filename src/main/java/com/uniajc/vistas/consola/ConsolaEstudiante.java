package com.uniajc.vistas.consola;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class ConsolaEstudiante {

    private final Scanner scanner;
    private final List<String[]> registros = new ArrayList<>(); // Temporal hasta conectar DAO/Servicio

    public ConsolaEstudiante(Scanner scanner) {
        this.scanner = scanner;
    }

    public void mostrarMenu() {
        int opcion = -1;
        while (opcion != 0) {
            System.out.println("\n--- GESTIÓN DE ESTUDIANTES (SCANNER) ---");
            System.out.println("1. Registrar estudiante");
            System.out.println("2. Listar todos");
            System.out.println("3. Buscar por ID, Nombre o Grupo");
            System.out.println("4. Eliminar estudiante por ID");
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
        System.out.print("ID / Código: ");
        String id = scanner.nextLine().trim();
        System.out.print("Nombre: ");
        String nombre = scanner.nextLine().trim();
        System.out.print("Grupo: ");
        String grupo = scanner.nextLine().trim();

        if (id.isEmpty() || nombre.isEmpty() || grupo.isEmpty()) {
            System.out.println("Todos los campos son obligatorios.");
            return;
        }

        // Aquí luego llamarás a tu Servicio o EstudianteDAO
        registros.add(new String[]{id, nombre, grupo});
        System.out.println("Estudiante registrado con éxito.");
    }

    private void listar(List<String[]> lista) {
        if (lista.isEmpty()) {
            System.out.println("No hay estudiantes registrados.");
            return;
        }
        System.out.println("\nID\t\tNombre\t\t\tGrupo");
        System.out.println("--------------------------------------------------------");
        for (String[] fila : lista) {
            System.out.printf("%-15s %-23s %-10s%n", fila[0], fila[1], fila[2]);
        }
    }

    private void buscar() {
        System.out.print("Texto a buscar (ID, nombre o grupo): ");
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
        System.out.print("Ingresa el ID del estudiante a eliminar: ");
        String idEliminar = scanner.nextLine().trim();

        boolean eliminado = registros.removeIf(fila -> fila[0].equalsIgnoreCase(idEliminar));
        if (eliminado) {
            System.out.println("Estudiante eliminado.");
        } else {
            System.out.println("No se encontró ningún estudiante con ese ID.");
        }
    }
}