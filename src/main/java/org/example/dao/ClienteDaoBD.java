package org.example.dao;

import org.example.database.DatabaseConnection;
import org.example.model.Cliente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.ArrayList;
import java.util.List;

public class ClienteDaoBD implements ClienteDAO {

    private static final String SQL_LISTAR =
            "SELECT rut, nombre, correo FROM cliente ORDER BY nombre ASC";
    private static final String SQL_BUSCAR_POR_RUT =
            "SELECT rut, nombre, correo FROM cliente WHERE rut = ?";
    private static final String SQL_INSERTAR =
            "INSERT INTO cliente (rut, nombre, correo) VALUES (?, ?, ?)";
    private static final String SQL_ACTUALIZAR =
            "UPDATE cliente SET nombre = ?, correo = ? WHERE rut = ?";
    private static final String SQL_ELIMINAR =
            "DELETE FROM cliente WHERE rut = ?";

    // ------------------------------------------------------------------ READ

    @Override
    public List<Cliente> listar() throws PersistenciaException {
        List<Cliente> clientes = new ArrayList<>();
        try (Connection conexion = DatabaseConnection.getConnection();
             PreparedStatement ps = conexion.prepareStatement(SQL_LISTAR);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                clientes.add(mapear(rs));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudieron leer los clientes desde la base de datos.", e);
        }
        return clientes;
    }

    @Override
    public Cliente buscarPorRut(String rut) throws PersistenciaException {
        if (rut == null || rut.isBlank()) {
            return null;
        }
        try (Connection conexion = DatabaseConnection.getConnection();
             PreparedStatement ps = conexion.prepareStatement(SQL_BUSCAR_POR_RUT)) {
            ps.setString(1, rut.trim().toUpperCase());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapear(rs);
                }
            }
            return null;
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo buscar el cliente con RUT " + rut + ".", e);
        }
    }

    // ---------------------------------------------------------------- CREATE

    @Override
    public void insertar(Cliente cliente) throws PersistenciaException {
        try (Connection conexion = DatabaseConnection.getConnection();
             PreparedStatement ps = conexion.prepareStatement(SQL_INSERTAR)) {
            ps.setString(1, cliente.getRut());
            ps.setString(2, cliente.getNombre());
            ps.setString(3, cliente.getCorreo());
            verificarUnaFila(ps.executeUpdate(), "insertar el cliente " + cliente.getRut());
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new PersistenciaException("Ya existe un cliente registrado con el RUT " + cliente.getRut() + ".", e);
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo registrar el cliente " + cliente.getRut() + ".", e);
        }
    }

    // ---------------------------------------------------------------- UPDATE

    @Override
    public void actualizar(Cliente cliente) throws PersistenciaException {
        try (Connection conexion = DatabaseConnection.getConnection();
             PreparedStatement ps = conexion.prepareStatement(SQL_ACTUALIZAR)) {
            ps.setString(1, cliente.getNombre());
            ps.setString(2, cliente.getCorreo());
            ps.setString(3, cliente.getRut());
            verificarUnaFila(ps.executeUpdate(), "actualizar el cliente " + cliente.getRut());
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo actualizar el cliente " + cliente.getRut() + ".", e);
        }
    }

    // ---------------------------------------------------------------- DELETE

    @Override
    public void eliminar(String rut) throws PersistenciaException {
        try (Connection conexion = DatabaseConnection.getConnection();
             PreparedStatement ps = conexion.prepareStatement(SQL_ELIMINAR)) {
            ps.setString(1, rut.trim().toUpperCase());
            verificarUnaFila(ps.executeUpdate(), "eliminar el cliente " + rut);
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new PersistenciaException(
                    "No se puede eliminar el cliente " + rut + " porque tiene trabajos asociados.", e);
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo eliminar el cliente " + rut + ".", e);
        }
    }

    // ------------------------------------------------------------- auxiliares

    private Cliente mapear(ResultSet rs) throws SQLException {
        return new Cliente(
                rs.getString("rut"),
                rs.getString("nombre"),
                rs.getString("correo")
        );
    }

    private void verificarUnaFila(int filasAfectadas, String operacion) throws SQLException {
        if (filasAfectadas != 1) {
            throw new SQLException("Se esperaba 1 fila al " + operacion + " y se afectaron " + filasAfectadas + ".");
        }
    }
}