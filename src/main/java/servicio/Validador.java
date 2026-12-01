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
	// Si un dato no es válido lanzan IllegalArgumentException con el motivo
	// Así la vista puede enseñar el mensaje y volver a pedir solo ese dato

	public static boolean estaVacio(String texto) {
		return texto == null || texto.isBlank();
	}

	/**
	 * Comprueba que el texto no esté vacío
	 * El campo va con su artículo ("el nombre") para que el mensaje quede bien
	 */
	public static void comprobarObligatorio(String texto, String campo) {
		if (estaVacio(texto)) {
			throw new IllegalArgumentException(campo + " no puede estar en blanco.");
		}
	}

	/**
	 * Teléfono de 9 números
	 */
	public static void comprobarTelefono(String telefono) {
		if (telefono == null || !telefono.matches("[0-9]{9}")) {
			throw new IllegalArgumentException("el teléfono debe tener 9 números.");
		}
	}

	/**
	 * Algo@algo.algo, sin espacios
	 */
	public static void comprobarEmail(String email) {
		if (email == null || !email.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
			throw new IllegalArgumentException("el email no es válido.");
		}
	}

	/**
	 * NIF: 8 números y una letra (12345678Z)
	 * NIE: X, Y o Z, 7 números y una letra (X1234567L)
	 */
	public static void comprobarNifNie(String nifNie) {
		if (nifNie == null || !nifNie.matches("[0-9XYZ][0-9]{7}[A-Z]")) {
			throw new IllegalArgumentException("el NIF/NIE no es válido (ej: 12345678Z o X1234567L).");
		}
	}
}
