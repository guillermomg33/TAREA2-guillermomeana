/**
* Clase Alergia.java
*
* @author GUILLERMO MEANA GONZÁLEZ
* @version 1.0
*/

package entidades;

import java.io.Serializable;

public class Alergia implements Serializable {
	// Versión de la clase para la serialización
	// Si no la ponemos, Java la calcula sola y cambia con cualquier cambio en la clase,
	// y entonces los .dat que ya teníamos dejarían de poder leerse
	private static final long serialVersionUID = 1L;

	private Long id;
	private String nombre;
	
	// Relación Alergia - Medicamento (1 - 1)
	// Una alergia tiene un medicamento, y un medicamento es de una sola alergia
	// Codificamos el '1' con una variable
	private Medicamento medicamento;

	public Alergia(long id, String nombre, Medicamento medicamento) {
		this.id = id;
		this.nombre = nombre;
		this.medicamento = medicamento;
	}

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public String getNombre() {
		return nombre;
	}

	public void setNombre(String nombre) {
		this.nombre = nombre;
	}

	public Medicamento getMedicamento() {
		return medicamento;
	}

	public void setMedicamento(Medicamento medicamento) {
		this.medicamento = medicamento;
	}

	// Dos alergias son la misma si tienen el mismo id
	// Lo necesitamos para que un Set<Alergia> no guarde la misma alergia dos veces
	@Override
	public boolean equals(Object otro) {
		return otro instanceof Alergia alergia && alergia.getId() == getId();
	}

	@Override
	public int hashCode() {
		return Long.hashCode(getId());
	}

	@Override
	public String toString() {
		return "Alergia" + "\n" +
				"ID: " + id + "\n" +
				"Nombre: " + nombre + "\n" +
				"Medicamento asociado:" + "\n" +
				"-ID: " + medicamento.getId() + "\n" +
				"-Nombre: " + medicamento.getNombre() + "\n" +
				"-Principio activo: " + medicamento.getPrincipioActivo() + "\n" +
				"-Dosis máxima (en mg) " + medicamento.getDosisMax();
	}
}
