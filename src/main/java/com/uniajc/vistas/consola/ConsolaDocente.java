package com.uniajc.vistas.consola;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class ConsolaDocente {

    private final Scanner scanner;
    private final List<String[]> registros = new ArrayList<>();

    public ConsolaDocente(Scanner scanner) {
        this.scanner = scanner;
    }

    public void mostrarMenu() {
        int opcion = -1;
        while (opcion != 0) {
            System.out.println("\n--- GESTIÓN DE DOCENTES (SCANNER) ---");
            System.out.println("1. Registrar docente");
            System.out.println("2. Listar todos");
            System.out.println("3. Buscar por ID, Nombre o Especialidad");
            System.out.println("4. Eliminar docente por ID");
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
        System.out.print("ID / Documento: ");
        String id = scanner.nextLine().trim();
        System.out.print("Nombre: ");
        String nombre = scanner.nextLine().trim();
        System.out.print("Especialidad: ");
        String especialidad = scanner.nextLine().trim();

        if (id.isEmpty() || nombre.isEmpty() || especialidad.isEmpty()) {
            System.out.println("Todos los campos son obligatorios.");
            return;
        }

        registros.add(new String[]{id, nombre, especialidad});
        System.out.println("Docente registrado con éxito.");
    }

    private void listar(List<String[]> lista) {
        if (lista.isEmpty()) {
            System.out.println("No hay docentes registrados.");
            return;
        }
        System.out.println("\nID\t\tNombre\t\t\tEspecialidad");
        System.out.println("------------------------------------------------------------");
        for (String[] fila : lista) {
            System.out.printf("%-15s %-23s %-18s%n", fila[0], fila[1], fila[2]);
        }
    }

    private void buscar() {
        System.out.print("Texto a buscar (ID, nombre o especialidad): ");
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
        System.out.print("Ingresa el ID del docente a eliminar: ");
        String idEliminar = scanner.nextLine().trim();

        boolean eliminado = registros.removeIf(fila -> fila[0].equalsIgnoreCase(idEliminar));
        if (eliminado) {
            System.out.println("Docente eliminado.");
        } else {
            System.out.println("No se encontró ningún docente con ese ID.");
        }
    }
}