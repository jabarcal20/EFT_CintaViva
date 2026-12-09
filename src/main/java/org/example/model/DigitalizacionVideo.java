package org.example.model;

public class DigitalizacionVideo extends TrabajoDigitalizacion {
    public static final String TIPO = "DIGITALIZACION DE VIDEO";
    // Tipos de formato
    public static final String VHS = "VHS";
    public static final String MINIDV = "MINIDV";
    public static final String HI8 = "HI8";

    // Peso de archivo por minuto
    public static final double MB_POR_MINUTO = 25.0;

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
            throw new ValidacionException("formato","El formato debe ser VHS, MINIDV o HI8.");
        }
        this.formato = valor;
    }

    public int getDuracion() {
        return duracion;
    }

    public void setDuracion(int duracion) {
        if (duracion < DURACION_MINIMA || duracion > DURACION_MAXIMA) {
            throw new ValidacionException("duracion","La duracion de video deben ser entre " + DURACION_MINIMA + " y  "
                    + DURACION_MAXIMA + " minutos.");
        }
        this.duracion = duracion;
    }

    @Override
    public int calcularPrecio(){
        int precioFinal = getTarifaBase();
        if (getFormato().equals(VHS)) {
            precioFinal += (getDuracion()*150);
        }
        else if (getFormato().equals(MINIDV)) {
            precioFinal += (getDuracion()*200);
        }
        else if (getFormato().equals(HI8)) {
            precioFinal += (getDuracion()*250);
        }
        return precioFinal;
    }

    @Override
    public String getTipo(){return TIPO;}

    //Funciones de Entregable Digital
    @Override
    public double calcularPesoEstimadoMB() {
        return getDuracion() * MB_POR_MINUTO;
    }

    @Override
    public String generarEtiquetaEntrega() {
        return String.format(
                "%s | Cliente: %s (%s) | Peso est.: %.1f MB | Video %s (%d min) - %s",
                getCodigo(),
                getCliente().getNombre(),
                getCliente().getRut(),
                calcularPesoEstimadoMB(),
                getFormato(),
                getDuracion(),
                getDescripcion()
        );
    }
}
