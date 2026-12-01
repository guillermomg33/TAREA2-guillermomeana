/**
* Clase Validador.java
*
* @author GUILLERMO MEANA GONZÁLEZ
* @version 1.0
*/

package servicio;

public class Validador {
	// Comprobaciones de formato que usan varios servicios
	// Las juntamos aquí para no repetirlas en cada uno

	public static boolean estaVacio(String texto) {
		return texto == null || texto.isBlank();
	}

	/**
	 * NIF: 8 números y una letra (12345678Z)
	 * NIE: X, Y o Z, 7 números y una letra (X1234567L)
	 */
	public static boolean esNifNieValido(String nifNie) {
		return nifNie != null && nifNie.matches("[0-9XYZ][0-9]{7}[A-Z]");
	}

	/**
	 * Teléfono de 9 números
	 */
	public static boolean esTelefonoValido(String telefono) {
		return telefono != null && telefono.matches("[0-9]{9}");
	}

	/**
	 * Algo@algo.algo, sin espacios
	 */
	public static boolean esEmailValido(String email) {
		return email != null && email.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+");
	}
}
