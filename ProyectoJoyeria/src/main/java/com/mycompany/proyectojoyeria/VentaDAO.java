package com.mycompany.proyectojoyeria;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.List;

/** Registra una venta completa (encabezado + detalle + descuento de existencias). */
public class VentaDAO {

    /** Una línea del carrito: qué producto y cuántas unidades. */
    public static class Item {
        public final int idProducto;
        public final int cantidad;

        public Item(int idProducto, int cantidad) {
            this.idProducto = idProducto;
            this.cantidad = cantidad;
        }
    }

    /** Se lanza cuando alguien más vendió el producto y ya no alcanzan las existencias. */
    public static class StockException extends Exception {
        public StockException(String mensaje) {
            super(mensaje);
        }
    }

    /**
     * Guarda la venta como una TRANSACCIÓN: o se guarda todo o no se guarda nada.
     * El precio de cada producto se toma de la base de datos, no de la pantalla.
     *
     * @return el número (IdVenta) de la venta registrada
     */
    public int registrarVenta(int idCliente, LocalDate fecha, List<Item> items)
            throws SQLException, StockException {

        try (Connection cn = Conexion.obtener()) {
            cn.setAutoCommit(false);
            try {
                // 1) Encabezado
                int idVenta;
                try (PreparedStatement ps = cn.prepareStatement(
                        "INSERT INTO Ventas (IdCliente, Fecha) VALUES (?, ?)",
                        Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, idCliente);
                    ps.setDate(2, java.sql.Date.valueOf(fecha));
                    ps.executeUpdate();
                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        rs.next();
                        idVenta = rs.getInt(1);
                    }
                }

                // 2) Detalle + descuento de existencias
                try (PreparedStatement descontar = cn.prepareStatement(
                        "UPDATE Productos SET Cantidad = Cantidad - ? WHERE IdProducto = ? AND Cantidad >= ?");
                     PreparedStatement detalle = cn.prepareStatement(
                        "INSERT INTO DetalleVenta (IdVenta, IdProducto, Cantidad, PrecioUnitario) "
                      + "SELECT ?, IdProducto, ?, Precio FROM Productos WHERE IdProducto = ?")) {

                    for (Item it : items) {
                        descontar.setInt(1, it.cantidad);
                        descontar.setInt(2, it.idProducto);
                        descontar.setInt(3, it.cantidad);
                        if (descontar.executeUpdate() == 0) {
                            throw new StockException("Ya no hay existencias suficientes del producto "
                                    + "con ID " + it.idProducto + ". Vuelve a buscarlo.");
                        }
                        detalle.setInt(1, idVenta);
                        detalle.setInt(2, it.cantidad);
                        detalle.setInt(3, it.idProducto);
                        detalle.executeUpdate();
                    }
                }

                // 3) Total de la venta
                try (PreparedStatement ps = cn.prepareStatement(
                        "UPDATE Ventas SET Total = "
                      + "(SELECT ISNULL(SUM(Subtotal), 0) FROM DetalleVenta WHERE IdVenta = ?) "
                      + "WHERE IdVenta = ?")) {
                    ps.setInt(1, idVenta);
                    ps.setInt(2, idVenta);
                    ps.executeUpdate();
                }

                cn.commit();
                return idVenta;

            } catch (SQLException | StockException e) {
                cn.rollback();   // deshace todo lo hecho en esta venta
                throw e;
            }
        }
    }
}
