package org.example.dao;

import org.example.database.DatabaseConnection;
import org.example.model.Cliente;
import org.example.model.ValidacionException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ClienteDaoBD implements ClienteDAO {

    private static final int MYSQL_ERROR_DUPLICADO = 1062;

    @Override
    public void insertar(Cliente cliente) {
        String sql = "INSERT INTO cliente (rut, nombre, correo) VALUES (?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, cliente.getRut());
            ps.setString(2, cliente.getNombre());
            ps.setString(3, cliente.getCorreo());
            ps.executeUpdate();

        } catch (SQLException e) {
            if (e.getErrorCode() == MYSQL_ERROR_DUPLICADO) {
                throw new ValidacionException("rut",
                        "Ya existe un cliente registrado con el RUT " + cliente.getRut() + ".");
            }
            throw new RuntimeException("Error al insertar el cliente en la base de datos.", e);
        }
    }

    @Override
    public Cliente buscarPorRut(String rut) {
        if (rut == null || rut.isBlank()) {
            return null;
        }
        String sql = "SELECT rut, nombre, correo FROM cliente WHERE rut = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, rut.trim().toUpperCase());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearCliente(rs);
                }
            }
            return null;

        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar el cliente por RUT.", e);
        }
    }

    @Override
    public List<Cliente> listarTodos() {
        String sql = "SELECT rut, nombre, correo FROM cliente ORDER BY nombre ASC";
        List<Cliente> clientes = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                clientes.add(mapearCliente(rs));
            }
            return clientes;

        } catch (SQLException e) {
            throw new RuntimeException("Error al listar los clientes desde la base de datos.", e);
        }
    }

    @Override
    public void actualizar(Cliente cliente) {
        String sql = "UPDATE cliente SET nombre = ?, correo = ? WHERE rut = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, cliente.getNombre());
            ps.setString(2, cliente.getCorreo());
            ps.setString(3, cliente.getRut());
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Error al actualizar el cliente.", e);
        }
    }

    @Override
    public void eliminar(String rut) {
        String sql = "DELETE FROM cliente WHERE rut = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, rut.trim().toUpperCase());
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("No se puede eliminar el cliente (puede tener trabajos asociados).", e);
        }
    }

    private Cliente mapearCliente(ResultSet rs) throws SQLException {
        return new Cliente(
                rs.getString("rut"),
                rs.getString("nombre"),
                rs.getString("correo")
        );
    }
}
