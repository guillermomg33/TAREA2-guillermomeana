/**
* Clase Historial.java
*
* @author GUILLERMO MEANA GONZÁLEZ
* @version 1.0
*/

package entidades;

import java.util.LinkedHashSet;
import java.util.Set;

public class Historial {
	private Long numHistoria;
	private String descripcion;

	// Relación Historial - Alergias (n - m)
	// Un historial puede tener 0, 1 o muchas alergias
	// Y una misma alergia (es un catálogo) puede estar en muchos historiales
	// OJO: el historial se guarda en la BD, pero las alergias no: van en ficheros .dat
	// Qué alergias tiene cada historial también va en fichero (historiales/historial_<num>.dat)
	private Set<Alergia> listaAlergias;

	public Historial(long numHistoria, String descripcion) {
		this.numHistoria = numHistoria;
		this.descripcion = descripcion;
		this.listaAlergias = new LinkedHashSet<>();
	}

	public long getNumHistoria() {
		return numHistoria;
	}

	public void setNumHistoria(long numHistoria) {
		this.numHistoria = numHistoria;
	}

	public String getDescripcion() {
		return descripcion;
	}

	public void setDescripcion(String descripcion) {
		this.descripcion = descripcion;
	}

	public Set<Alergia> getListaAlergias() {
		return listaAlergias;
	}

	public void setListaAlergias(Set<Alergia> listaAlergias) {
		this.listaAlergias = listaAlergias;
	}
}
