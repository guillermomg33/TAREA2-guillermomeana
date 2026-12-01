/**
* Clase CredencialesDAO.java
*
* @author GUILLERMO MEANA GONZÁLEZ
* @version 1.0
*/

package dao;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import entidades.Sesion;
import enums.Perfil;

public class CredencialesDAO {
	// Consultas sobre la tabla credenciales
	// Los INSERT se hacen junto con el empleado, en EmpleadoDAO

	/**
	 * Busca un usuario con esa contraseña
	 * Si existe devuelve su Sesion, y si no, null
	 */
	public Sesion buscar(String usuario, String password) throws SQLException {
		// Hacemos JOIN con empleado para sacar también su nombre
		String sql = "SELECT c.perfil, e.nombre, e.apellidos "
				+ "FROM credenciales c JOIN empleado e ON e.id = c.id_empleado "
				+ "WHERE c.usuario = ? AND c.password = ?";
		// Con PreparedStatement y '?' lo que escribe el usuario nunca se mezcla con el SQL
		// Así evitamos la inyección SQL
		try (PreparedStatement ps = ConexionBD.getConexion().prepareStatement(sql)) {
			ps.setString(1, usuario);
			ps.setString(2, password);
			try (ResultSet rs = ps.executeQuery()) {
				if (rs.next()) {
					String nombreCompleto = rs.getString("nombre") + " " + rs.getString("apellidos");
					return new Sesion(usuario, nombreCompleto, Perfil.valueOf(rs.getString("perfil")));
				}
			}
		}
		return null;
	}

	/**
	 * Devuelve true si ya hay alguien con ese nombre de usuario
	 */
	public boolean existeUsuario(String usuario) throws SQLException {
		try (PreparedStatement ps = ConexionBD.getConexion().prepareStatement(
				"SELECT 1 FROM credenciales WHERE usuario = ?")) {
			ps.setString(1, usuario);
			try (ResultSet rs = ps.executeQuery()) {
				// Si hay alguna fila, es que existe
				return rs.next();
			}
		}
	}
}
