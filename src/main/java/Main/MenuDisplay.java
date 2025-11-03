/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Main;

/**
 *
 * @author Diego
 */
public class MenuDisplay {
    public static void mostrarMenuPrincipal() {
      System.out.println("\n========= TFI: LIBRO - FICHA BIBLIOGRAFICA (1:1) =========");
      System.out.println("1. Crear lIBRO y FICHA BIBLIOGRAFICA (Transaccional)");
      System.out.println("2. Listar LIBROS por ID");
      System.out.println("3. Actualizar LIBROS y/o FB");
      System.out.println("4. Eliminar LIBRO(Baja Lógica Transaccional)");
      System.out.println("5. Buscar LIBRO por autor (Consulta Relevante)");
      System.out.println("6. Buscar Libro por ID");
      System.out.println("0. Salir");
      System.out.print("Ingrese una opcion: ");
    }
}
