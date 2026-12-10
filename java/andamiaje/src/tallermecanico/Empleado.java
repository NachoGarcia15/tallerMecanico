package tallermecanico;

// ++++ COMIENZO DE BLOQUE DE CÓDIGO GENERADO POR IA ++++
public abstract class Empleado extends Usuario {

	private int antiguedad;
	private double salario;

	protected Empleado(String dni, String nombre, String apellidos, String telefono, String correoElectronico,
					   int antiguedad, double salario) {
		super(dni, nombre, apellidos, telefono, correoElectronico);
		// TODO (4) assert DatosEmpleadoValidos: antiguedad >= 0 and salario > 0
		this.antiguedad = antiguedad;
		this.salario = salario;
	}

	public int getAntiguedad() {
		return this.antiguedad;
	}

	protected void setAntiguedad(int antiguedad) {
		// TODO (4) assert DatosEmpleadoValidos: antiguedad >= 0 and salario > 0
		this.antiguedad = antiguedad;
	}

	public double getSalario() {
		return this.salario;
	}

	protected void setSalario(double salario) {
		// TODO (4) assert DatosEmpleadoValidos: antiguedad >= 0 and salario > 0
		this.salario = salario;
	}

}
// ++++ FIN DE BLOQUE DE CÓDIGO GENERADO POR IA ++++
