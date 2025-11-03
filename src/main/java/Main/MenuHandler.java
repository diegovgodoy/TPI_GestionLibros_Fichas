/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Main;

import entities.FichaBibliografica;
import Service.FichaBibliograficaServiceImpl;
import Service.LibroServiceImpl;
import entities.FichaBibliografica;
import entities.Libro;
import exceptions.ServiceException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;
/**
 *
 * @author Diego
 */
public class MenuHandler {
    private final Scanner scanner;
    private final LibroServiceImpl libroService;
    private final FichaBibliograficaServiceImpl fichaService;

    public MenuHandler(Scanner scanner, LibroServiceImpl libroService, FichaBibliograficaServiceImpl fichaService) {
        if (scanner == null || libroService == null || fichaService == null) {
            throw new IllegalArgumentException("Scanner y Services no pueden ser null");
        }
        this.scanner = scanner;
        this.libroService = libroService;
        this.fichaService = fichaService;
    }

    // ✅ 1. Crear Libro + FichaBibliografica (Relación 1:1)
    public void crearLibro() {
        System.out.println("\n--- 📚 Creación de Libro y Ficha Bibliográfica ---");
        try {
            Libro libro = new Libro();

            System.out.print("Título: ");
            libro.setTitulo(scanner.nextLine());
            
            System.out.print("Autor: ");
            libro.setAutor(scanner.nextLine());
            
           /* System.out.print("ISBN: ");
            libro.setIsbn(scanner.nextLine());*/

            System.out.print("Fecha de publicación (AAAA-MM-DD): ");
            String fechaStr = scanner.nextLine();
           /*
            if (!fechaStr.trim().isEmpty()) {
                libro.setFechaPublicacion(LocalDate.parse(fechaStr));
            }
            */
            // ✅ Crear y asociar FichaBibliografica
            FichaBibliografica ficha = crearFichaBibliografica();
            libro.setFichaBibliografica(ficha);

            libroService.insertar(libro);

            System.out.println("✅ Libro ID " + libro.getId() + 
                               " y Ficha ID " + libro.getFichaBibliografica().getId() + " creados.");

        } catch (ServiceException e) {
            System.err.println("❌ ERROR DE NEGOCIO: " + e.getMessage());
        } catch (DateTimeParseException e) {
            System.err.println("❌ ERROR: Formato de fecha inválido.");
        } catch (Exception e) {
            System.err.println("❌ ERROR CRÍTICO (rollback): " + e.getMessage());
        }
    }

    // ✅ Método auxiliar → crear ficha
    private FichaBibliografica crearFichaBibliografica() {
        FichaBibliografica ficha = new FichaBibliografica();
          
        System.out.print("Número de Ficha: ");
        ficha.setIsbn(scanner.nextLine());

        System.out.print("Clasificacion: ");
        ficha.setClasificacionDewey(scanner.nextLine());

        System.out.print("Editorial: ");
        ficha.setEstanteria(scanner.nextLine());

        System.out.print("Idioma): ");
        ficha.setIdioma(scanner.nextLine());

        return ficha;
    }

    // ✅ 2. Listar Libros
    public void listarLibros() {
        System.out.println("\n--- 📄 Listado de Libros Activos ---");
        try {
            List<Libro> lista = libroService.getAll();
            if (lista.isEmpty()) {
                System.out.println("No hay libros registrados.");
            } else {
                lista.forEach(System.out::println);
            }
        } catch (Exception e) {
            System.err.println("❌ Error al listar libros: " + e.getMessage());
        }
    }

    // ✅ 3. Leer Libro por ID
    public void leerLibroPorId() {
        System.out.print("Ingrese ID del libro: ");
        try {
            int id = Integer.parseInt(scanner.nextLine());
            Libro libro = libroService.getById(id);

            if (libro == null) {
                System.out.println("⚠️ Libro no encontrado o eliminado.");
                return;
            }
            System.out.println(libro);

            if (libro.getFichaBibliografica() != null) {
                FichaBibliografica ficha = libro.getFichaBibliografica();
                System.out.println(" → Ficha: " + ficha.getId() + 
                                   ", Editorial: " + ficha.getEstanteria());
            }

        } catch (NumberFormatException e) {
            System.err.println("❌ Ingrese un número válido.");
        } catch (Exception e) {
            System.err.println("❌ Error: " + e.getMessage());
        }
    }

    // ✅ 4. Actualizar Libro
    public void actualizarLibro() {
        System.out.print("ID del Libro a actualizar: ");
        try {
            int id = Integer.parseInt(scanner.nextLine());
            Libro libro = libroService.getById(id);
            if (libro == null) {
                System.out.println("⚠️ No existe Libro con ID " + id);
                return;
            }

            System.out.print("Nuevo Título (" + libro.getTitulo() + "): ");
            String nuevoTitulo = scanner.nextLine();
            if (!nuevoTitulo.trim().isEmpty()) libro.setTitulo(nuevoTitulo);

            // Actualizar ficha
            if (libro.getFichaBibliografica() != null) {
                FichaBibliografica ficha = libro.getFichaBibliografica();
                System.out.print("Nuevo Resumen (" + ficha.getId() + "): ");
               /* String nuevoResumen = scanner.nextLine();
                if (!nuevoResumen.trim().isEmpty()) ficha.getIsbn(nuevoResumen);*/
            }

            libroService.actualizar(libro);
            System.out.println("✅ Libro actualizado.");

        } catch (Exception e) {
            System.err.println("❌ Error: " + e.getMessage());
        }
    }

    // ✅ 5. Eliminar lógico
    public void eliminarLibro() {
        System.out.print("ID del Libro a eliminar lógicamente: ");
        try {
            int id = Integer.parseInt(scanner.nextLine());
            System.out.print("¿Confirmar eliminación lógica? (S/N): ");
            if (scanner.nextLine().equalsIgnoreCase("S")) {
                libroService.eliminar(id);
                System.out.println("✅ Libro y su Ficha marcados como eliminados.");
            } else {
                System.out.println("Operación cancelada.");
            }
        } catch (Exception e) {
            System.err.println("❌ Error eliminando libro: " + e.getMessage());
        }
    }
    public void buscarLibroPorAutor() {
        System.out.print("Ingrese Autor del libro a buscar: ");
        try {
            String dni = scanner.nextLine();
            Libro p = libroService.buscarPorAutor(dni);
            
            if (p != null) {
                System.out.println("\n--- Resultado de Búsqueda por DNI ---");
                System.out.println(p);
            } else {
                System.out.println("⚠️ No se encontró un Paciente activo con DNI: " + dni);
            }
        } catch (Exception e) {
            System.err.println("❌ ERROR AL BUSCAR POR DNI: " + e.getMessage());
        }
    }
}
