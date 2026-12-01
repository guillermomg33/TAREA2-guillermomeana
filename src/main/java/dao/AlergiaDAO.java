/**
* Clase AlergiaDAO.java
*
* @author GUILLERMO MEANA GONZÁLEZ
* @version 1.0
*/

package dao;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import entidades.Alergia;

public class AlergiaDAO {
	// Las alergias (con su medicamento) se serializan en ficheros, nunca en la BD
	// Cada alergia va en su propio fichero: alergias/Alergia_<id>
	private static final Path RUTA_ALERGIAS = Path.of("alergias");

	/**
	 * Devuelve todas las alergias guardadas.
	 */
	public List<Alergia> listar() throws IOException {
		List<Alergia> alergias = new ArrayList<>();
		try (Stream<Path> ficheros = Files.list(RUTA_ALERGIAS)) {
			for (Path fichero : ficheros.toList()) {
				alergias.add(leer(fichero));
			}
		}
		return alergias;
	}

	/**
	 * Devuelve la alergia con ese id, o null si no existe.
	 */
	public Alergia buscarPorId(long id) throws IOException {
		Path fichero = RUTA_ALERGIAS.resolve("Alergia_" + id);
		if (!Files.exists(fichero)) {
			return null;
		}
		return leer(fichero);
	}

	/**
	 * Guarda la alergia en su fichero. Si ya existía, lo sobrescribe.
	 */
	public void guardar(Alergia alergia) throws IOException {
		Path fichero = RUTA_ALERGIAS.resolve("Alergia_" + alergia.getId());
		try (ObjectOutputStream oos = new ObjectOutputStream(Files.newOutputStream(fichero))) {
			oos.writeObject(alergia);
		}
	}

	/**
	 * Devuelve cuántas alergias hay guardadas.
	 */
	public long contar() throws IOException {
		try (Stream<Path> ficheros = Files.list(RUTA_ALERGIAS)) {
			return ficheros.count();
		}
	}

	private Alergia leer(Path fichero) throws IOException {
		try (ObjectInputStream ois = new ObjectInputStream(Files.newInputStream(fichero))) {
			return (Alergia) ois.readObject();
		} catch (ClassNotFoundException e) {
			throw new IOException("El fichero " + fichero + " no contiene una alergia válida.");
		}
	}
}
