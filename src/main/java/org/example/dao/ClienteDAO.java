package org.example.dao;

import org.example.model.Cliente;
import java.util.List;

public interface ClienteDAO {

    List<Cliente> listar() throws PersistenciaException;

    Cliente buscarPorRut(String rut) throws PersistenciaException;

    void insertar(Cliente cliente) throws PersistenciaException;

    void actualizar(Cliente cliente) throws PersistenciaException;

    void eliminar(String rut) throws PersistenciaException;
}
