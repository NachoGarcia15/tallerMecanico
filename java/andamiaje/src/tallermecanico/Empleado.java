package tallermecanico;

// ++++ COMIENZO DE BLOQUE DE CÓDIGO GENERADO POR IA ++++
/**
 * Invariantes USE: DatosEmpleadoValidos.
 * Es abstracta: su constructor no llama a comprobarInvariantes() (ver Usuario).
 */
public abstract class Empleado extends Usuario {

	private int antiguedad;
	private double salario;

	protected Empleado(String dni, String nombre, String apellidos, String telefono, String correoElectronico,
					   int antiguedad, double salario) {
		super(dni, nombre, apellidos, telefono, correoElectronico);
		this.antiguedad = antiguedad;
		this.salario = salario;
	}

	public int getAntiguedad() {
		return this.antiguedad;
	}

	public void setAntiguedad(int antiguedad) {
		this.antiguedad = antiguedad;
		comprobarInvariantes();
	}

	public double getSalario() {
		return this.salario;
	}

	public void setSalario(double salario) {
		this.salario = salario;
		comprobarInvariantes();
	}

	@Override
	void comprobarInvariantes() {
		super.comprobarInvariantes();
		// TODO assert: DatosEmpleadoValidos
	}

}
// ++++ FIN DE BLOQUE DE CÓDIGO GENERADO POR IA ++++
