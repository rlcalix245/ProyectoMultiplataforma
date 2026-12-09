package com.mycompany.proyectojoyeria;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Acceso a datos de la tabla Clientes. */
public class ClienteDAO {

    /** Todas las filas como {ID, Nombre, Teléfono, Correo}. */
    public List<Object[]> listar() throws SQLException {
        String sql = "SELECT IdCliente, NombreCompleto, Telefono, Correo FROM Clientes ORDER BY IdCliente";
        List<Object[]> filas = new ArrayList<>();
        try (Connection cn = Conexion.obtener();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                filas.add(new Object[]{rs.getInt(1), rs.getString(2), rs.getString(3), rs.getString(4)});
            }
        }
        return filas;
    }

    public void insertar(String nombre, String telefono, String correo) throws SQLException {
        String sql = "INSERT INTO Clientes (NombreCompleto, Telefono, Correo) VALUES (?, ?, ?)";
        try (Connection cn = Conexion.obtener(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, nombre);
            ps.setString(2, telefono);
            ps.setString(3, correo);
            ps.executeUpdate();
        }
    }

    public void actualizar(int id, String nombre, String telefono, String correo) throws SQLException {
        String sql = "UPDATE Clientes SET NombreCompleto = ?, Telefono = ?, Correo = ? WHERE IdCliente = ?";
        try (Connection cn = Conexion.obtener(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, nombre);
            ps.setString(2, telefono);
            ps.setString(3, correo);
            ps.setInt(4, id);
            ps.executeUpdate();
        }
    }

    public void eliminar(int id) throws SQLException {
        try (Connection cn = Conexion.obtener();
             PreparedStatement ps = cn.prepareStatement("DELETE FROM Clientes WHERE IdCliente = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    /** ¿Otro cliente (distinto de idIgnorar) ya tiene este teléfono? Usa -1 para no ignorar a nadie. */
    public boolean existeTelefono(String telefono, int idIgnorar) throws SQLException {
        return existe("SELECT 1 FROM Clientes WHERE Telefono = ? AND IdCliente <> ?", telefono, idIgnorar);
    }

    /** ¿Otro cliente (distinto de idIgnorar) ya tiene este correo? (no distingue mayúsculas) */
    public boolean existeCorreo(String correo, int idIgnorar) throws SQLException {
        return existe("SELECT 1 FROM Clientes WHERE Correo = ? AND IdCliente <> ?", correo, idIgnorar);
    }

    private boolean existe(String sql, String valor, int idIgnorar) throws SQLException {
        try (Connection cn = Conexion.obtener(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, valor);
            ps.setInt(2, idIgnorar);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    /** Para la pantalla de ventas: clientes cuyo nombre contiene el texto. Devuelve {ID, Nombre}. */
    public List<Object[]> buscarPorNombre(String texto) throws SQLException {
        String sql = "SELECT TOP 20 IdCliente, NombreCompleto FROM Clientes "
                   + "WHERE NombreCompleto LIKE ? ORDER BY NombreCompleto";
        List<Object[]> filas = new ArrayList<>();
        try (Connection cn = Conexion.obtener(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, "%" + texto + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    filas.add(new Object[]{rs.getInt(1), rs.getString(2)});
                }
            }
        }
        return filas;
    }
}
