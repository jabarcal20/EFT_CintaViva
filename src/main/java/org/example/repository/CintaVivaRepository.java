package org.example.repository;

import org.example.dao.ClienteDAO;
import org.example.dao.PersistenciaException;
import org.example.dao.TrabajoDigitalizacionDAO;
import org.example.model.Cliente;
import org.example.model.DigitalizacionVideo;
import org.example.model.EscaneoFotografico;
import org.example.model.EstadoDigitalizacion;
import org.example.model.TrabajoDigitalizacion;
import org.example.model.ValidacionException;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CintaVivaRepository {

    public static final int MAX_TRABAJOS_POR_CLIENTE = 5;
    public static final int MAX_VIDEOS_ACTIVOS = 10;
    public static final int MAX_ESCANEOS_ACTIVOS = 15;
    public static final int MIN_TRABAJOS_DESCUENTO = 3;
    public static final double FACTOR_DESCUENTO = 0.90; // 10% de descuento
    private static final int MAX_CORRELATIVO = 9999;

    private final ClienteDAO clienteDao;
    private final TrabajoDigitalizacionDAO trabajoDao;

    public CintaVivaRepository(ClienteDAO clienteDao, TrabajoDigitalizacionDAO trabajoDao) {
        if (clienteDao == null || trabajoDao == null) {
            throw new IllegalArgumentException("Los DAO no pueden ser nulos.");
        }
        this.clienteDao = clienteDao;
        this.trabajoDao = trabajoDao;
    }

    // CLIENTES

    public List<Cliente> listarClientes() throws PersistenciaException {
        return clienteDao.listar();
    }

    public Cliente buscarClientePorRut(String rut) throws PersistenciaException {
        if (rut == null || rut.isBlank()) {
            return null;
        }
        return clienteDao.buscarPorRut(rut.trim().toUpperCase());
    }

    public void registrarCliente(Cliente cliente) throws PersistenciaException {
        if (cliente == null) {
            throw new ValidacionException("cliente", "Debe ingresar los datos del cliente.");
        }
        if (clienteDao.buscarPorRut(cliente.getRut()) != null) {
            throw new ValidacionException("rut",
                    "Ya existe un cliente registrado con el RUT " + cliente.getRut() + ".");
        }
        clienteDao.insertar(cliente);
    }

    public void eliminarCliente(String rut) throws PersistenciaException {
        if (rut == null || rut.isBlank()) {
            throw new ValidacionException("rut", "Debe indicar el RUT del cliente a eliminar.");
        }
        String rutNormalizado = rut.trim().toUpperCase();
        if (contarTrabajosPorCliente(rutNormalizado, trabajoDao.listar()) > 0) {
            throw new ValidacionException("rut",
                    "No se puede eliminar el cliente porque tiene trabajos registrados.");
        }
        clienteDao.eliminar(rutNormalizado);
    }

    // TRABAJOS

    public List<TrabajoDigitalizacion> listarTrabajos() throws PersistenciaException {
        return trabajoDao.listar();
    }

    public TrabajoDigitalizacion buscarTrabajoPorCodigo(String codigo) throws PersistenciaException {
        if (codigo == null || codigo.isBlank()) {
            return null;
        }
        String buscado = codigo.trim().toUpperCase();
        for (TrabajoDigitalizacion t : trabajoDao.listar()) {
            if (t.getCodigo().equalsIgnoreCase(buscado)) {
                return t;
            }
        }
        return null;
    }

    // Genera el codigo siguiente
    public String generarSiguienteCodigo() throws PersistenciaException {
        int mayor = 0;
        for (TrabajoDigitalizacion t : trabajoDao.listar()) {
            String codigo = t.getCodigo();
            if (codigo != null && codigo.matches("DIG-\\d{4}")) {
                int numero = Integer.parseInt(codigo.substring(4));
                if (numero > mayor) {
                    mayor = numero;
                }
            }
        }
        int siguiente = mayor + 1;
        if (siguiente > MAX_CORRELATIVO) {
            throw new ValidacionException("codigo",
                    "Se alcanzó el límite máximo de códigos correlativos (DIG-9999).");
        }
        return String.format("DIG-%04d", siguiente);
    }

    // Valida las reglas Limite por entidad relacionada R2 y capacidad maxima por tipo R3
    public void registrarTrabajo(TrabajoDigitalizacion trabajo) throws PersistenciaException {
        if (trabajo == null) {
            throw new ValidacionException("trabajo", "El trabajo de digitalización no puede ser nulo.");
        }
        if (trabajo.getCliente() == null) {
            throw new ValidacionException("cliente", "Debe seleccionar un cliente registrado.");
        }

        String rutCliente = trabajo.getCliente().getRut();
        if (clienteDao.buscarPorRut(rutCliente) == null) {
            throw new ValidacionException("cliente",
                    "El cliente con RUT " + rutCliente + " no está registrado en la base de datos.");
        }

        List<TrabajoDigitalizacion> actuales = trabajoDao.listar();

        // Verifica que el codigo sea unico
        for (TrabajoDigitalizacion existente : actuales) {
            if (existente.getCodigo().equalsIgnoreCase(trabajo.getCodigo())) {
                throw new ValidacionException("codigo",
                        "Ya existe un trabajo registrado con el código " + trabajo.getCodigo() + ".");
            }
        }

        // limite por entidad relacionada R2
        int trabajosCliente = contarTrabajosPorCliente(rutCliente, actuales);
        if (trabajosCliente >= MAX_TRABAJOS_POR_CLIENTE) {
            throw new ValidacionException("cliente",
                    "El cliente " + trabajo.getCliente().getNombre()
                            + " ya alcanzó el límite máximo de " + MAX_TRABAJOS_POR_CLIENTE + " trabajos.");
        }

        // capacidad maxima por tipo R2, no cuenta los que estan en estado Listo
        if (trabajo.getEstado() != EstadoDigitalizacion.LISTO) {
            if (trabajo instanceof DigitalizacionVideo) {
                int videosActivos = contarVideosActivos(actuales);
                if (videosActivos >= MAX_VIDEOS_ACTIVOS) {
                    throw new ValidacionException("tipo",
                            "El taller alcanzó su capacidad máxima de " + MAX_VIDEOS_ACTIVOS
                                    + " digitalizaciones de video activas.");
                }
            } else if (trabajo instanceof EscaneoFotografico) {
                int escaneosActivos = contarEscaneosActivos(actuales);
                if (escaneosActivos >= MAX_ESCANEOS_ACTIVOS) {
                    throw new ValidacionException("tipo",
                            "El taller alcanzó su capacidad máxima de " + MAX_ESCANEOS_ACTIVOS
                                    + " escaneos fotográficos activos.");
                }
            }
        }

        trabajoDao.insertar(trabajo);
    }

    // Avanza al estado siguiente
    public TrabajoDigitalizacion avanzarEstado(String codigo) throws PersistenciaException {
        TrabajoDigitalizacion trabajo = buscarTrabajoPorCodigo(codigo);
        if (trabajo == null) {
            throw new ValidacionException("codigo",
                    "No se encontró ningún trabajo con el código " + codigo + ".");
        }
        if (trabajo.getEstado() == EstadoDigitalizacion.LISTO) {
            throw new ValidacionException("estado",
                    "El trabajo " + trabajo.getCodigo() + " ya se encuentra en estado Listo para entrega.");
        }

        EstadoDigitalizacion siguienteEstado = trabajo.getEstado().siguiente();
        trabajo.setEstado(siguienteEstado);
        trabajoDao.actualizar(trabajo);
        return trabajo;
    }

    public void eliminarTrabajo(String codigo) throws PersistenciaException {
        if (codigo == null || codigo.isBlank()) {
            throw new ValidacionException("codigo", "Debe seleccionar un trabajo para eliminar.");
        }
        trabajoDao.eliminar(codigo.trim().toUpperCase());
    }

    // Regla para descuento R4

    public boolean aplicaDescuento(String rutCliente, List<TrabajoDigitalizacion> trabajos) {
        return contarTrabajosPorCliente(rutCliente, trabajos) >= MIN_TRABAJOS_DESCUENTO;
    }

    public boolean aplicaDescuento(String rutCliente) throws PersistenciaException {
        return aplicaDescuento(rutCliente, trabajoDao.listar());
    }

    // Calcula el precio final solo si aplica la regla para descuento R4
    public int calcularPrecioFinal(TrabajoDigitalizacion trabajo, List<TrabajoDigitalizacion> todosLosTrabajos) {
        int precioBase = trabajo.calcularPrecio();
        if (aplicaDescuento(trabajo.getCliente().getRut(), todosLosTrabajos)) {
            return (int) Math.round(precioBase * FACTOR_DESCUENTO);
        }
        return precioBase;
    }

    public int calcularPrecioFinal(TrabajoDigitalizacion trabajo) throws PersistenciaException {
        return calcularPrecioFinal(trabajo, trabajoDao.listar());
    }

    // suma el valor calculado en clp
    public int calcularTotalIngresos(List<TrabajoDigitalizacion> trabajos) {
        Map<String, Integer> conteoPorRut = new HashMap<>();
        for (TrabajoDigitalizacion t : trabajos) {
            String rut = t.getCliente().getRut().toUpperCase();
            conteoPorRut.put(rut, conteoPorRut.getOrDefault(rut, 0) + 1);
        }

        int total = 0;
        for (TrabajoDigitalizacion t : trabajos) {
            int precio = t.calcularPrecio();
            int cantidadCliente = conteoPorRut.getOrDefault(t.getCliente().getRut().toUpperCase(), 0);
            if (cantidadCliente >= MIN_TRABAJOS_DESCUENTO) {
                precio = (int) Math.round(precio * FACTOR_DESCUENTO);
            }
            total += precio;
        }
        return total;
    }

    public int calcularTotalIngresos() throws PersistenciaException {
        return calcularTotalIngresos(trabajoDao.listar());
    }

    public int contarTrabajosPorCliente(String rutCliente, List<TrabajoDigitalizacion> trabajos) {
        if (rutCliente == null || rutCliente.isBlank()) {
            return 0;
        }
        int contador = 0;
        for (TrabajoDigitalizacion t : trabajos) {
            if (t.getCliente().getRut().equalsIgnoreCase(rutCliente.trim())) {
                contador++;
            }
        }
        return contador;
    }

    public int contarVideosActivos(List<TrabajoDigitalizacion> trabajos) {
        int contador = 0;
        for (TrabajoDigitalizacion t : trabajos) {
            if (t instanceof DigitalizacionVideo && t.getEstado() != EstadoDigitalizacion.LISTO) {
                contador++;
            }
        }
        return contador;
    }

    public int contarEscaneosActivos(List<TrabajoDigitalizacion> trabajos) {
        int contador = 0;
        for (TrabajoDigitalizacion t : trabajos) {
            if (t instanceof EscaneoFotografico && t.getEstado() != EstadoDigitalizacion.LISTO) {
                contador++;
            }
        }
        return contador;
    }
}
