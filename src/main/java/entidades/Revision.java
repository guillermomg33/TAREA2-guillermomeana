/**
* Clase Revision.java
*
* @author GUILLERMO MEANA GONZÁLEZ
* @version 1.0
*/

package entidades;

import java.time.LocalDateTime;

public class Revision extends Cita {
	// Extiende de Cita, así que hereda id, fechaHora, anotacion y enfermero
	// No tiene atributos propios, solo sirve para diferenciarla de Intervencion

	public Revision(long id, LocalDateTime fechaHora, String anotacion, Enfermeria enfermero) {
		super(id, fechaHora, anotacion, enfermero);
	}
}
