package org.example.dao;

import org.example.database.DatabaseConnection;
import org.example.model.Cliente;
import org.example.model.DigitalizacionVideo;
import org.example.model.EscaneoFotografico;
import org.example.model.EstadoDigitalizacion;
import org.example.model.TrabajoDigitalizacion;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.ArrayList;
import java.util.List;

public class TrabajoDigitalizacionDaoBD implements TrabajoDigitalizacionDAO {

    private static final String TIPO_VIDEO = "DIGITALIZACION DE VIDEO";
    private static final String TIPO_FOTO = "ESCANEO FOTOGRAFICO";

    private static final String SQL_LISTAR =
            "SELECT t.codigo, t.tipo, t.descripcion, t.tarifa_base, t.estado, "
                    + "       c.rut AS rut_cliente, c.nombre AS nombre_cliente, c.correo AS correo_cliente, "
                    + "       v.formato, v.duracion, "
                    + "       e.soporte, e.cantidad_fotos "
                    + "FROM trabajo_digitalizacion t "
                    + "INNER JOIN cliente c ON t.rut_cliente = c.rut "
                    + "LEFT JOIN digitalizacion_video v ON t.codigo = v.codigo "
                    + "LEFT JOIN escaneo_fotografico e ON t.codigo = e.codigo "
                    + "ORDER BY t.codigo";

    private static final String SQL_INSERTAR_TRABAJO =
            "INSERT INTO trabajo_digitalizacion (codigo, tipo, descripcion, tarifa_base, estado, rut_cliente) "
                    + "VALUES (?, ?, ?, ?, ?, ?)";
    private static final String SQL_INSERTAR_VIDEO =
            "INSERT INTO digitalizacion_video (codigo, formato, duracion) VALUES (?, ?, ?)";
    private static final String SQL_INSERTAR_ESCANEO =
            "INSERT INTO escaneo_fotografico (codigo, soporte, cantidad_fotos) VALUES (?, ?, ?)";

    private static final String SQL_ACTUALIZAR_TRABAJO =
            "UPDATE trabajo_digitalizacion SET descripcion = ?, tarifa_base = ?, estado = ?, rut_cliente = ? "
                    + "WHERE codigo = ?";
    private static final String SQL_ACTUALIZAR_VIDEO =
            "UPDATE digitalizacion_video SET formato = ?, duracion = ? WHERE codigo = ?";
    private static final String SQL_ACTUALIZAR_ESCANEO =
            "UPDATE escaneo_fotografico SET soporte = ?, cantidad_fotos = ? WHERE codigo = ?";

    // Las filas de digitalizacion_video / escaneo_fotografico se borran por ON DELETE CASCADE.
    private static final String SQL_ELIMINAR =
            "DELETE FROM trabajo_digitalizacion WHERE codigo = ?";

    // ------------------------------------------------------------------ READ

    @Override
    public List<TrabajoDigitalizacion> listar() throws PersistenciaException {
        List<TrabajoDigitalizacion> trabajos = new ArrayList<>();
        try (Connection conexion = DatabaseConnection.getConnection();
             PreparedStatement ps = conexion.prepareStatement(SQL_LISTAR);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                trabajos.add(mapear(rs));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudieron leer los trabajos de digitalización desde la base de datos.", e);
        }
        return trabajos;
    }

    private TrabajoDigitalizacion mapear(ResultSet rs) throws SQLException {
        String codigo = rs.getString("codigo");
        String descripcion = rs.getString("descripcion");
        int tarifaBase = rs.getInt("tarifa_base");
        EstadoDigitalizacion estado = EstadoDigitalizacion.desdeNombre(rs.getString("estado"));
        Cliente cliente = new Cliente(
                rs.getString("rut_cliente"),
                rs.getString("nombre_cliente"),
                rs.getString("correo_cliente")
        );

        String tipo = rs.getString("tipo");
        switch (tipo) {
            case TIPO_VIDEO:
                return new DigitalizacionVideo(
                        codigo, descripcion, tarifaBase, estado, cliente,
                        rs.getString("formato"), rs.getInt("duracion")
                );
            case TIPO_FOTO:
                return new EscaneoFotografico(
                        codigo, descripcion, tarifaBase, estado, cliente,
                        rs.getString("soporte"), rs.getInt("cantidad_fotos")
                );
            default:
                throw new SQLException("Tipo de digitalización desconocido en la base de datos: " + tipo);
        }
    }

    // ---------------------------------------------------------------- CREATE

