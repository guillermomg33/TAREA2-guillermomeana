/**
* Clase AlergiaServicio.java
*
* @author GUILLERMO MEANA GONZÁLEZ
* @version 1.0
*/

package servicio;

import java.io.IOException;
import java.util.List;

import dao.AlergiaDAO;
import entidades.Alergia;
import entidades.Medicamento;

public class AlergiaServicio {
	// Aquí gestionamos Alergias y Medicamentos
	// Lo hacemos aparte, ya que deben ser tratados con .dat
	private final AlergiaDAO alergiaDAO = new AlergiaDAO();

	public List<Alergia> listarAlergias() throws IOException {
		return alergiaDAO.listar();
	}

	/**
	 * Crea una alergia nueva junto con su medicamento y la guarda
	 * El ID es el siguiente al número de alergias que ya hay guardadas
	 */
	public Alergia crearAlergia(String nombreAlergia, String nombreMedicamento,
			String principioActivo, double dosisMaxima) throws IOException {
		long id = alergiaDAO.contar() + 1;
		Medicamento medicamento = new Medicamento(id, nombreMedicamento, principioActivo, dosisMaxima);
		Alergia alergia = new Alergia(id, nombreAlergia, medicamento);
		alergiaDAO.guardar(alergia);
		return alergia;
	}

	/**
	 * Devuelve la alergia con ese ID, o null si no existe.
	 */
	public Alergia buscarAlergia(long id) throws IOException {
		return alergiaDAO.buscarPorId(id);
	}

	public void guardarAlergia(Alergia alergia) throws IOException {
		alergiaDAO.guardar(alergia);
	}
}
