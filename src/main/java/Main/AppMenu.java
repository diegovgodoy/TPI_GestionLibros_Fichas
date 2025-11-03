/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Main;

import Service.FichaBibliograficaServiceImpl;
import Service.LibroServiceImpl;
import java.util.Scanner;

/**
 *
 * @author Diego
 */
public class AppMenu {
    private final Scanner scanner;
    private final MenuHandler menuHandler;
    private boolean running;

    public AppMenu() {
        this.scanner = new Scanner(System.in);
        
        // 2. Crear las instancias de AMBOS servicios
        LibroServiceImpl libroService = new LibroServiceImpl();
       FichaBibliograficaServiceImpl fichaBibliograficaService = new FichaBibliograficaServiceImpl();
        
        // 3. Inyectar TODAS las dependencias (3 argumentos) al MenuHandler
        this.menuHandler = new MenuHandler(scanner, libroService, fichaBibliograficaService);
        this.running = true;
    }

    /* * Nota: Si tienes una clase 'Main.java' separada que llama a 'AppMenu', 
     * puedes eliminar este método 'main' de 'AppMenu.java'. 
     * Si 'AppMenu' es tu clase de arranque, déjalo.
     */
    public static void main(String[] args) {
        AppMenu app = new AppMenu();
        app.run();
    }

    public void run() {
        while (running) {
            try {
                MenuDisplay.mostrarMenuPrincipal(); // Llama al display
                int opcion = Integer.parseInt(scanner.nextLine());
                processOption(opcion);
            } catch (NumberFormatException e) {
                System.out.println("Entrada inválida. Por favor, ingrese un número.");
            }
        }
        scanner.close();
    }

    /**
     * Procesa la opción del menú principal.
     * Adaptado al CRUD de Paciente (1:1).
     */
    private void processOption(int opcion) {
        switch (opcion) {
            case 1: menuHandler.crearLibro(); break;
            case 2: menuHandler.listarLibros(); break;
            case 3: menuHandler.actualizarLibro(); break;
            case 4: menuHandler.eliminarLibro(); break;
            case 5: menuHandler.buscarLibroPorAutor(); break;
            case 6: menuHandler.leerLibroPorId(); break;
            case 0:
                System.out.println("Saliendo...");
                running = false;
                break;
            default:
                System.out.println("Opción no válida.");
        }
    }
}
