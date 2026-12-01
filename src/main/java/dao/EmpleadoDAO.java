/**
* Clase EmpleadoDAO.java
*
* @author GUILLERMO MEANA GONZÁLEZ
* @version 1.0
*/

package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.LinkedHashSet;

import entidades.Cirujano;
import entidades.Credenciales;
import entidades.Empleado;
import entidades.Enfermeria;
import entidades.Secretariado;
import enums.Especialidad;

public class EmpleadoDAO {
	// Herencia en la BD: cada empleado tiene una fila en 'empleado'
	// y otra en la tabla de su tipo (secretariado, enfermeria o cirujano), con el mismo id

	/**
	 * Inserta el empleado, los datos de su puesto y sus credenciales
	 * No hace commit: de la transacción se encarga el servicio
	 */
	public void insertar(Empleado empleado) throws SQLException {
		Connection conexion = ConexionBD.getConexion();

		// 1. Datos comunes
		// RETURN_GENERATED_KEYS nos devuelve el id que genera la BD (AUTO_INCREMENT)
		String sql = "INSERT INTO empleado (nombre, apellidos, telefono, email, nif_nie, direccion) "
				+ "VALUES (?, ?, ?, ?, ?, ?)";
		try (PreparedStatement ps = conexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
			ps.setString(1, empleado.getNombre());
			ps.setString(2, empleado.getApellidos());
			ps.setString(3, empleado.getTelefono());
			ps.setString(4, empleado.getEmail());
			ps.setString(5, empleado.getNifNie());
			ps.setString(6, empleado.getDireccion());
			ps.executeUpdate();
			try (ResultSet claves = ps.getGeneratedKeys()) {
				claves.next();
				empleado.setId(claves.getLong(1));
			}
		}

		// 2. Datos de su puesto, en la tabla de su tipo
		if (empleado instanceof Secretariado secretariado) {
			try (PreparedStatement ps = conexion.prepareStatement(
					"INSERT INTO secretariado (id_empleado, anios_experiencia) VALUES (?, ?)")) {
				ps.setLong(1, secretariado.getId());
				ps.setInt(2, secretariado.getAniosExperiencia());
				ps.executeUpdate();
			}
		} else if (empleado instanceof Enfermeria enfermeria) {
			try (PreparedStatement ps = conexion.prepareStatement(
					"INSERT INTO enfermeria (id_empleado, categoria) VALUES (?, ?)")) {
				ps.setLong(1, enfermeria.getId());
				ps.setString(2, enfermeria.getCategoria().name());
				ps.executeUpdate();
			}
		} else if (empleado instanceof Cirujano cirujano) {
			try (PreparedStatement ps = conexion.prepareStatement(
					"INSERT INTO cirujano (id_empleado) VALUES (?)")) {
				ps.setLong(1, cirujano.getId());
				ps.executeUpdate();
			}
			// Una fila por cada especialidad (relación N:M)
			try (PreparedStatement ps = conexion.prepareStatement(
					"INSERT INTO cirujano_especialidad (id_cirujano, id_especialidad) VALUES (?, ?)")) {
				for (Especialidad especialidad : cirujano.getEspecialidad()) {
					ps.setLong(1, cirujano.getId());
					ps.setInt(2, especialidad.getId());
					ps.executeUpdate();
				}
			}
		}

		// 3. Credenciales de acceso
		Credenciales credenciales = empleado.getCredenciales();
		try (PreparedStatement ps = conexion.prepareStatement(
				"INSERT INTO credenciales (usuario, password, perfil, id_empleado) VALUES (?, ?, ?, ?)")) {
			ps.setString(1, credenciales.getUsuario());
			ps.setString(2, credenciales.getPassword());
			ps.setString(3, credenciales.getPerfil().name());
			ps.setLong(4, empleado.getId());
			ps.executeUpdate();
		}
	}

	/**
	 * Devuelve true si ya hay un empleado con ese NIF/NIE
	 */
	public boolean existeNif(String nifNie) throws SQLException {
		try (PreparedStatement ps = ConexionBD.getConexion().prepareStatement(
				"SELECT 1 FROM empleado WHERE nif_nie = ?")) {
			ps.setString(1, nifNie);
			try (ResultSet rs = ps.executeQuery()) {
				return rs.next();
			}
		}
	}

	/**
	 * Busca al cirujano con ese nombre de usuario, junto con sus especialidades
	 * Si no es un cirujano devuelve null
	 */
	public Cirujano buscarCirujanoPorUsuario(String usuario) throws SQLException {
		Connection conexion = ConexionBD.getConexion();
		Cirujano cirujano;

		// Primero sus datos personales
		String sql = "SELECT e.* FROM empleado e "
				+ "JOIN cirujano ci ON ci.id_empleado = e.id "
				+ "JOIN credenciales c ON c.id_empleado = e.id "
				+ "WHERE c.usuario = ?";
		try (PreparedStatement ps = conexion.prepareStatement(sql)) {
			ps.setString(1, usuario);
			try (ResultSet rs = ps.executeQuery()) {
				if (!rs.next()) {
					return null;
				}
				cirujano = new Cirujano(rs.getLong("id"), rs.getString("nombre"), rs.getString("apellidos"),
						rs.getString("telefono"), rs.getString("email"), rs.getString("nif_nie"),
						rs.getString("direccion"), new LinkedHashSet<>());
			}
		}

		// Después sus especialidades. Pasamos de id a enum con desdeId()
		try (PreparedStatement ps = conexion.prepareStatement(
				"SELECT id_especialidad FROM cirujano_especialidad WHERE id_cirujano = ? ORDER BY id_especialidad")) {
			ps.setLong(1, cirujano.getId());
			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {
					cirujano.getEspecialidad().add(Especialidad.desdeId(rs.getInt("id_especialidad")));
				}
			}
		}
		return cirujano;
	}
}
