package org.example.model;

public class Cliente {
    public static final int LARGO_MAXIMO_NOMBRE = 60;
    public static final int LARGO_MINIMO_NOMBRE = 3;
    public static final int LARGO_MAXIMO_CORREO = 80;
    public static final String FORMATO_RUT = "\\d{7,8}-[0-9kK]";
    public static final String FORMATO_CORREO = "^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$";
    private String rut;
    private String nombre;
    private String correo;

    public Cliente(String rut, String nombre, String correo) {
        setRut(rut);
        setNombre(nombre);
        setCorreo(correo);
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) {
        if (rut == null || !rut.trim().toUpperCase().matches(FORMATO_RUT)) {
            throw new ValidacionException("rut","El rut debe tener el formato 12345678-0.");
        }
        this.rut = rut.trim().toUpperCase();
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new ValidacionException("nombre", "El nombre del cliente es obligatorio.");
        }
        if (nombre.trim().length() > LARGO_MAXIMO_NOMBRE) {
            throw new ValidacionException("nombre",
                    "El nombre del cliente admite hasta " + LARGO_MAXIMO_NOMBRE + " caracteres.");
        }
        if (nombre.trim().length() < LARGO_MINIMO_NOMBRE) {
            throw new ValidacionException("nombre",
                    "El nombre del cliente admite como minimo " + LARGO_MINIMO_NOMBRE + " caracteres.");
        }
        this.nombre = nombre.trim();
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        if (correo == null || correo.isBlank()) {
            throw new ValidacionException("correo", "El correo del cliente es obligatorio.");
        }
        String correoNormalizado = correo.trim().toLowerCase();
        if (correoNormalizado.length() > LARGO_MAXIMO_CORREO) {
            throw new ValidacionException("correo",
                    "El correo admite hasta " + LARGO_MAXIMO_CORREO + " caracteres.");
        }
        if (!correoNormalizado.matches(FORMATO_CORREO)) {
            throw new ValidacionException("correo",
                    "El correo debe tener un formato válido (ej: nombre@dominio.cl).");
        }
        this.correo = correoNormalizado;
    }
}
