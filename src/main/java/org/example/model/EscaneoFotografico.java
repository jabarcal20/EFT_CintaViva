package org.example.model;

public class EscaneoFotografico extends TrabajoDigitalizacion {
    public static final String TIPO = "ESCANEO FOTOGRAFICO";

    // Tipos de formato
    public static final String PAPEL = "PAPEL";
    public static final String NEGATIVO = "NEGATIVO";
    public static final String DIAPOSITIVA = "DIAPOSITIVA";

    //CANTIDAD MINIMA Y MAXIMA DE FOTOS
    public static final int CANTIDAD_MINIMA = 1;
    public static final int CANTIDAD_MAXIMA = 200;

    //PESO DE CADA FOTO
    public static final double MB_POR_FOTO = 4.5;

    private String soporte;
    private int cantidadFotos;

    public EscaneoFotografico(String codigo, String descripcion, int tarifaBase, EstadoDigitalizacion estado, Cliente cliente,String soporte, int cantidadFotos) {
        super(codigo, descripcion, tarifaBase, estado, cliente);
        setSoporte(soporte);
        setCantidadFotos(cantidadFotos);
    }


    public String getSoporte() {
        return soporte;
    }

    public void setSoporte(String soporte) {
        String valor = (soporte == null) ? "" : soporte.trim().toUpperCase();
        if (!valor.equals(PAPEL) && !valor.equals(NEGATIVO) && !valor.equals(DIAPOSITIVA)) {
            throw new ValidacionException("soporte","El soporte debe ser PAPEL, NEGATIVO o DIAPOSITIVA.");
        }
        this.soporte = valor;
    }

    public int getCantidadFotos() {
        return cantidadFotos;
    }

    public void setCantidadFotos(int cantidadFotos) {
        if (cantidadFotos < CANTIDAD_MINIMA || cantidadFotos > CANTIDAD_MAXIMA) {
            throw new ValidacionException("cantidadFotos","La cantidad de fotos debe ser entre " + CANTIDAD_MINIMA + " y "
                    + CANTIDAD_MAXIMA + ".");
        }
        this.cantidadFotos = cantidadFotos;
    }

    @Override
    public int calcularPrecio(){
        int precioFinal = getTarifaBase();
        if (getSoporte().equals(PAPEL)) {
            precioFinal += (getCantidadFotos()*300);
        }
        else if (getSoporte().equals(NEGATIVO)) {
            precioFinal += (getCantidadFotos()*450);
        }
        else if (getSoporte().equals(DIAPOSITIVA)) {
            precioFinal += (getCantidadFotos()*500);
        }
        return precioFinal;
    }

    @Override
    public String getTipo(){return TIPO;}

    //Funciones EntregableDigital
    @Override
    public double calcularPesoEstimadoMB() {
        return getCantidadFotos() * MB_POR_FOTO;
    }

    @Override
    public String generarEtiquetaEntrega() {
        return String.format(
                "%s | Cliente: %s (%s) | Peso est.: %.1f MB | Escaneo %s (%d fotos) - %s",
                getCodigo(),
                getCliente().getNombre(),
                getCliente().getRut(),
                calcularPesoEstimadoMB(),
                getSoporte(),
                getCantidadFotos(),
                getDescripcion()
        );
    }
}
