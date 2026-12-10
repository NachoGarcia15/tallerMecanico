public abstract class Empleado extends Usuario {

	private Integer antiguedad;
	private float salario;

	public Empleado(String dni, String nombre, String apellidos, String telefono, String correoElectronico, Integer antiguedad, float salario) {
		super(dni, nombre, apellidos, telefono, correoElectronico);
		this.antiguedad = antiguedad;
		this.salario = salario;
	}

	/**
	 * 
	 * @param antiguedad
	 */
	public void setAntiguedad(Integer antiguedad) {
		this.antiguedad = antiguedad;
	}
	public Integer getAntiguedad() { return antiguedad; }
	/**
	 * 
	 * @param salario
	 */
	public void setSalario(float salario) {
		this.salario = salario;
	}
	public float getSalario() { return salario; }
}