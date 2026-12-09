package org.example.dao;

import org.example.model.EstadoDigitalizacion;
import org.example.model.TrabajoDigitalizacion;
import java.util.List;

public interface TrabajoDigitalizacionDAO {

    void insertar(TrabajoDigitalizacion trabajo);

    List<TrabajoDigitalizacion> listarTodos();

    TrabajoDigitalizacion buscarPorCodigo(String codigo);

    void actualizarEstado(String codigo, EstadoDigitalizacion nuevoEstado);

    void eliminar(String codigo);

    int contarPorCliente(String rutCliente);

    int contarActivosPorTipo(String tipo);

    String obtenerUltimoCodigo();
}
