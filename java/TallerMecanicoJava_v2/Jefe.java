import java.util.*;

public class Jefe extends Empleado {

	Collection<Intervencion> intervencionesSupervisadas;

	public Jefe(String dni, String nombre, String apellidos, String telefono, String correoElectronico, Integer antiguedad, float salario) {
		super(dni, nombre, apellidos, telefono, correoElectronico, antiguedad, salario);
	}

	public Collection<Intervencion> getIntervencionesSupervisadas() { return intervencionesSupervisadas; }
}