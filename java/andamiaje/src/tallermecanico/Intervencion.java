package tallermecanico;

// ++++ COMIENZO DE BLOQUE DE CÓDIGO GENERADO POR IA ++++
// Autoría
//   José Luis: 70 %
//   IA: 30 %
//	 Assert de Intervencion, Iniciar y Finalizar hechos completamente por José Luis

import java.util.ArrayList;
import java.util.Collections;
import java.util.Enumeration;
import java.util.List;

import static java.util.Collections.enumeration;

public abstract class Intervencion {

	private final String descripcion;
	private EstadoIntervencion estado;
	private final Cita cita;
	private Jefe supervisor;
	private final List<IntervencionMecanico> asignaciones = new ArrayList<>();

	protected Intervencion(String descripcion, Cita cita) {
		//Multiplicidad IntervencionesCita: cita [1]
		assert cita != null : "Multiplicidad IntervencionesCita: cita [1] obligatoria";
		this.descripcion = descripcion;
		this.estado = EstadoIntervencion.pendiente;
		this.cita = cita;
		cita.addIntervencion(this);
	}

	public String getDescripcion() {
		return this.descripcion;
	}

	public EstadoIntervencion getEstado() {
		return this.estado;
	}

	public Cita getCita() {
		return this.cita;
	}

	public Jefe getSupervisor() {
		return this.supervisor;
	}

	public void setSupervisor(Jefe supervisor) {
		// Nota: el invariante (21) depende de 'gravedad', que pertenece a la subclase Reparacion,
		// por lo que se valida directamente en Reparacion (constructor y setSupervisor sobrescrito).
		this.supervisor = supervisor;
	}

	public Enumeration<IntervencionMecanico> getAsignaciones() {
		return enumeration(this.asignaciones);
	}

	// Rol "mecanicos" de USE, navegando a través de la clase asociación
	public Enumeration<Mecanico> getMecanicos() {
		List<Mecanico> resultado = new ArrayList<>();
		for (IntervencionMecanico im : this.asignaciones) {
			resultado.add(im.getMecanico());
		}
		return enumeration(resultado);
	}

	// Derivado: suma de los subtotales de sus asignaciones
	public double getCosteManoObra() {
		double total = 0.0;
		for (IntervencionMecanico im : this.asignaciones) {
			total += im.getSubtotal();
		}
		return total;
	}

	protected void addAsignacion(IntervencionMecanico im) {
		this.asignaciones.add(im);
	}

	protected void removeAsignacion(IntervencionMecanico im) {
		this.asignaciones.remove(im);
	}

	// ++++ FIN DE BLOQUE DE CÓDIGO GENERADO POR IA ++++

	// pendiente -> enCurso
	public void iniciar() {
		assert this.estado == EstadoIntervencion.pendiente
				: "Pre intervencionPendiente: estado debe ser pendiente";
		this.estado = EstadoIntervencion.enCurso;

		//(17) IntervencionEnCursoSoloSiCitaEnCurso
		assert this.cita.getEstado() == EstadoCita.enCurso
				: "(17) Una intervención en curso exige que su cita esté en curso";

		//(18) MecanicoObligatorioSiNoPendiente
		assert !this.asignaciones.isEmpty()
				: "(18) Una intervención que no está pendiente debe tener al menos un mecánico";

		for (IntervencionMecanico im : this.asignaciones) {
			Mecanico m = im.getMecanico();
			int enCursoCount = 0;

			for (IntervencionMecanico otraAsig : Collections.list(m.getAsignaciones())) {
				Intervencion otraInt = otraAsig.getIntervencion();

				if (otraInt.getEstado() == EstadoIntervencion.enCurso) {
					enCursoCount++;
				}

				Cita c1 = this.cita;
				Cita c2 = otraInt.getCita();
				boolean c1Activa = (c1.getEstado() == EstadoCita.programada || c1.getEstado() == EstadoCita.enCurso);
				boolean c2Activa = (c2.getEstado() == EstadoCita.programada || c2.getEstado() == EstadoCita.enCurso);

				if (c1 != c2 && c1Activa && c2Activa) {
					boolean solapan = c1.getInicio() < c2.getFinEstimado() && c2.getInicio() < c1.getFinEstimado();
					//(24) SinSolapamientoCitasActivasMecanico
					assert !solapan : "(24) Las citas activas de un mecánico no pueden solaparse";
				}
			}

			//(23) UnicaIntervencionEnCurso
			assert enCursoCount <= 1 : "(23) Un mecánico solo puede tener una intervención en curso a la vez";
		}
	}

	// enCurso -> finalizada
	public void finalizar() {
		assert this.estado == EstadoIntervencion.enCurso
				: "Pre intervencionEnCurso: estado debe ser enCurso";
		this.estado = EstadoIntervencion.finalizada;

		//(18) MecanicoObligatorioSiNoPendiente
		assert !this.asignaciones.isEmpty()
				: "(18) Una intervención que no está pendiente debe tener al menos un mecánico";

		//(25) DatosTrabajoValidos
		for (IntervencionMecanico im : this.asignaciones) {
			assert im.getHorasTrabajadas() > 0
					: "(25) horasTrabajadas debe ser > 0";
		}
	}

}

