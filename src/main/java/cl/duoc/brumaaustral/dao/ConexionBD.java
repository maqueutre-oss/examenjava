package cl.duoc.brumaaustral.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class ConexionBD {

    private static final String HOST = "localhost";
    private static final int PUERTO = 3306;
    private static final String BASE_DATOS = "bruma_austral";
    private static final String USUARIO = "root";
    private static final String CLAVE = "";

    private static final String URL = "jdbc:mysql://" + HOST + ":" + PUERTO + "/" + BASE_DATOS
            + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Santiago";

    private ConexionBD() {
    }

    public static Connection obtenerConexion() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }

    public static void cerrarConexion(Connection conexion) {
        if (conexion != null) {
            try {
                conexion.close();
            } catch (SQLException e) {
                System.err.println("No se pudo cerrar la conexion: " + e.getMessage());
            }
        }
    }

    public static void deshacer(Connection conexion) {
        if (conexion != null) {
            try {
                conexion.rollback();
            } catch (SQLException e) {
                System.err.println("No se pudo deshacer la transaccion: " + e.getMessage());
            }
        }
    }
}
