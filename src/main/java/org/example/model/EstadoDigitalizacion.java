package org.example.model;

public enum EstadoDigitalizacion {
    RECIBIDO("Recibido"),
    DIGITALIZANDO("Digitalizando"),
    LISTO("Listo para entrega");

    private final String etiqueta;

    EstadoDigitalizacion(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    /** El estado con el que se registra todo trabajo de digitalizacion nuevo. */
    public static EstadoDigitalizacion inicial() {
        return values()[0];
    }

    /** Indica si existe un estado posterior a este. */
    public boolean tieneSiguiente() {
        return ordinal() < values().length - 1;
    }

    /**
     * Devuelve el estado que sigue en el orden definido.
     *
     * @throws ValidacionException si ya es el último estado
     */
    public EstadoDigitalizacion siguiente() {
        if (!tieneSiguiente()) {
            throw new ValidacionException("estado",
                    "El trabajo de digitalizacion ya está en el último estado (" + etiqueta + ").");
        }
        return values()[ordinal() + 1];
    }

    /** Busca un estado por su nombre en la base de datos (por ejemplo "DIGITALIZANDO"). */
    public static EstadoDigitalizacion desdeNombre(String nombre) {
        for (EstadoDigitalizacion estado : values()) {
            if (estado.name().equalsIgnoreCase(nombre)) {
                return estado;
            }
        }
        throw new ValidacionException("estado", "Estado desconocido: " + nombre);
    }

    @Override
    public String toString() {
        return etiqueta;
    }

}
