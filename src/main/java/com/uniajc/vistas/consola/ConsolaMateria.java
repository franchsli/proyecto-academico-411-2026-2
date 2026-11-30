package com.uniajc.vistas.consola;


import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class ConsolaMateria {

    private final Scanner scanner;
    private final List<String[]> registros = new ArrayList<>();

    public ConsolaMateria(Scanner scanner) {
        this.scanner = scanner;
    }

    public void mostrarMenu() {
        int opcion = -1;
        while (opcion != 0) {
            System.out.println("\n--- GESTIÓN DE MATERIAS (SCANNER) ---");
            System.out.println("1. Registrar materia");
            System.out.println("2. Listar todas");
            System.out.println("3. Buscar por Código, Materia o Créditos");
            System.out.println("4. Eliminar materia por Código");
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
        System.out.print("Código: ");
        String codigo = scanner.nextLine().trim();
        System.out.print("Nombre de la materia: ");
        String nombre = scanner.nextLine().trim();
        System.out.print("Créditos: ");
        int creditos = MenuConsola.leerEntero(scanner);

        if (codigo.isEmpty() || nombre.isEmpty() || creditos <= 0) {
            System.out.println("Completa todos los campos y asegúrate de que los créditos sean mayores a 0.");
            return;
        }

        registros.add(new String[]{codigo, nombre, String.valueOf(creditos)});
        System.out.println("Materia registrada con éxito.");
    }

    private void listar(List<String[]> lista) {
        if (lista.isEmpty()) {
            System.out.println("No hay materias registradas.");
            return;
        }
        System.out.println("\nCódigo\t\tMateria\t\t\tCréditos");
        System.out.println("--------------------------------------------------------");
        for (String[] fila : lista) {
            System.out.printf("%-15s %-23s %-10s%n", fila[0], fila[1], fila[2]);
        }
    }

    private void buscar() {
        System.out.print("Texto a buscar (código, materia o créditos): ");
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
        System.out.print("Ingresa el Código de la materia a eliminar: ");
        String codigoEliminar = scanner.nextLine().trim();

        boolean eliminado = registros.removeIf(fila -> fila[0].equalsIgnoreCase(codigoEliminar));
        if (eliminado) {
            System.out.println("Materia eliminada.");
        } else {
            System.out.println("No se encontró ninguna materia con ese código.");
        }
    }
}
