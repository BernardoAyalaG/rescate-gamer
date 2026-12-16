package cl.duoc.rescategamer.conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionBD {

    private static final String URL = "jdbc:oracle:thin:@examendb_high?TNS_ADMIN=F:/DUOC/Wallet_examenDB";
    private static final String USUARIO = "admin";
    private static final String CLAVE = "Apex.Duoc.2026";

    private ConexionBD() {
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }

    public static void cerrar(Connection conexion) {
        if (conexion != null) {
            try {
                conexion.close();
            } catch (SQLException e) {
                // la conexión ya estaba cerrada o no responde; no hay nada más que hacer
            }
        }
    }
}