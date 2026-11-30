package com.uniajc.vistas.consola;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class ConsolaGrupo {

    private final Scanner scanner;
    private final List<String[]> registros = new ArrayList<>();

    public ConsolaGrupo(Scanner scanner) {
        this.scanner = scanner;
    }

    public void mostrarMenu() {
        int opcion = -1;
        while (opcion != 0) {
            System.out.println("\n--- GESTIÓN DE GRUPOS (SCANNER) ---");
            System.out.println("1. Registrar grupo");
            System.out.println("2. Listar todos");
            System.out.println("3. Buscar grupo específico (Código, Materia o Docente)");
            System.out.println("4. Eliminar grupo");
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
        System.out.print("Código de grupo: ");
        String grupo = scanner.nextLine().trim();
        System.out.print("Materia: ");
        String materia = scanner.nextLine().trim();
        System.out.print("Docente: ");
        String docente = scanner.nextLine().trim();

        if (grupo.isEmpty() || materia.isEmpty() || docente.isEmpty()) {
            System.out.println("Todos los campos son obligatorios.");
            return;
        }

        registros.add(new String[]{grupo, materia, docente});
        System.out.println("Grupo registrado con éxito.");
    }

    private void listar(List<String[]> lista) {
        if (lista.isEmpty()) {
            System.out.println("No hay grupos registrados.");
            return;
        }
        System.out.println("\nGrupo\t\tMateria\t\t\tDocente");
        System.out.println("--------------------------------------------------------");
        for (String[] fila : lista) {
            System.out.printf("%-15s %-23s %-18s%n", fila[0], fila[1], fila[2]);
        }
    }

    private void buscar() {
        System.out.print("Ingresa el grupo o término a buscar: ");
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
        System.out.print("Ingresa el código del grupo a eliminar: ");
        String grupoEliminar = scanner.nextLine().trim();

        boolean eliminado = registros.removeIf(fila -> fila[0].equalsIgnoreCase(grupoEliminar));
        if (eliminado) {
            System.out.println("Grupo eliminado.");
        } else {
            System.out.println("No se encontró ningún grupo con ese código.");
        }
    }
}