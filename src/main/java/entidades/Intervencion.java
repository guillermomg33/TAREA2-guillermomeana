/**
* Clase Intervencion.java
*
* @author GUILLERMO MEANA GONZÁLEZ
* @version 1.0
*/

package entidades;

import java.time.LocalDateTime;
import java.util.LinkedHashSet;
import java.util.Set;

public class Intervencion extends Cita {
	// Hereda de Cita igual que Revision, pero añade la duración y los cirujanos
	private int duracionMinutos;

	// Relación Intervencion - Cirujano (n - m)
	// En una intervención participan entre 1 y 2 cirujanos/as.
	// Ese mínimo y máximo se valida en la capa de servicio, no aquí.
	private Set<Cirujano> cirujanos;

	public Intervencion(long id, LocalDateTime fechaHora, int duracionMinutos, String anotacion, Enfermeria enfermero) {
		super(id, fechaHora, anotacion, enfermero);
		this.duracionMinutos = duracionMinutos;
		this.cirujanos = new LinkedHashSet<>();
	}

	public int getDuracionMinutos() {
		return duracionMinutos;
	}

	public void setDuracionMinutos(int duracionMinutos) {
		this.duracionMinutos = duracionMinutos;
	}

	public Set<Cirujano> getCirujanos() {
		return cirujanos;
	}

	public void setCirujanos(Set<Cirujano> cirujanos) {
		this.cirujanos = cirujanos;
	}
	
	
}
