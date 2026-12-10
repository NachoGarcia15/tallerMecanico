public abstract class Usuario {

	private String dni;
	private String nombre;
	private String apellidos;
	private String telefono;
	private String correoElectronico;

	public String getDni() {
		return this.dni;
	}

	public String getNombre() {
		return this.nombre;
	}

	/**
	 * 
	 * @param telefono
	 */
	public void setTelefono(String telefono) {
		this.telefono = telefono;
	}

	/**
	 * 
	 * @param correo
	 */
	public void setCorreoElectronico(String correo) {
		this.correoElectronico = correo;
	}

}