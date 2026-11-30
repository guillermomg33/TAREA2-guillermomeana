/**
* Clase ConexionBD.java
*
* @author GUILLERMO MEANA GONZÁLEZ
* @version 1.0
*/

package dao;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class ConexionBD {
	// Patrón de diseño Singleton, una única conexión a la BD mientras el programa está en marcha
	// Se crea la primera vez que alguien la pide y después se reutiliza siempre la misma
	private static Connection conexion;

	// Si ponemos el constructor privado nadie puede crear otra conexión
	private ConexionBD() {}

	/**
	 * Devuelve la conexión, abriéndola si todavía no existe o si se había cerrado
	 * Los datos de conexión se leen de db.properties (src/main/resources)
	 */
	public static Connection getConexion() throws SQLException {
		if (conexion == null || conexion.isClosed()) {
			Properties props = cargarPropiedades();
			conexion = DriverManager.getConnection(
					props.getProperty("url"),
					props.getProperty("usuario"),
					props.getProperty("password"));
		}
		return conexion;
	}

	/**
	 * Cierra la conexión. Se llama una sola vez, al salir del programa
	 */
	public static void cerrarConexion() {
		try {
			if (conexion != null && !conexion.isClosed()) {
				conexion.close();
			}
		} catch (SQLException e) {
			System.out.println("Error al cerrar la conexión con la BD: " + e.getMessage());
		}
	}

	private static Properties cargarPropiedades() throws SQLException {
		Properties props = new Properties();
		try (InputStream is = ConexionBD.class.getClassLoader().getResourceAsStream("db.properties")) {
			if (is == null) {
				throw new SQLException("No se encontró db.properties en el classpath.");
			}
			props.load(is);
		} catch (IOException e) {
			throw new SQLException("No se pudo leer db.properties: " + e.getMessage());
		}
		return props;
	}
}
