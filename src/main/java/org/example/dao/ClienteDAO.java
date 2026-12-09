package org.example.dao;

import org.example.model.Cliente;
import java.util.List;

public interface ClienteDAO {

    void insertar(Cliente cliente);

    Cliente buscarPorRut(String rut);

    List<Cliente> listarTodos();

    void actualizar(Cliente cliente);

    void eliminar(String rut);
}
