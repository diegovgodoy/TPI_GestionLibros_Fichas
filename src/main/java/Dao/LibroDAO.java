/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Dao;

import entities.Libro;
import Config.DatabaseConnection;
import entities.FichaBibliografica;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
/**
 *
 * @author Diego
 */
public class LibroDAO implements GenericDAO<Libro>{
      // --- SQL ---
    private final String INSERT = "INSERT INTO Libro (titulo, autor, editorial, anioEdicion) VALUES (?, ?, ?, ?)";
    
    private final String SELECT_BASE =
        "SELECT l.*, fb.id AS fb_id, fb.isbn, fb.clasificacionDewey, fb.estanteria, fb.idioma " +
        "FROM Libro l LEFT JOIN FichaBibliografica fb ON l.id = fb.libro_id ";

    private final String SELECT_BY_ID = SELECT_BASE + "WHERE l.id = ? AND l.eliminado = FALSE";
    private final String SELECT_ALL = SELECT_BASE + "WHERE l.eliminado = FALSE ORDER BY l.titulo";
    
    private final String UPDATE = "UPDATE Libro SET titulo=?, autor=?, editorial=?, anioEdicion=? " +
                                  "WHERE id=? AND eliminado = FALSE";

    private final String DELETE_LOGICO = "UPDATE Libro SET eliminado = TRUE WHERE id=?";
    

    // --- Mapeo del ResultSet a objeto Libro ---
    private Libro mapLibro(ResultSet rs) throws SQLException {
        Libro l = new Libro();
        l.setId(rs.getInt("id"));
        l.setEliminado(rs.getBoolean("eliminado"));
        l.setTitulo(rs.getString("titulo"));
        l.setAutor(rs.getString("autor"));
        l.setEditorial(rs.getString("editorial"));
        l.setAnioEdicion(rs.getInt("anioEdicion"));

        // Mapeo de FichaBibliografica si existe
        if (rs.getInt("fb_id") > 0) {
            FichaBibliografica fb = new FichaBibliografica();
            fb.setId(rs.getInt("fb_id"));
            fb.setIsbn(rs.getString("isbn"));
            fb.setClasificacionDewey(rs.getString("clasificacionDewey"));
            fb.setEstanteria(rs.getString("estanteria"));
            fb.setIdioma(rs.getString("idioma"));
            
            l.setFichaBibliografica(fb);
        }
        return l;
    }

    // --- Insert transaccional ---
    @Override
    public void insertTx(Libro entidad, Connection conn) throws Exception {
        try (PreparedStatement ps = conn.prepareStatement(INSERT, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, entidad.getTitulo());
            ps.setString(2, entidad.getAutor());
            ps.setString(3, entidad.getEditorial());
            ps.setObject(4, entidad.getAnioEdicion());

            if (ps.executeUpdate() > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        entidad.setId(rs.getInt(1));
                    }
                }
            } else {
                throw new SQLException("Error: no se insertó Libro.");
            }
        }
    }

    // --- CRUD genéricos usando conexión propia ---
    @Override
    public void insertar(Libro entidad) throws Exception {
        try (Connection conn = DatabaseConnection.getConnection()) {
            insertTx(entidad, conn);
        }
    }

    @Override
    public Libro getById(int id) throws Exception {
        try (Connection conn = DatabaseConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(SELECT_BY_ID)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapLibro(rs) : null;
            }
        }
    }

    @Override
    public List<Libro> getAll() throws Exception {
        List<Libro> libros = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(SELECT_ALL);
            ResultSet rs = ps.executeQuery()) {
            
            while (rs.next()) {
                libros.add(mapLibro(rs));
            }
        }
        return libros;
    }

    @Override
    public void actualizar(Libro entidad) throws Exception {
        try (Connection conn = DatabaseConnection.getConnection()) {
            actualizarTx(entidad, conn);
        }
    }

    public void actualizarTx(Libro entidad, Connection conn) throws Exception {
        try (PreparedStatement ps = conn.prepareStatement(UPDATE)) {
            ps.setString(1, entidad.getTitulo());
            ps.setString(2, entidad.getAutor());
            ps.setString(3, entidad.getEditorial());
            ps.setObject(4, entidad.getAnioEdicion());
            ps.setInt(5, entidad.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public void eliminar(int id) throws Exception {
        try (Connection conn = DatabaseConnection.getConnection()) {
            eliminarTx(id, conn);
        }
    }

    public void eliminarTx(int id, Connection conn) throws Exception {
        try (PreparedStatement ps = conn.prepareStatement(DELETE_LOGICO)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
    
    // 1. Agregar la consulta SQL (puede ir como constante en la clase)
private static final String SELECT_BY_AUTOR = 
        "SELECT * FROM libro WHERE autor = ? AND eliminado = false";

// 2. Método para buscar libro por autor
public Libro buscarPorAutor(String autor) throws Exception {
    try (Connection conn = DatabaseConnection.getConnection();
         PreparedStatement ps = conn.prepareStatement(SELECT_BY_AUTOR)) {
        
        ps.setString(1, autor);
        
        try (ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return mapLibro(rs); // Método que mapea el ResultSet a un objeto Libro
            }
        }
        return null; // No se encontró libro con ese autor

    } catch (SQLException e) {
        throw new Exception("Error al buscar Libro por autor: " + e.getMessage(), e);
    }
}
    
    
}