    @Override
    public void insertar(TrabajoDigitalizacion trabajo) throws PersistenciaException {
        Connection conexion = null;
        try {
            conexion = DatabaseConnection.getConnection();
            conexion.setAutoCommit(false);

            try (PreparedStatement ps = conexion.prepareStatement(SQL_INSERTAR_TRABAJO)) {
                ps.setString(1, trabajo.getCodigo());
                ps.setString(2, tipoDe(trabajo));
                ps.setString(3, trabajo.getDescripcion());
                ps.setInt(4, trabajo.getTarifaBase());
                ps.setString(5, trabajo.getEstado().name());
                ps.setString(6, trabajo.getCliente().getRut());
                verificarUnaFila(ps.executeUpdate(), "insertar el trabajo " + trabajo.getCodigo());
            }
            insertarDatosPropios(conexion, trabajo);

            conexion.commit();
        } catch (SQLIntegrityConstraintViolationException e) {
            deshacer(conexion);
            throw new PersistenciaException("Ya existe un trabajo con el código " + trabajo.getCodigo()
                    + " o el cliente asociado no es válido.", e);
        } catch (SQLException e) {
            deshacer(conexion);
            throw new PersistenciaException("No se pudo registrar el trabajo " + trabajo.getCodigo() + ".", e);
        } finally {
            DatabaseConnection.cerrar(conexion);
        }
    }

    private void insertarDatosPropios(Connection conexion, TrabajoDigitalizacion trabajo) throws SQLException {
        if (trabajo instanceof DigitalizacionVideo video) {
            try (PreparedStatement ps = conexion.prepareStatement(SQL_INSERTAR_VIDEO)) {
                ps.setString(1, video.getCodigo());
                ps.setString(2, video.getFormato());
                ps.setInt(3, video.getDuracion());
                verificarUnaFila(ps.executeUpdate(), "insertar los datos de video");
            }
        } else if (trabajo instanceof EscaneoFotografico escaneo) {
            try (PreparedStatement ps = conexion.prepareStatement(SQL_INSERTAR_ESCANEO)) {
                ps.setString(1, escaneo.getCodigo());
                ps.setString(2, escaneo.getSoporte());
                ps.setInt(3, escaneo.getCantidadFotos());
                verificarUnaFila(ps.executeUpdate(), "insertar los datos de escaneo fotográfico");
            }
        }
    }

    // ---------------------------------------------------------------- UPDATE

    @Override
    public void actualizar(TrabajoDigitalizacion trabajo) throws PersistenciaException {
        Connection conexion = null;
        try {
            conexion = DatabaseConnection.getConnection();
            conexion.setAutoCommit(false);

            try (PreparedStatement ps = conexion.prepareStatement(SQL_ACTUALIZAR_TRABAJO)) {
                ps.setString(1, trabajo.getDescripcion());
                ps.setInt(2, trabajo.getTarifaBase());
                ps.setString(3, trabajo.getEstado().name());
                ps.setString(4, trabajo.getCliente().getRut());
                ps.setString(5, trabajo.getCodigo());
                verificarUnaFila(ps.executeUpdate(), "actualizar el trabajo " + trabajo.getCodigo());
            }
            actualizarDatosPropios(conexion, trabajo);

            conexion.commit();
        } catch (SQLException e) {
            deshacer(conexion);
            throw new PersistenciaException("No se pudo actualizar el trabajo " + trabajo.getCodigo() + ".", e);
        } finally {
            DatabaseConnection.cerrar(conexion);
        }
    }

    private void actualizarDatosPropios(Connection conexion, TrabajoDigitalizacion trabajo) throws SQLException {
        if (trabajo instanceof DigitalizacionVideo video) {
            try (PreparedStatement ps = conexion.prepareStatement(SQL_ACTUALIZAR_VIDEO)) {
                ps.setString(1, video.getFormato());
                ps.setInt(2, video.getDuracion());
                ps.setString(3, video.getCodigo());
                verificarUnaFila(ps.executeUpdate(), "actualizar los datos de video");
            }
        } else if (trabajo instanceof EscaneoFotografico escaneo) {
            try (PreparedStatement ps = conexion.prepareStatement(SQL_ACTUALIZAR_ESCANEO)) {
                ps.setString(1, escaneo.getSoporte());
                ps.setInt(2, escaneo.getCantidadFotos());
                ps.setString(3, escaneo.getCodigo());
                verificarUnaFila(ps.executeUpdate(), "actualizar los datos de escaneo fotográfico");
            }
        }
    }

    // ---------------------------------------------------------------- DELETE

    @Override
    public void eliminar(String codigo) throws PersistenciaException {
        try (Connection conexion = DatabaseConnection.getConnection();
             PreparedStatement ps = conexion.prepareStatement(SQL_ELIMINAR)) {
            ps.setString(1, codigo);
            verificarUnaFila(ps.executeUpdate(), "eliminar el trabajo " + codigo);
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo eliminar el trabajo " + codigo + ".", e);
        }
    }

    // ------------------------------------------------------------- auxiliares

    private String tipoDe(TrabajoDigitalizacion trabajo) {
        return trabajo instanceof DigitalizacionVideo ? TIPO_VIDEO : TIPO_FOTO;
    }

    private void verificarUnaFila(int filasAfectadas, String operacion) throws SQLException {
        if (filasAfectadas != 1) {
            throw new SQLException("Se esperaba 1 fila al " + operacion + " y se afectaron " + filasAfectadas + ".");
        }
    }

    private void deshacer(Connection conexion) {
        if (conexion != null) {
            try {
                conexion.rollback();
            } catch (SQLException e) {
                System.err.println("No se pudo deshacer la transacción: " + e.getMessage());
            }
        }
    }
}