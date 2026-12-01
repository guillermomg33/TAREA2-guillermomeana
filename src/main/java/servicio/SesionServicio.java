/**
* Clase SesionServicio.java
*
* @author GUILLERMO MEANA GONZÁLEZ
* @version 1.0
*/

package servicio;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.Properties;

import dao.CredencialesDAO;
import entidades.Sesion;
import enums.Perfil;

public class SesionServicio {
	// Login, logout y las propiedades
	private final CredencialesDAO credencialesDAO = new CredencialesDAO();
	private final Properties propiedades = new Properties();
	private Sesion sesionActual = new Sesion("", "", Perfil.INVITADO);

	public SesionServicio() {
		cargarPropiedades();
	}

	/**
	 * Comprueba el usuario y la contraseña e inicia la sesión
	 * Devuelve true si son correctos y false si no
	 */
	public boolean login(String usuario, String password) throws SQLException {
		// Un usuario autenticado no puede volver a hacer login sin cerrar antes su sesión
		if (sesionActual.getPerfil() != Perfil.INVITADO) {
			throw new IllegalStateException("ya hay una sesión iniciada, ciérrela antes de volver a entrar.");
		}
		if (usuario.isEmpty() || password.isEmpty()) {
			throw new IllegalArgumentException("no ha escrito el usuario o la contraseña, inténtelo de nuevo.");
		}

		// Primero el Admin, cuyas credenciales están en application.properties
		if (usuario.equals(propiedades.getProperty("user-admin"))
				&& password.equals(propiedades.getProperty("pass-admin"))) {
			sesionActual = new Sesion(usuario, "Administrador", Perfil.ADMIN);
			return true;
		}

		// Si no es el Admin, buscamos sus credenciales en la BD
		Sesion sesion = credencialesDAO.buscar(usuario, password);
		if (sesion == null) {
			return false;
		}
		sesionActual = sesion;
		return true;
	}

	/**
	 * Cierra la sesión y el usuario vuelve a ser Invitado
	 */
	public void logout() {
		sesionActual = new Sesion("", "", Perfil.INVITADO);
	}

	public Sesion getSesionActual() {
		return sesionActual;
	}

	private void cargarPropiedades() {
		// application.properties está en src/main/resources
		// Lo podemos leer directamente del classpath
		try (InputStream is = getClass().getClassLoader().getResourceAsStream("application.properties")) {
			if (is == null) {
				System.out.println("Error: no se encontró application.properties.");
				return;
			}
			propiedades.load(new InputStreamReader(is, StandardCharsets.UTF_8));
		} catch (IOException e) {
			System.out.println("Error al cargar application.properties: " + e.getMessage());
		}
	}
}
