package tallermecanico;

public abstract class Empleado extends Usuario {

	private int antiguedad;
	private double salario;

	protected Empleado(String dni, String nombre, String apellidos, String telefono, String correoElectronico,
					   int antiguedad, double salario) {
		super(dni, nombre, apellidos, telefono, correoElectronico);
		assert antiguedad >= 0 && salario > 0
				: "(4) DatosEmpleadoValidos: antigüedad debe ser >= 0 y salario > 0";
		this.antiguedad = antiguedad;
		this.salario = salario;
	}

	public int getAntiguedad() {
		return this.antiguedad;
	}

	protected void setAntiguedad(int antiguedad) {
		assert antiguedad >= 0 && this.salario > 0
				: "(4) DatosEmpleadoValidos: antigüedad debe ser >= 0 y salario > 0";
		this.antiguedad = antiguedad;
	}

	public double getSalario() {
		return this.salario;
	}

	protected void setSalario(double salario) {
		assert this.antiguedad >= 0 && salario > 0
				: "(4) DatosEmpleadoValidos: antigüedad debe ser >= 0 y salario > 0";
		this.salario = salario;
	}

}
