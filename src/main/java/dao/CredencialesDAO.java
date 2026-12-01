/**
* Clase CredencialesDAO.java
*
* @author GUILLERMO MEANA GONZÁLEZ
* @version 1.0
*/

package dao;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

import entidades.Credenciales;
import entidades.Empleado;
import entidades.Sesion;
import enums.Perfil;

public class CredencialesDAO {
	// De momento las credenciales siguen en credenciales.txt, como en la Tarea 1
	// Formato de cada línea: usuario|contraseña|nombre apellidos|rol
	private static final Path RUTA_CREDENCIALES = Path.of("credenciales.txt");

	/**
	 * Busca el usuario y la contraseña en el fichero.
	 * Devuelve la Sesion de ese usuario si coinciden, o null si no hay ninguno.
	 */
	public Sesion buscar(String usuario, String password) throws IOException {
		try (BufferedReader br = Files.newBufferedReader(RUTA_CREDENCIALES)) {
			String linea;
			while ((linea = br.readLine()) != null) {
				String[] campos = linea.split("\\|");
				if (campos.length == 4 && campos[0].equals(usuario) && campos[1].equals(password)) {
					if (campos[3].equals("secretariado")) {
						return new Sesion(usuario, campos[2], Perfil.SECRETARIADO);
					} else if (campos[3].equals("enfermeria")) {
						return new Sesion(usuario, campos[2], Perfil.ENFERMERIA);
					}
				}
			}
		}
		return null;
	}

	/**
	 * Añade al final del fichero las credenciales del empleado.
	 */
	public void guardar(Empleado empleado) throws IOException {
		Credenciales credenciales = empleado.getCredenciales();
		String rol = (credenciales.getPerfil() == Perfil.SECRETARIADO) ? "secretariado" : "enfermeria";
		String linea = "\n" + credenciales.getUsuario() + "|" + credenciales.getPassword() + "|"
				+ empleado.getNombre() + " " + empleado.getApellidos() + "|" + rol;
		Files.writeString(RUTA_CREDENCIALES, linea, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
	}
}
