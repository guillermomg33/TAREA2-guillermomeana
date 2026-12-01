/**
* Clase PacienteServicio.java
*
* @author GUILLERMO MEANA GONZÁLEZ
* @version 1.0
*/

package servicio;

import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

import dao.AlergiaDAO;
import dao.ConexionBD;
import dao.HistorialAlergiaDAO;
import dao.PacienteDAO;
import entidades.Alergia;
import entidades.Historial;
import entidades.Paciente;

public class PacienteServicio {
	// Crear, modificar y buscar pacientes (CU4)
	// El paciente y su historial van a la BD, y las alergias del historial a ficheros
	private final PacienteDAO pacienteDAO = new PacienteDAO();
	private final HistorialAlergiaDAO historialAlergiaDAO = new HistorialAlergiaDAO();
	private final AlergiaDAO alergiaDAO = new AlergiaDAO();

	public void crearPaciente(Paciente paciente) throws SQLException, IOException {
		// Un paciente nuevo no tiene id todavía, así que no hay que excluir a nadie (0)
		validar(paciente, 0);
		guardar(paciente, true);
	}

	public void modificarPaciente(Paciente paciente) throws SQLException, IOException {
		// Al comprobar el NIF excluimos al propio paciente, que ya lo tiene
		validar(paciente, paciente.getId());
		guardar(paciente, false);
	}

	/**
	 * Devuelve el paciente con ese id, con su historial y sus alergias
	 * Si no existe devuelve null
	 */
	public Paciente buscarPaciente(long id) throws SQLException, IOException {
		Paciente paciente = pacienteDAO.buscarPorId(id);
		if (paciente != null) {
			cargarAlergias(paciente.getHistorial());
		}
		return paciente;
	}

	/**
	 * Busca pacientes por los campos rellenados (si todos están vacíos, devuelve todos)
	 */
	public List<Paciente> buscarPacientes(String nombre, String telefono, String email, String nifNie)
			throws SQLException, IOException {
		List<Paciente> pacientes = pacienteDAO.buscar(nombre, telefono, email, nifNie);
		for (Paciente paciente : pacientes) {
			cargarAlergias(paciente.getHistorial());
		}
		return pacientes;
	}

	private void validar(Paciente paciente, long idExcluido) throws SQLException {
		if (Validador.estaVacio(paciente.getNombre())) {
			throw new IllegalArgumentException("el nombre es obligatorio.");
		}
		if (paciente.getFechaNac().isAfter(LocalDate.now())) {
			throw new IllegalArgumentException("la fecha de nacimiento no puede ser futura.");
		}
		if (!Validador.esTelefonoValido(paciente.getTelefono())) {
			throw new IllegalArgumentException("el teléfono debe tener 9 números.");
		}
		// El email es opcional, pero si lo han escrito tiene que ser válido
		if (!Validador.estaVacio(paciente.getEmail()) && !Validador.esEmailValido(paciente.getEmail())) {
			throw new IllegalArgumentException("el email no es válido.");
		}
		if (!Validador.esNifNieValido(paciente.getNifNie())) {
			throw new IllegalArgumentException("el NIF/NIE no es válido (ej: 12345678Z o X1234567L).");
		}
		if (pacienteDAO.existeNif(paciente.getNifNie(), idExcluido)) {
			throw new IllegalArgumentException("ya hay un paciente con ese NIF/NIE.");
		}
	}

	/**
	 * Guarda el paciente en la BD y sus alergias en su fichero
	 * Hacemos commit solo cuando las dos cosas han ido bien
	 * Así nunca queda un paciente en la BD sin su fichero de alergias
	 */
	private void guardar(Paciente paciente, boolean esNuevo) throws SQLException, IOException {
		Connection conexion = ConexionBD.getConexion();
		conexion.setAutoCommit(false);
		try {
			if (esNuevo) {
				pacienteDAO.insertar(paciente);
			} else {
				pacienteDAO.actualizar(paciente);
			}
			historialAlergiaDAO.guardar(paciente.getHistorial());
			conexion.commit();
		} catch (SQLException | IOException e) {
			conexion.rollback();
			throw e;
		} finally {
			conexion.setAutoCommit(true);
		}
	}

	// Lee del fichero los ids de las alergias y carga cada alergia desde su .dat
	private void cargarAlergias(Historial historial) throws IOException {
		for (long idAlergia : historialAlergiaDAO.leer(historial.getNumHistoria())) {
			Alergia alergia = alergiaDAO.buscarPorId(idAlergia);
			// Si el fichero de esa alergia ya no existe, simplemente no se muestra
			if (alergia != null) {
				historial.getListaAlergias().add(alergia);
			}
		}
	}
}
