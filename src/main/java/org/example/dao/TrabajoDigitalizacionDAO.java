package org.example.dao;

import org.example.model.TrabajoDigitalizacion;
import java.util.List;

public interface TrabajoDigitalizacionDAO {
    List<TrabajoDigitalizacion> listar() throws PersistenciaException;

    void insertar(TrabajoDigitalizacion trabajo) throws PersistenciaException;

    void actualizar(TrabajoDigitalizacion trabajo) throws PersistenciaException;

    void eliminar(String codigo) throws PersistenciaException;
}
