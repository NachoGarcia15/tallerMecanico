public class Mecanico extends Empleado {

	private TipoVehiculo especialidad;

	public Mecanico(String dni, String nombre, String apellidos, String telefono, String correoElectronico, Integer antiguedad, float salario) {
		super(dni, nombre, apellidos, telefono, correoElectronico, antiguedad, salario);
	}

	public TipoVehiculo getEspecialidad() {
		return this.especialidad;
	}

}