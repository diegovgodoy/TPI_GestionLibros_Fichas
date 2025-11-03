/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package entities;

/**
 *
 * @author Diego
 */
public class Libro extends Base{
     private String titulo;
    private String autor;
    private String editorial;
    private Integer anioEdicion;

    // Relación 1 : 1 unidireccional con FichaBibliografica
    private FichaBibliografica fichaBibliografica;

    // Constructor completo
    public Libro(int id, boolean eliminado, String titulo, String autor, String editorial,
                 Integer anioEdicion, FichaBibliografica fichaBibliografica) {
        super(id, eliminado);
        this.titulo = titulo;
        this.autor = autor;
        this.editorial = editorial;
        this.anioEdicion = anioEdicion;
        this.fichaBibliografica = fichaBibliografica;
    }

    // Constructor por defecto
    public Libro() {
        super();
    }

    // Getters y Setters
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public String getAutor() { return autor; }
    public void setAutor(String autor) { this.autor = autor; }

    public String getEditorial() { return editorial; }
    public void setEditorial(String editorial) { this.editorial = editorial; }

    public Integer getAnioEdicion() { return anioEdicion; }
    public void setAnioEdicion(Integer anioEdicion) { this.anioEdicion = anioEdicion; }

    public FichaBibliografica getFichaBibliografica() { return fichaBibliografica; }
    public void setFichaBibliografica(FichaBibliografica fichaBibliografica) { this.fichaBibliografica = fichaBibliografica; }

    @Override
    public String toString() {
        return "Libro [ID=" + getId() + ", Titulo=" + titulo + ", Autor=" + autor +
               ", Año=" + anioEdicion + ", Eliminado=" + isEliminado() + "]";
    }
}
