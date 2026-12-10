package org.example.model;

public interface EntregableDigital {

    // calcula peso estimado en MB
    double calcularPesoEstimadoMB();

    // genera una etiqueta con todos los detalles para mostrar al cliente
    String generarEtiquetaEntrega();
}
