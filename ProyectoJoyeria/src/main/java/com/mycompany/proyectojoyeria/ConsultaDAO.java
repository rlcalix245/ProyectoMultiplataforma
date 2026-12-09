/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.proyectojoyeria;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.format.DateTimeFormatter;
import javax.swing.table.DefaultTableModel;
/**
 *
 * @author danie
 */
public class ConsultaDAO {
    public static final String PRODUCTOS_DISPONIBLES = "dbo.vw_ProductosDisponibles";
    public static final String VENTAS_REALIZADAS     = "dbo.vw_VentasRealizadas";
    public static final String COMPRAS_POR_CLIENTE   = "dbo.vw_ComprasPorCliente";
    public static final String POCAS_EXISTENCIAS     = "dbo.vw_PocasExistencias";

    // Las fechas se muestran como en la pantalla de ventas: 05/12/2026
    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    /**
     * Lee una vista completa y la devuelve lista para ponerla en un JTable.
     * Solo se debe llamar con las constantes de arriba.
     */
    public DefaultTableModel consultar(String vista) throws SQLException {
        try (Connection cn = Conexion.obtener();
             Statement st = cn.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM " + vista)) {
            return armarModelo(rs);
        }
    }

    /** Detalle de todas las compras de un cliente: Venta, Fecha, Producto, Cantidad, Precio, Subtotal. */
    public DefaultTableModel comprasDeCliente(int idCliente) throws SQLException {
        String sql = "SELECT v.IdVenta AS [Venta], v.Fecha, p.Nombre AS Producto, "
                   + "d.Cantidad, d.PrecioUnitario AS Precio, d.Subtotal "
                   + "FROM dbo.Ventas v "
                   + "JOIN dbo.DetalleVenta d ON d.IdVenta = v.IdVenta "
                   + "JOIN dbo.Productos p ON p.IdProducto = d.IdProducto "
                   + "WHERE v.IdCliente = ? "
                   + "ORDER BY v.IdVenta, p.Nombre";
        try (Connection cn = Conexion.obtener();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, idCliente);
            try (ResultSet rs = ps.executeQuery()) {
                return armarModelo(rs);
            }
        }
    }

    /** Convierte cualquier resultado en un modelo de tabla (columnas y filas salen de la consulta). */
    private DefaultTableModel armarModelo(ResultSet rs) throws SQLException {
        ResultSetMetaData md = rs.getMetaData();
        int n = md.getColumnCount();
        String[] columnas = new String[n];
        for (int i = 0; i < n; i++) {
            columnas[i] = md.getColumnLabel(i + 1);
        }

        DefaultTableModel modelo = new DefaultTableModel(null, columnas) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
        while (rs.next()) {
            Object[] fila = new Object[n];
            for (int i = 0; i < n; i++) {
                Object valor = rs.getObject(i + 1);
                if (valor instanceof java.sql.Date) {
                    valor = ((java.sql.Date) valor).toLocalDate().format(FORMATO_FECHA);
                }
                fila[i] = valor;
            }
            modelo.addRow(fila);
        }
        return modelo;
    }
}
