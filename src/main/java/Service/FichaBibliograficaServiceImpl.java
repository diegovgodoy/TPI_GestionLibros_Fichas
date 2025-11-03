/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Service;

import Dao.FichaBibliograficaDAO;
import entities.FichaBibliografica;
import exceptions.ServiceException;
import java.util.List;

/**
 *
 * @author Diego
 */
public class FichaBibliograficaServiceImpl implements GenericService<FichaBibliografica>{
    private final FichaBibliograficaDAO fichaDao = new FichaBibliograficaDAO();

    @Override
    public void insertar(FichaBibliografica entidad) throws Exception {
          /*
        
        if (entidad.getLibroId() == null || entidad.getLibroId() <= 0) {
            throw new ServiceException("No se puede insertar la ficha sin un libro asociado.");
        }
         */
        fichaDao.insertar(entidad);
    }

    @Override
    public void actualizar(FichaBibliografica entidad) throws Exception {
        fichaDao.actualizar(entidad);
    }

    @Override
    public void eliminar(int id) throws Exception {
        throw new UnsupportedOperationException("La Ficha solo se elimina desde LibroService (baja lógica conjunta).");
    }

    @Override
    public FichaBibliografica getById(int id) throws Exception {
        return fichaDao.getById(id);
    }

    @Override
    public List<FichaBibliografica> getAll() throws Exception {
        return fichaDao.getAll();
    }
}
