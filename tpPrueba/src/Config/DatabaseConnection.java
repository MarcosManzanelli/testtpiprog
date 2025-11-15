package config;
/**
 * Clase responsable de administrar la conexión con la base de datos.
 *
 * Su función principal es centralizar la configuración de acceso y
 * proporcionar un método para obtener una conexión válida mediante JDBC.
 * - Carga el driver JDBC de MySQL (solo la primera vez).
 * - Intenta conectar con la base de datos usando DriverManager.
 * - Devuelve un objeto Connection cuando la conexión es exitosa.
 * - Informa cualquier problema de acceso mediante SQLException.
 *
 * Esta clase NO realiza consultas, NO maneja lógica de negocio
 * y NO interactúa con tablas. Solo entrega la conexión para que
 * los DAO y Services puedan trabajar con la base de datos.
 */

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;


public class DatabaseConnection {

    //Datos de conexión - se configuran directamente en el código
    private static final String URL = "jdbc:mysql://localhost:3306/BasePrueba";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    static {
        try {
            //Carga del driver JDBC de MySQL
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            //Excepción que se lanza si el driver no esté disponible
            throw new RuntimeException("Error: no se encontró el driver JDBC. ", e);
        }
    }

    /*
    Método para la conexión a la base de datos
        @return Connection si la conexión es exitosa
        @throws SQLException si hay un problema al conectarse
     */
    public static Connection getConnection() throws SQLException {
        //Validación para asegurar que las credenciales no estén vacías
        if (URL == null || URL.isEmpty() || USER == null || USER.isEmpty() ) {
            throw new SQLException("Configuración de la base de datos óincompleta o inválida.");
        }

        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
