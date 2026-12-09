package com.mycompany.proyectojoyeria;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Punto único de conexión a la base de datos JoyeriaDB (SQL Server).
 * Si cambias el servidor, el puerto o la contraseña, SOLO se edita aquí.
 */
public class Conexion {

    // localhost = esta misma computadora. 1433 = puerto por defecto de SQL Server.
    // Si usas una instancia con nombre (p. ej. SQLEXPRESS) mira la guía, paso 3.
    private static final String URL =
            "jdbc:sqlserver://localhost:1433;"
          + "databaseName=JoyeriaDB;"
          + "encrypt=true;trustServerCertificate=true";

    // Usuario creado por el script JoyeriaDB.sql
    private static final String USUARIO = "joyeria_app";
    private static final String CLAVE   = "Joyeria#2026";

    private Conexion() { }

    /** Abre una conexión nueva. Quien la pida debe cerrarla (try-with-resources). */
    public static Connection obtener() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }

    /** Convierte un error técnico de SQL Server en un mensaje entendible. */
    public static String explicar(SQLException ex) {
        int codigo = ex.getErrorCode();
        if (codigo == 2627 || codigo == 2601) {
            return "Ya existe un registro con ese dato (nombre, teléfono o correo repetido).";
        }
        if (codigo == 547) {
            return "No se puede completar: el registro está relacionado con ventas.";
        }
        if (codigo == 18456) {
            return "Usuario o contraseña de la base de datos incorrectos (revisa Conexion.java).";
        }
        if (codigo == 4060) {
            return "No existe la base de datos JoyeriaDB. Ejecuta primero el script JoyeriaDB.sql.";
        }
        String estado = ex.getSQLState();
        if ("08001".equals(estado) || "08S01".equals(estado)) {
            return "No se pudo conectar con SQL Server. Revisa que el servicio esté iniciado "
                 + "y que TCP/IP esté habilitado en el puerto 1433.";
        }
        return "Error de base de datos: " + ex.getMessage();
    }
}
