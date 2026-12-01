/**
* Clase PacienteDAO.java
*
* @author GUILLERMO MEANA GONZÁLEZ
* @version 1.0
*/

package dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import entidades.Historial;
import entidades.Paciente;

public class PacienteDAO {
	// Pacientes y sus historiales (1 - 1)
	// Las alergias del historial no están aquí: van en ficheros (HistorialAlergiaDAO)

	// Todas las consultas de pacientes empiezan igual, así que lo guardamos en una constante
	private static final String SELECT_PACIENTE = "SELECT p.*, h.num_historia, h.descripcion "
			+ "FROM paciente p JOIN historial h ON h.id_paciente = p.id ";

	/**
	 * Inserta el paciente y su historial, y les pone los ids que genera la BD
	 * No hace commit: de la transacción se encarga el servicio
	 */
	public void insertar(Paciente paciente) throws SQLException {
		Connection conexion = ConexionBD.getConexion();

		String sql = "INSERT INTO paciente (nombre, fecha_nac, telefono, email, direccion, nif_nie) "
				+ "VALUES (?, ?, ?, ?, ?, ?)";
		try (PreparedStatement ps = conexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
			rellenarDatos(ps, paciente);
			ps.executeUpdate();
			try (ResultSet claves = ps.getGeneratedKeys()) {
				claves.next();
				paciente.setId(claves.getLong(1));
			}
		}

		// El historial necesita el id del paciente que acabamos de crear
		Historial historial = paciente.getHistorial();
		try (PreparedStatement ps = conexion.prepareStatement(
				"INSERT INTO historial (descripcion, id_paciente) VALUES (?, ?)", Statement.RETURN_GENERATED_KEYS)) {
			ps.setString(1, historial.getDescripcion());
			ps.setLong(2, paciente.getId());
			ps.executeUpdate();
			try (ResultSet claves = ps.getGeneratedKeys()) {
				claves.next();
				historial.setNumHistoria(claves.getLong(1));
			}
		}
	}

	/**
	 * Actualiza los datos del paciente y la descripción de su historial
	 * No hace commit: de la transacción se encarga el servicio
	 */
	public void actualizar(Paciente paciente) throws SQLException {
		Connection conexion = ConexionBD.getConexion();

		String sql = "UPDATE paciente SET nombre = ?, fecha_nac = ?, telefono = ?, email = ?, "
				+ "direccion = ?, nif_nie = ? WHERE id = ?";
		try (PreparedStatement ps = conexion.prepareStatement(sql)) {
			rellenarDatos(ps, paciente);
			ps.setLong(7, paciente.getId());
			ps.executeUpdate();
		}

		try (PreparedStatement ps = conexion.prepareStatement(
				"UPDATE historial SET descripcion = ? WHERE num_historia = ?")) {
			ps.setString(1, paciente.getHistorial().getDescripcion());
			ps.setLong(2, paciente.getHistorial().getNumHistoria());
			ps.executeUpdate();
		}
	}

	/**
	 * Devuelve el paciente con ese id y su historial (todavía sin alergias)
	 * Si no existe devuelve null
	 */
	public Paciente buscarPorId(long id) throws SQLException {
		try (PreparedStatement ps = ConexionBD.getConexion().prepareStatement(SELECT_PACIENTE + "WHERE p.id = ?")) {
			ps.setLong(1, id);
			try (ResultSet rs = ps.executeQuery()) {
				return rs.next() ? leerPaciente(rs) : null;
			}
		}
	}

	/**
	 * Busca pacientes filtrando solo por los campos que no estén vacíos
	 * Busca coincidencias parciales: "gar" encuentra a "García"
	 */
	public List<Paciente> buscar(String nombre, String telefono, String email, String nifNie) throws SQLException {
		// "WHERE 1 = 1" siempre se cumple, y así cada filtro se puede añadir con "AND ..."
		// sin preocuparnos de si es el primero o no
		StringBuilder sql = new StringBuilder(SELECT_PACIENTE + "WHERE 1 = 1");
		List<String> valores = new ArrayList<>();
		agregarFiltro(sql, valores, "p.nombre", nombre);
		agregarFiltro(sql, valores, "p.telefono", telefono);
		agregarFiltro(sql, valores, "p.email", email);
		agregarFiltro(sql, valores, "p.nif_nie", nifNie);
		sql.append(" ORDER BY p.nombre");

		List<Paciente> pacientes = new ArrayList<>();
		try (PreparedStatement ps = ConexionBD.getConexion().prepareStatement(sql.toString())) {
			// Un '?' por cada filtro añadido. El % de LIKE significa "cualquier texto"
			for (int i = 0; i < valores.size(); i++) {
				ps.setString(i + 1, "%" + valores.get(i) + "%");
			}
			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {
					pacientes.add(leerPaciente(rs));
				}
			}
		}
		return pacientes;
	}

	/**
	 * Devuelve true si otro paciente (distinto de idExcluido) ya tiene ese NIF/NIE
	 * Al crear un paciente nuevo, idExcluido es 0
	 */
	public boolean existeNif(String nifNie, long idExcluido) throws SQLException {
		try (PreparedStatement ps = ConexionBD.getConexion().prepareStatement(
				"SELECT 1 FROM paciente WHERE nif_nie = ? AND id <> ?")) {
			ps.setString(1, nifNie);
			ps.setLong(2, idExcluido);
			try (ResultSet rs = ps.executeQuery()) {
				return rs.next();
			}
		}
	}

	private void agregarFiltro(StringBuilder sql, List<String> valores, String columna, String valor) {
		if (valor != null && !valor.isBlank()) {
			sql.append(" AND ").append(columna).append(" LIKE ?");
			valores.add(valor.trim());
		}
	}

	// INSERT y UPDATE usan los mismos 6 primeros parámetros, en el mismo orden
	private void rellenarDatos(PreparedStatement ps, Paciente paciente) throws SQLException {
		ps.setString(1, paciente.getNombre());
		ps.setDate(2, Date.valueOf(paciente.getFechaNac()));
		ps.setString(3, paciente.getTelefono());
		ps.setString(4, paciente.getEmail());
		ps.setString(5, paciente.getDireccion());
		ps.setString(6, paciente.getNifNie());
	}

	private Paciente leerPaciente(ResultSet rs) throws SQLException {
		Historial historial = new Historial(rs.getLong("num_historia"), rs.getString("descripcion"));
		return new Paciente(rs.getLong("id"), rs.getString("nombre"), rs.getDate("fecha_nac").toLocalDate(),
				rs.getString("telefono"), rs.getString("email"), rs.getString("direccion"),
				rs.getString("nif_nie"), historial);
	}
}
