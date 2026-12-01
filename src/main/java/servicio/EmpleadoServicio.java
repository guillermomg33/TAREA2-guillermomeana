/**
* Clase EmpleadoServicio.java
*
* @author GUILLERMO MEANA GONZÁLEZ
* @version 1.0
*/

package servicio;

import java.sql.Connection;
import java.sql.SQLException;

import dao.ConexionBD;
import dao.CredencialesDAO;
import dao.EmpleadoDAO;
import entidades.Cirujano;
import entidades.Credenciales;
import entidades.Empleado;
import entidades.Enfermeria;
import entidades.Secretariado;
import enums.Perfil;

public class EmpleadoServicio {
	// Alta de empleados (CU2) y ficha del cirujano (CU6)
	private final EmpleadoDAO empleadoDAO = new EmpleadoDAO();
	private final CredencialesDAO credencialesDAO = new CredencialesDAO();

	/**
	 * Valida los datos y registra al empleado con sus credenciales
	 * Si algo no es válido lanza IllegalArgumentException con el motivo, y no se guarda nada
	 */
	public void registrarEmpleado(Empleado empleado, String usuario, String password) throws SQLException {
		// Datos personales
		if (Validador.estaVacio(empleado.getNombre()) || Validador.estaVacio(empleado.getApellidos())
				|| Validador.estaVacio(empleado.getDireccion())) {
			throw new IllegalArgumentException("el nombre, los apellidos y la dirección son obligatorios.");
		}
		if (!Validador.esTelefonoValido(empleado.getTelefono())) {
			throw new IllegalArgumentException("el teléfono debe tener 9 números.");
		}
		if (!Validador.esEmailValido(empleado.getEmail())) {
			throw new IllegalArgumentException("el email no es válido.");
		}
		if (!Validador.esNifNieValido(empleado.getNifNie())) {
			throw new IllegalArgumentException("el NIF/NIE no es válido (ej: 12345678Z o X1234567L).");
		}
		if (empleadoDAO.existeNif(empleado.getNifNie())) {
			throw new IllegalArgumentException("ya hay un empleado con ese NIF/NIE.");
		}

		// Datos de su puesto
		if (empleado instanceof Secretariado secretariado && secretariado.getAniosExperiencia() < 0) {
			throw new IllegalArgumentException("los años de experiencia no pueden ser negativos.");
		}
		if (empleado instanceof Cirujano cirujano && cirujano.getEspecialidad().isEmpty()) {
			throw new IllegalArgumentException("un cirujano tiene que tener al menos una especialidad.");
		}

		// Credenciales: sin vacíos, sin espacios, máximo 30 caracteres y usuario único
		if (usuario.isEmpty() || password.isEmpty() || usuario.contains(" ") || password.contains(" ")) {
			throw new IllegalArgumentException("el usuario y la contraseña no pueden estar vacíos ni tener espacios.");
		}
		if (usuario.length() > 30 || password.length() > 30) {
			throw new IllegalArgumentException("el usuario y la contraseña no pueden tener más de 30 caracteres.");
		}
		if (credencialesDAO.existeUsuario(usuario)) {
			throw new IllegalArgumentException("el nombre de usuario '" + usuario + "' ya existe.");
		}
		empleado.setCredenciales(new Credenciales(usuario, password, perfilDe(empleado)));

		// TRANSACCIÓN: se guarda todo o nada
		// Con autoCommit a false, nada es definitivo hasta hacer commit()
		// Si falla cualquier INSERT, rollback() deshace los anteriores
		Connection conexion = ConexionBD.getConexion();
		conexion.setAutoCommit(false);
		try {
			empleadoDAO.insertar(empleado);
			conexion.commit();
		} catch (SQLException e) {
			conexion.rollback();
			throw e;
		} finally {
			// Dejamos la conexión como estaba para las siguientes consultas
			conexion.setAutoCommit(true);
		}
	}

	/**
	 * Devuelve la ficha del cirujano con ese usuario, o null si no es cirujano
	 */
	public Cirujano verFichaCirujano(String usuario) throws SQLException {
		return empleadoDAO.buscarCirujanoPorUsuario(usuario);
	}

	// Cada tipo de empleado tiene su perfil de acceso
	private Perfil perfilDe(Empleado empleado) {
		if (empleado instanceof Secretariado) {
			return Perfil.SECRETARIADO;
		} else if (empleado instanceof Enfermeria) {
			return Perfil.ENFERMERIA;
		}
		return Perfil.CIRUGIA;
	}
}
