/**
* Clase Empleado.java
*
* @author GUILLERMO MEANA GONZÁLEZ
* @version 1.0
*/

package entidades;

public abstract class Empleado {
	// Es abstracta, tiene que especificarse
	// Pueden ser Secretariado, Enfermeria o Cirujano,
	// pero no Empleado como tal
	private Long id;
	private String nombre;
	private String apellidos;
	private String telefono;
	private String email;
	private String nifNie;
	private String direccion;

	// Relación Empleado - Credenciales (1 - 1)
	// Se asignan después de crear el empleado, al registrarlo en el sistema
	private Credenciales credenciales;
	
	public Empleado() {
		
	}
	
	public Empleado(Long id, String nombre, String apellidos, String telefono,
			String email, String nifNie, String direccion) {
		this.id = id;
		this.nombre = nombre;
		this.apellidos = apellidos;
		this.telefono = telefono;
		this.email = email;
		this.nifNie = nifNie;
		this.direccion = direccion;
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

	public String getApellidos() {
		return apellidos;
	}

	public void setApellidos(String apellidos) {
		this.apellidos = apellidos;
	}

	public String getTelefono() {
		return telefono;
	}

	public void setTelefono(String telefono) {
		this.telefono = telefono;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getNifNie() {
		return nifNie;
	}

	public void setNifNie(String nifNie) {
		this.nifNie = nifNie;
	}

	public String getDireccion() {
		return direccion;
	}

	public void setDireccion(String direccion) {
		this.direccion = direccion;
	}

	public Credenciales getCredenciales() {
		return credenciales;
	}

	public void setCredenciales(Credenciales credenciales) {
		this.credenciales = credenciales;
	}
}
