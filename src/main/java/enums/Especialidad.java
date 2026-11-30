/**
* Clase Especialidad.java
*
* @author GUILLERMO MEANA GONZÁLEZ
* @version 1.0
*/

package enums;

public enum Especialidad {
	// Cada especialidad lleva su id y su nombre único, tal y como pide el enunciado.
	// Los ids coinciden con los de la tabla catálogo 'especialidad' de la BD,
	// así que para guardar o leer de la BD basta con usar getId() / desdeId().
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
	 * Devuelve la especialidad con ese id, o null si no existe ninguna.
	 * Útil al leer de la BD o al elegir una opción numérica en un menú.
	 */
	public static Especialidad desdeId(int id) {
		for (Especialidad esp : values()) {
			if (esp.id == id) {
				return esp;
			}
		}
		return null;
	}

	@Override
	public String toString() {
		return nombre;
	}
}
