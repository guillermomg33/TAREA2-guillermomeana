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
		// La vista ya comprueba cada dato al pedirlo, pero lo volvemos a comprobar todo aquí
		// El servicio no puede fiarse de quien le llame: es el último filtro antes de la BD
		Validador.comprobarObligatorio(empleado.getNombre(), "el nombre");
		Validador.comprobarObligatorio(empleado.getApellidos(), "los apellidos");
		Validador.comprobarTelefono(empleado.getTelefono());
		Validador.comprobarEmail(empleado.getEmail());
		comprobarNif(empleado.getNifNie());
		Validador.comprobarObligatorio(empleado.getDireccion(), "la dirección");

		// Datos de su puesto
		if (empleado instanceof Secretariado secretariado && secretariado.getAniosExperiencia() < 0) {
			throw new IllegalArgumentException("los años de experiencia no pueden ser negativos.");
		}
		if (empleado instanceof Cirujano cirujano && cirujano.getEspecialidad().isEmpty()) {
			throw new IllegalArgumentException("un cirujano tiene que tener al menos una especialidad.");
		}

		comprobarUsuario(usuario);
		comprobarPassword(password);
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
	 * Formato correcto y que no lo tenga ya otro empleado
	 */
	public void comprobarNif(String nifNie) throws SQLException {
		Validador.comprobarNifNie(nifNie);
		if (empleadoDAO.existeNif(nifNie)) {
			throw new IllegalArgumentException("ya hay un empleado con ese NIF/NIE.");
		}
	}

	public void comprobarUsuario(String usuario) throws SQLException {
		comprobarCredencial(usuario, "el usuario");
		if (credencialesDAO.existeUsuario(usuario)) {
			throw new IllegalArgumentException("el nombre de usuario '" + usuario + "' ya existe.");
		}
	}

	public void comprobarPassword(String password) {
		comprobarCredencial(password, "la contraseña");
	}

	/**
	 * Devuelve la ficha del cirujano con ese usuario, o null si no es cirujano
	 */
	public Cirujano verFichaCirujano(String usuario) throws SQLException {
		return empleadoDAO.buscarCirujanoPorUsuario(usuario);
	}

	// Usuario y contraseña: sin espacios y como mucho 30 caracteres (lo que cabe en la BD)
	private void comprobarCredencial(String texto, String campo) {
		if (Validador.estaVacio(texto) || texto.contains(" ")) {
			throw new IllegalArgumentException(campo + " no puede estar en blanco ni tener espacios.");
		}
		if (texto.length() > 30) {
			throw new IllegalArgumentException(campo + " no puede tener más de 30 caracteres.");
		}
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
