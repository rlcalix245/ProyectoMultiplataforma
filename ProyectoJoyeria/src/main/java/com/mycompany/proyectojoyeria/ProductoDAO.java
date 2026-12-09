package com.mycompany.proyectojoyeria;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Acceso a datos de la tabla Productos. */
public class ProductoDAO {

    /** Todas las filas como {ID, Nombre, Categoría, Precio, Cantidad}. */
    public List<Object[]> listar() throws SQLException {
        String sql = "SELECT IdProducto, Nombre, Categoria, Precio, Cantidad FROM Productos ORDER BY IdProducto";
        List<Object[]> filas = new ArrayList<>();
        try (Connection cn = Conexion.obtener();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                filas.add(new Object[]{rs.getInt(1), rs.getString(2), rs.getString(3),
                                       rs.getBigDecimal(4), rs.getInt(5)});
            }
        }
        return filas;
    }

    public void insertar(String nombre, String categoria, BigDecimal precio, int cantidad) throws SQLException {
        String sql = "INSERT INTO Productos (Nombre, Categoria, Precio, Cantidad) VALUES (?, ?, ?, ?)";
        try (Connection cn = Conexion.obtener(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, nombre);
            ps.setString(2, categoria);
            ps.setBigDecimal(3, precio);
            ps.setInt(4, cantidad);
            ps.executeUpdate();
        }
    }

    public void actualizar(int id, String nombre, String categoria, BigDecimal precio, int cantidad)
            throws SQLException {
        String sql = "UPDATE Productos SET Nombre = ?, Categoria = ?, Precio = ?, Cantidad = ? WHERE IdProducto = ?";
        try (Connection cn = Conexion.obtener(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, nombre);
            ps.setString(2, categoria);
            ps.setBigDecimal(3, precio);
            ps.setInt(4, cantidad);
            ps.setInt(5, id);
            ps.executeUpdate();
        }
    }

    public void eliminar(int id) throws SQLException {
        try (Connection cn = Conexion.obtener();
             PreparedStatement ps = cn.prepareStatement("DELETE FROM Productos WHERE IdProducto = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    /** Para la pantalla de ventas: productos cuyo nombre contiene el texto. Devuelve {ID, Nombre, Precio, Existencias}. */
    public List<Object[]> buscarPorNombre(String texto) throws SQLException {
        String sql = "SELECT TOP 20 IdProducto, Nombre, Precio, Cantidad FROM Productos "
                   + "WHERE Nombre LIKE ? ORDER BY Nombre";
        List<Object[]> filas = new ArrayList<>();
        try (Connection cn = Conexion.obtener(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, "%" + texto + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    filas.add(new Object[]{rs.getInt(1), rs.getString(2), rs.getBigDecimal(3), rs.getInt(4)});
                }
            }
        }
        return filas;
    }
}
