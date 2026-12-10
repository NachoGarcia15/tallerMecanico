public abstract class Empleado extends Usuario {

	private Integer antiguedad;
	private Real salario;

	/**
	 * 
	 * @param antiguedad
	 */
	public void setAntiguedad(Integer antiguedad) {
		this.antiguedad = antiguedad;
	}

	/**
	 * 
	 * @param salario
	 */
	public void setSalario(Real salario) {
		this.salario = salario;
	}

}