package tallermecanico;

import java.util.ArrayList;
import java.util.List;

public abstract class Usuario {

	private static final List<Usuario> instancias = new ArrayList<>(); // Usuario.allInstances()

	private final String dni;
	private String nombre;
	private String apellidos;
	private String telefono;
	private String correoElectronico;

	protected Usuario(String dni, String nombre, String apellidos, String telefono, String correoElectronico) {
		this.dni = dni;
		this.nombre = nombre;
		this.apellidos = apellidos;
		this.telefono = telefono;
		this.correoElectronico = correoElectronico;
		instancias.add(this);

		// //// COMIENZO DE BLOQUE DE CÓDIGO DE IA MODIFICADO ////
		//(3) DniUnico
		assert instancias.stream().map(Usuario::getDni).distinct().count() == instancias.size()
				: "(3) El DNI debe ser único para cada usuario";
		// //// FIN DE BLOQUE DE CÓDIGO DE IA MODIFICADO ////
	}

	public String getDni() {
		return this.dni;
	}

	public String getNombre() {
		return this.nombre;
	}

	public String getApellidos() {
		return this.apellidos;
	}

	public String getTelefono() {
		return this.telefono;
	}

	protected void setTelefono(String telefono) {
		this.telefono = telefono;
	}

	public String getCorreoElectronico() {
		return this.correoElectronico;
	}

	protected void setCorreoElectronico(String correo) {
		this.correoElectronico = correo;
	}

}
