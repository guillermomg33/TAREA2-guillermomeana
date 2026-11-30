/**
* Clase Credenciales.java
*
* @author GUILLERMO MEANA GONZÁLEZ
* @version 1.0
*/

package entidades;

import enums.Perfil;

public class Credenciales {
	// Credenciales de acceso de un empleado (tabla 'credenciales' en la BD).
	// Relación Empleado - Credenciales (1 - 1): cada empleado tiene unas únicas credenciales.
	// El perfil se guarda aquí para que el login sepa directamente qué Sesion crear.
	// El Admin NO tiene Credenciales en la BD: las suyas están en application.properties.
	private String usuario;
	private String password;
	private Perfil perfil;

	public Credenciales() {}

	public Credenciales(String usuario, String password, Perfil perfil) {
		this.usuario = usuario;
		this.password = password;
		this.perfil = perfil;
	}

	public String getUsuario() {
		return usuario;
	}

	public void setUsuario(String usuario) {
		this.usuario = usuario;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public Perfil getPerfil() {
		return perfil;
	}

	public void setPerfil(Perfil perfil) {
		this.perfil = perfil;
	}

	@Override
	public String toString() {
		// No mostramos la contraseña a propósito
		return "Usuario: " + usuario + " (" + perfil + ")";
	}
}
