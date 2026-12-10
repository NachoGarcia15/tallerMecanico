package tallermecanico;

// ++++ COMIENZO DE BLOQUE DE CÓDIGO GENERADO POR IA ++++
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;

import static java.util.Collections.enumeration;

public class Mecanico extends Empleado {

	private final TipoVehiculo especialidad;
	private final List<IntervencionMecanico> asignaciones = new ArrayList<>();

	public Mecanico(String dni, String nombre, String apellidos, String telefono, String correoElectronico,
					int antiguedad, double salario, TipoVehiculo especialidad) {
		super(dni, nombre, apellidos, telefono, correoElectronico, antiguedad, salario);
		this.especialidad = especialidad;
	}

	public TipoVehiculo getEspecialidad() {
		return this.especialidad;
	}

	public Enumeration<IntervencionMecanico> getAsignaciones() {
		return enumeration(this.asignaciones);
	}

	// Rol "intervenciones" de USE, navegando a través de la clase asociación
	public Enumeration<Intervencion> getIntervenciones() {
		List<Intervencion> resultado = new ArrayList<>();
		for (IntervencionMecanico im : this.asignaciones) {
			resultado.add(im.getIntervencion());
		}
		return enumeration(resultado);
	}

	protected void addAsignacion(IntervencionMecanico im) {
		this.asignaciones.add(im);
	}

	protected void removeAsignacion(IntervencionMecanico im) {
		this.asignaciones.remove(im);
	}

}
// ++++ FIN DE BLOQUE DE CÓDIGO GENERADO POR IA ++++
