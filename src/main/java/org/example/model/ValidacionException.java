package org.example.model;

public class ValidacionException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    private final String campo;

    public ValidacionException(String campo, String mensaje) {
        super(mensaje);
        this.campo = campo;
    }

    /** Nombre del dato que falló (por ejemplo "nombre" o "rut"). */
    public String getCampo() {
        return campo;
    }
}
