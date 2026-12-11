package tallermecanico;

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

	public boolean esCompatibleCon(Intervencion intervencion) {
		if (intervencion == null || intervencion.getCita() == null || intervencion.getCita().getVehiculo() == null) {
			return false;
		}
		return this.especialidad == intervencion.getCita().getVehiculo().getTipo();
	}

	public boolean tieneIntervencionEnCurso() {
		for (IntervencionMecanico im : this.asignaciones) {
			Intervencion i = im.getIntervencion();
			if (i != null && i.getEstado() == EstadoIntervencion.enCurso) {
				return true;
			}
		}
		return false;
	}

	// BLOQUE GENERADO POR IA

	public boolean tieneAsignacionCon(Intervencion intervencion) {
		if (intervencion == null) {
			return false;
		}
		for (IntervencionMecanico im : this.asignaciones) {
			if (intervencion.equals(im.getIntervencion())) {
				return true;
			}
		}
		return false;
	}

	public boolean cumpleEspecialidadDeIntervenciones() {
		for (IntervencionMecanico im : this.asignaciones) {
			Intervencion i = im.getIntervencion();
			if (i != null && i.getCita() != null && i.getCita().getVehiculo() != null) {
				if (this.especialidad != i.getCita().getVehiculo().getTipo()) {
					return false;
				}
			}
		}
		return true;
	}

	public int getNumeroIntervencionesEnCurso() {
		int contador = 0;
		for (IntervencionMecanico im : this.asignaciones) {
			Intervencion i = im.getIntervencion();
			if (i != null && i.getEstado() == EstadoIntervencion.enCurso) {
				contador++;
			}
		}
		return contador;
	}

	public boolean sinSolapamientoCitasActivas() {
		List<Cita> citasActivas = new ArrayList<>();
		for (IntervencionMecanico im : this.asignaciones) {
			Intervencion i = im.getIntervencion();
			if (i != null && i.getCita() != null) {
				Cita c = i.getCita();
				if ((c.getEstado() == EstadoCita.programada || c.getEstado() == EstadoCita.enCurso) && !citasActivas.contains(c)) {
					citasActivas.add(c);
				}
			}
		}

		for (int a = 0; a < citasActivas.size(); a++) {
			for (int b = a + 1; b < citasActivas.size(); b++) {
				Cita c1 = citasActivas.get(a);
				Cita c2 = citasActivas.get(b);
				if (c1.getInicio() < c2.getFinEstimado() && c2.getInicio() < c1.getFinEstimado()) {
					return false;
				}
			}
		}
		return true;
	}
}
