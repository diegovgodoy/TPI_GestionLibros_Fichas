/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Dao;
import Config.DatabaseConnection;
import entities.FichaBibliografica;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;
/**
 *
 * @author Diego
 */
public class FichaBibliograficaDAO implements GenericDAO<FichaBibliografica> {
    private final String INSERT = "INSERT INTO FichaBibliografica (isbn, clasificacionDewey, estanteria, idioma, libro_id) VALUES (?, ?, ?, ?, ?)";
    private final String UPDATE = "UPDATE FichaBibliografica SET isbn=?, clasificacionDewey=?, estanteria=?, idioma=? WHERE id=? AND eliminado = FALSE";
    private final String DELETE_LOGICO = "UPDATE FichaBibliografica SET eliminado = TRUE WHERE libro_id = ?";

    @Override
    public void insertTx(FichaBibliografica entidad, Connection conn) throws Exception {
        try (PreparedStatement ps = conn.prepareStatement(INSERT, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, entidad.getIsbn());
            ps.setString(2, entidad.getClasificacionDewey());
            ps.setString(3, entidad.getEstanteria());
            ps.setString(4, entidad.getIdioma());
            ps.setInt(5, entidad.getId()); // ID del Libro
            ps.executeUpdate();
        }
    }

    public void actualizarTx(FichaBibliografica entidad, Connection conn) throws Exception {
        try (PreparedStatement ps = conn.prepareStatement(UPDATE)) {
            ps.setString(1, entidad.getIsbn());
            ps.setString(2, entidad.getClasificacionDewey());
            ps.setString(3, entidad.getEstanteria());
            ps.setString(4, entidad.getIdioma());
            ps.setInt(5, entidad.getId());
            ps.executeUpdate();
        }
    }

    public void eliminarPorLibroIdTx(int libroId, Connection conn) throws Exception {
        try (PreparedStatement ps = conn.prepareStatement(DELETE_LOGICO)) {
            ps.setInt(1, libroId);
            ps.executeUpdate();
        }
    }

    // Métodos no usados directamente (por relación 1:1)
    @Override
    public FichaBibliografica getById(int id) throws Exception {
        throw new UnsupportedOperationException("Consultar Ficha desde LibroDAO.");
    }

    @Override
    public List<FichaBibliografica> getAll() throws Exception {
        throw new UnsupportedOperationException("Usar LibroDAO para listado.");
    }

    @Override public void insertar(FichaBibliografica entidad) throws Exception { /* igual que insertTx */ }
    @Override public void actualizar(FichaBibliografica entidad) throws Exception { /* igual que actualizarTx */ }
    @Override public void eliminar(int id) throws Exception { throw new UnsupportedOperationException("Usar eliminarPorLibroIdTx()."); }
}

