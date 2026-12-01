/**
* Clase Especialidad.java
*
* @author GUILLERMO MEANA GONZÁLEZ
* @version 1.0
*/

package enums;

public enum Especialidad {
	// Cada especialidad lleva el nombre y un id
	// Al poner un id a cada uno podemos usarlo rápidamente en la BD,
	// por ejemplo con getId()
	ODONTOLOGIA(1, "Odontología"),
	FISIOTERAPIA(2, "Fisioterapia"),
	GINECOLOGIA(3, "Ginecología"),
	CIRUGIA_PLASTICA(4, "Cirugía plástica"),
	DIGESTIVO(5, "Digestivo"),
	CIRUGIA_PEDIATRICA(6, "Cirugía pediátrica"),
	RADIOLOGIA(7, "Radiología"),
	GERIATRIA(8, "Geriatría");

	private final int id;
	private final String nombre;

	Especialidad(int id, String nombre) {
		this.id = id;
		this.nombre = nombre;
	}

	public int getId() {
		return id;
	}

	public String getNombre() {
		return nombre;
	}

	/**
	 * Devuelve la especialidad con ese id, o null si no existe ninguna
	 * Nos sirve al leer de la BD y al elegir una opción en un menú
	 */
	public static Especialidad desdeId(int id) {
		for (Especialidad esp : values()) {
			if (esp.id == id) {
				return esp;
			}
		}
		return null;
	}

	// Así al imprimir una especialidad sale "Cirugía plástica" y no "CIRUGIA_PLASTICA"
	@Override
	public String toString() {
		return nombre;
	}
}
