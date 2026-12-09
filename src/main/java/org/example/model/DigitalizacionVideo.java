package org.example.model;

public class DigitalizacionVideo extends TrabajoDigitalizacion {
    public static final String TIPO = "DIGITALIZACION DE VIDEO";
    // Tipos de formato
    public static final String VHS = "VHS";
    public static final String MINIDV = "MINIDV";
    public static final String HI8 = "HI8";

    //DURACION MINIMA Y MAXIMA EN MINUTOS
    public static final int DURACION_MINIMA = 5;
    public static final int DURACION_MAXIMA = 240;

    private String formato;
    private int duracion;

    public DigitalizacionVideo(String codigo, String descripcion, int tarifaBase, EstadoDigitalizacion estado, Cliente cliente,String formato, int duracion) {
        super(codigo, descripcion, tarifaBase, estado, cliente);
        setFormato(formato);
        setDuracion(duracion);
    }


    public String getFormato() {
        return formato;
    }

    public void setFormato(String formato) {
        String valor = (formato == null) ? "" : formato.trim().toUpperCase();
        if (!valor.equals(VHS) && !valor.equals(MINIDV) && !valor.equals(HI8)) {
            throw new IllegalArgumentException("El formato debe ser VHS, MINIDV o HI8.");
        }
        this.formato = formato;
    }

    public int getDuracion() {
        return duracion;
    }

    public void setDuracion(int duracion) {
        if (duracion < DURACION_MINIMA || duracion > DURACION_MAXIMA) {
            throw new IllegalArgumentException("La duracion de video deben ser mayores que " + DURACION_MINIMA + " y como máximo "
                    + DURACION_MAXIMA + " minutos.");
        }
        this.duracion = duracion;
    }

    @Override
    public String getTipo(){return TIPO;}
}
