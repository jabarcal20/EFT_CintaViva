package org.example.model;

public interface EntregableDigital {

    /** Calcula el peso aproximado del archivo o carpeta digital resultante en megabytes. */
    double calcularPesoEstimadoMB();

    /** Genera una etiqueta descriptiva para identificar el entregable al cliente. */
    String generarEtiquetaEntrega();
}
