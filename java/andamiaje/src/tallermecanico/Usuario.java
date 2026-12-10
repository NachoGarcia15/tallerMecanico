package tallermecanico;

import java.util.ArrayList;
import java.util.List;

// ++++ COMIENZO DE BLOQUE DE CÓDIGO GENERADO POR IA ++++
/**
 * Superclase abstracta de Cliente y Empleado.
 * Invariantes USE: DniUnico.
 *
 * Nota: el constructor de una clase abstracta NO llama a comprobarInvariantes(),
 * porque se ejecutaría la versión redefinida de la subclase antes de que la
 * subclase haya inicializado sus atributos. Lo hace el constructor de cada
 * clase concreta, al final.
 */
public abstract class Usuario {

	/** Equivalente a Usuario.allInstances() de OCL (para DniUnico). */
	private static final List<Usuario> instancias = new ArrayList<>();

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

	public void setTelefono(String telefono) {
		this.telefono = telefono;
		comprobarInvariantes();
	}

	public String getCorreoElectronico() {
		return this.correoElectronico;
	}

	public void setCorreoElectronico(String correo) {
		this.correoElectronico = correo;
		comprobarInvariantes();
	}

	void comprobarInvariantes() {
		// TODO assert: DniUnico
	}

}
// ++++ FIN DE BLOQUE DE CÓDIGO GENERADO POR IA ++++
