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
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

import entidades.Alergia;

public class AlergiaDAO {
	// Las alergias (con su medicamento dentro) se serializan en ficheros .dat, nunca en la BD
	// Cada alergia va en su propio fichero: alergias/Alergia_<id>.dat
	private static final Path RUTA_ALERGIAS = Path.of("alergias");

	/**
	 * Devuelve todas las alergias guardadas, ordenadas por id
	 */
	public List<Alergia> listar() throws IOException {
		Files.createDirectories(RUTA_ALERGIAS);
		List<Alergia> alergias = new ArrayList<>();
		try (Stream<Path> ficheros = Files.list(RUTA_ALERGIAS)) {
			for (Path fichero : ficheros.toList()) {
				// Solo leemos los .dat, por si hay otros ficheros en la carpeta
				if (fichero.toString().endsWith(".dat")) {
					alergias.add(leer(fichero));
				}
			}
		}
		alergias.sort(Comparator.comparingLong(Alergia::getId));
		return alergias;
	}

	/**
	 * Devuelve la alergia con ese id, o null si no existe
	 */
	public Alergia buscarPorId(long id) throws IOException {
		Path fichero = fichero(id);
		return Files.exists(fichero) ? leer(fichero) : null;
	}

	/**
	 * Guarda la alergia en su fichero (si ya existía, lo sobrescribe)
	 */
	public void guardar(Alergia alergia) throws IOException {
		Files.createDirectories(RUTA_ALERGIAS);
		try (ObjectOutputStream oos = new ObjectOutputStream(Files.newOutputStream(fichero(alergia.getId())))) {
			oos.writeObject(alergia);
		}
	}

	/**
	 * Devuelve el id para una alergia nueva: el mayor que haya + 1
	 * Así no se repite aunque se haya borrado algún fichero
	 */
	public long siguienteId() throws IOException {
		long mayor = 0;
		for (Alergia alergia : listar()) {
			mayor = Math.max(mayor, alergia.getId());
		}
		return mayor + 1;
	}

	private Path fichero(long id) {
		return RUTA_ALERGIAS.resolve("Alergia_" + id + ".dat");
	}

	private Alergia leer(Path fichero) throws IOException {
		try (ObjectInputStream ois = new ObjectInputStream(Files.newInputStream(fichero))) {
			return (Alergia) ois.readObject();
		} catch (ClassNotFoundException e) {
			// Pasamos el error a IOException para que quien nos llame solo tenga que capturar una
			throw new IOException("El fichero " + fichero + " no contiene una alergia válida.");
		}
	}
}
