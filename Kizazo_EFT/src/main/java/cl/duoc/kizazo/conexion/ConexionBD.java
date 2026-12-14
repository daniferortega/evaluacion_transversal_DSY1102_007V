package cl.duoc.kizazo.conexion;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Único lugar donde están los datos de conexión a la base de datos.
 */
public class ConexionBD {

    // Oracle Autonomous Database con wallet. La carpeta "wallet" está en la raíz del proyecto.
    private static final String ALIAS_TNS = "<ALIAS_TNS>";     // p.ej. unidad3_high (ver wallet/tnsnames.ora)
    private static final String USUARIO   = "<USUARIO_BD>";
    private static final String CLAVE     = "<CLAVE_BD>";
    private static final String URL = "jdbc:oracle:thin:@" + ALIAS_TNS
            + "?TNS_ADMIN=" + Path.of("wallet").toAbsolutePath();

    private ConexionBD() {
    }

    /**
     * Abre una nueva conexión. Quien la pide debe cerrarla (try-with-resources).
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }
}
