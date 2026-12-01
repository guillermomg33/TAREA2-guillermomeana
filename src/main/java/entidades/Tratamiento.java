/**
* Clase Tratamiento.java
*
* @author GUILLERMO MEANA GONZÁLEZ
* @version 1.0
*/

package entidades;

import java.time.LocalDate;
import java.util.LinkedHashSet;
import java.util.Set;

public class Tratamiento {
	private Long id;
	private String nombre;
	private LocalDate fechaini;
	private boolean consentimiento;

	// Relación Paciente - Tratamiento (1 - n), composición
	// Los tratamientos son de un solo paciente: si se borra el paciente, se borran sus tratamientos
	// Carga ligera: guardamos solo el id del paciente, que es lo mínimo para asociarlos
	// (con carga pesada guardaríamos el objeto Paciente entero, pero aquí no nos hace falta)
	private Long idpaciente;

	// Relación Tratamiento - Cita (1 - n), composición
	// Un tratamiento puede tener muchas citas
	private Set<Cita> listaCitas;

	public Tratamiento(Long id, String nombre, LocalDate fechaini, boolean consentimiento, Long idpaciente) {
		this.id = id;
		this.nombre = nombre;
		this.fechaini = fechaini;
		this.consentimiento = consentimiento;
		this.idpaciente = idpaciente;
		this.listaCitas = new LinkedHashSet<>();
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getNombre() {
		return nombre;
	}

	public void setNombre(String nombre) {
		this.nombre = nombre;
	}

	public LocalDate getFechaini() {
		return fechaini;
	}

	public void setFechaini(LocalDate fechaini) {
		this.fechaini = fechaini;
	}

	public boolean isConsentimiento() {
		return consentimiento;
	}

	public void setConsentimiento(boolean consentimiento) {
		this.consentimiento = consentimiento;
	}

	public Long getIdpaciente() {
		return idpaciente;
	}

	public void setIdpaciente(Long idpaciente) {
		this.idpaciente = idpaciente;
	}

	public Set<Cita> getListaCitas() {
		return listaCitas;
	}

	public void setListaCitas(Set<Cita> listaCitas) {
		this.listaCitas = listaCitas;
	}
}
