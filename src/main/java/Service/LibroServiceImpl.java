/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Service;

import entities.Libro;

import java.util.List;
import Config.DatabaseConnection;
import Config.TransactionManager;
import Dao.FichaBibliograficaDAO;

import Dao.LibroDAO;
import entities.FichaBibliografica;

import exceptions.ServiceException;
import java.sql.SQLException;
import java.util.List;
/**
 *
 * @author Diego
 */
public class LibroServiceImpl   implements GenericService<Libro>{

    private final LibroDAO libroDao = new LibroDAO();
    private final FichaBibliograficaDAO fichaDao = new FichaBibliograficaDAO();

    // --- Validaciones de negocio ---
    private void validarLibro(Libro l) throws ServiceException {
        if (l.getTitulo() == null || l.getTitulo().trim().isEmpty()) {
            throw new ServiceException("El título del libro es obligatorio.");
        }
        if (l.getAutor() == null || l.getAutor().trim().isEmpty()) {
            throw new ServiceException("El autor del libro es obligatorio.");
        }
        if (l.getFichaBibliografica() == null ||
            l.getFichaBibliografica().getIsbn() == null ||
            l.getFichaBibliografica().getIsbn().trim().isEmpty()) {
            throw new ServiceException("Debe asociarse una ficha bibliográfica válida con ISBN.");
        }
    }

    // --- Crear Libro + FichaBibliografica (Transacción A + B) ---
    @Override
    public void insertar(Libro l) throws Exception {
        validarLibro(l);

        try (TransactionManager tx = new TransactionManager(DatabaseConnection.getConnection())) {
            tx.startTransaction();

            libroDao.insertTx(l, tx.getConnection());

            FichaBibliografica fb = l.getFichaBibliografica();
            
          //  fb.setLibroId(l.getId());

            fichaDao.insertTx(fb, tx.getConnection());

            tx.commit();
        } catch (Exception e) {
            throw new ServiceException("Error al insertar Libro y Ficha: " + e.getMessage(), e);
        }
    }

    // --- Actualizar Libro + (si existe) FichaBibliografica ---
    @Override
    public void actualizar(Libro l) throws Exception {
        if (l.getTitulo() == null || l.getTitulo().trim().isEmpty()) {
            throw new ServiceException("El título del libro no puede estar vacío.");
        }

        try (TransactionManager tx = new TransactionManager(DatabaseConnection.getConnection())) {
            tx.startTransaction();

            libroDao.actualizarTx(l, tx.getConnection());

            if (l.getFichaBibliografica() != null && l.getFichaBibliografica().getId() > 0) {
                fichaDao.actualizarTx(l.getFichaBibliografica(), tx.getConnection());
            }

            tx.commit();
        } catch (Exception e) {
            throw new ServiceException("Error al actualizar Libro/Ficha: " + e.getMessage(), e);
        }
    }

    // --- Eliminación lógica (Libro + FichaBibliografica) ---
    @Override
    public void eliminar(int id) throws Exception {
        try (TransactionManager tx = new TransactionManager(DatabaseConnection.getConnection())) {
            tx.startTransaction();

            fichaDao.eliminarPorLibroIdTx(id, tx.getConnection());
            libroDao.eliminarTx(id, tx.getConnection());

            tx.commit();
        } catch (Exception e) {
            throw new ServiceException("Fallo al eliminar el libro ID " + id, e);
        }
    }

    // --- Lecturas (DAO directo) ---
    @Override
    public Libro getById(int id) throws Exception {
        return libroDao.getById(id);
    }

    @Override
    public List<Libro> getAll() throws Exception {
        return libroDao.getAll();
    }
    
    
     public Libro buscarPorAutor(String autor) throws Exception {
        // Cumple el requisito de búsqueda por campo relevante
        // (CORREGIDO: Ahora 'buscarPorDni' existe en PacienteDao)
        return libroDao.buscarPorAutor(autor);
    }
}

    

