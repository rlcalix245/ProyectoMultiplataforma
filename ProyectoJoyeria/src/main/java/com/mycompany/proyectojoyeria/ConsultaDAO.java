package com.mycompany.proyectojoyeria;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import javax.swing.table.DefaultTableModel;

/** Ejecuta las consultas de la pantalla FrmConsultas (están guardadas como vistas en la BD). */
public class ConsultaDAO {

    public static final String PRODUCTOS_DISPONIBLES = "dbo.vw_ProductosDisponibles";
    public static final String VENTAS_REALIZADAS     = "dbo.vw_VentasRealizadas";
    public static final String COMPRAS_POR_CLIENTE   = "dbo.vw_ComprasPorCliente";
    public static final String POCAS_EXISTENCIAS     = "dbo.vw_PocasExistencias";

    /**
     * Lee una vista completa y la devuelve lista para ponerla en un JTable.
     * Solo se debe llamar con las constantes de arriba.
     */
    public DefaultTableModel consultar(String vista) throws SQLException {
        try (Connection cn = Conexion.obtener();
             Statement st = cn.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM " + vista)) {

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
                    fila[i] = rs.getObject(i + 1);
                }
                modelo.addRow(fila);
            }
            return modelo;
        }
    }
}
