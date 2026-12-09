package org.example.model;

public abstract class TrabajoDigitalizacion {
    private final static String RECIBIDO = "Recibido";
    private final static String DIGITALIZANDO = "Digitalizando";
    private final static String LISTO = "Listo para entrega";
    private final static String FORMATO_CODIGO = "DIG-\\d{4}";
    private final static int PRECIO_MINIMO = 3000;
    private final static int PRECIO_MAXIMO = 50000;
    private final static int DESCRIPCION_MINIMO = 5;
    private final static int DESCRIPCION_MAXIMO = 120;


    private String codigo;
    private String descripcion;
    private int tarifaBase;
    private EstadoDigitalizacion estado;
    private Cliente cliente;

    public TrabajoDigitalizacion(String codigo, String descripcion, int tarifaBase, Cliente cliente) {
        this(codigo,descripcion,tarifaBase,EstadoDigitalizacion.inicial(),cliente);
    }


    public TrabajoDigitalizacion(String codigo, String descripcion, int tarifaBase, EstadoDigitalizacion estado, Cliente cliente) {
        setCodigo(codigo);
        setDescripcion(descripcion);
        setTarifaBase(tarifaBase);
        setEstado(estado);
        setCliente(cliente);
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        if (codigo == null || !codigo.trim().toUpperCase().matches(FORMATO_CODIGO)) {
            throw new IllegalArgumentException("El código debe tener el formato DIG-0000 (ej: DG-1234).");
        }
        this.codigo = codigo.trim().toUpperCase();
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        if (descripcion == null || descripcion.isBlank()) {
            throw new ValidacionException("descripcion", "La descripcion es obligatorio.");
        }
        if (descripcion.trim().length() > DESCRIPCION_MAXIMO) {
            throw new ValidacionException("descripcion",
                    "La descripcion admite hasta " + DESCRIPCION_MAXIMO + " caracteres.");
        }
        if (descripcion.trim().length() < DESCRIPCION_MINIMO) {
            throw new ValidacionException("descripcion",
                    "La descripcion admite minimo " + DESCRIPCION_MINIMO + " caracteres.");
        }

        this.descripcion = descripcion.trim();
    }

    public int getTarifaBase() {
        return tarifaBase;
    }

    public void setTarifaBase(int tarifaBase) {
        if (tarifaBase < PRECIO_MINIMO || tarifaBase > PRECIO_MAXIMO) {
            throw new ValidacionException("tarifaBase", "La tarifa base debe estar entre " + PRECIO_MINIMO + " y " + PRECIO_MAXIMO);
        }
        this.tarifaBase = tarifaBase;
    }

    public EstadoDigitalizacion getEstado() {
        return estado;
    }

    public void setEstado(EstadoDigitalizacion estado) {
        if (estado == null) {
            throw new ValidacionException("estado", "El estado es obligatorio");
        }
        this.estado = estado;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        if (cliente == null) {
            throw new ValidacionException("cliente", "El cliente es obligatorio");
        }
        this.cliente = cliente;
    }

    public abstract String getTipo();
}
