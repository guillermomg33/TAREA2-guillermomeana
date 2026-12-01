/**
* Clase EmpleadoServicio.java
*
* @author GUILLERMO MEANA GONZÁLEZ
* @version 1.0
*/

package servicio;

import java.io.IOException;

import dao.CredencialesDAO;
import entidades.Credenciales;
import entidades.Empleado;
import entidades.Secretariado;
import enums.Perfil;

public class EmpleadoServicio {
	// CU2: Gestionar el personal de la clínica
	private final CredencialesDAO credencialesDAO = new CredencialesDAO();

	/**
	 * Registra un nuevo empleado con sus credenciales de acceso.
	 */
	public void registrarEmpleado(Empleado empleado, String usuario, String password) throws IOException {
		if (usuario.isEmpty() || password.isEmpty()) {
			throw new IllegalArgumentException("alguno de los parámetros está en blanco.");
		}

		// De momento cirujanos y enfermería comparten el rol de enfermería, como en la Tarea 1
		Perfil perfil = (empleado instanceof Secretariado) ? Perfil.SECRETARIADO : Perfil.ENFERMERIA;
		empleado.setCredenciales(new Credenciales(usuario, password, perfil));
		credencialesDAO.guardar(empleado);
	}
}
