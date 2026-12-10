package tallermecanico;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// ++++ COMIENZO DE BLOQUE DE CÓDIGO GENERADO POR IA ++++
/**
 * Invariantes USE: IntervencionEnCursoSoloSiCitaEnCurso, MecanicoObligatorioSiNoPendiente.
 * Ciclo de vida (requisitos): pendiente -> enCurso -> finalizada.
 *
 * Asociaciones:
 *  - IntervencionesCita (composición): cita [1]. Se fija en el constructor,
 *    que además añade la intervención a la cita.
 *  - SupervisionIntervencion: supervisor [0..1] (unidireccional hacia Jefe).
 *  - IntervencionMecanico (clase asociación reificada): asignaciones [0..*].
 *
 * Es abstracta: su constructor no llama a comprobarInvariantes(); lo hacen los
 * constructores de Revision, Reparacion y Lavado.
 */
public abstract class Intervencion {

	private final String descripcion;
	private EstadoIntervencion estado;
	private final Cita cita;
	private Jefe supervisor;
	private final List<IntervencionMecanico> asignaciones = new ArrayList<>();

	protected Intervencion(String descripcion, Cita cita) {
		// TODO assert multiplicidad: cita [1] (cita != null)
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

	/** Asigna (o quita, con null) el jefe que supervisa la intervención. */
	public void setSupervisor(Jefe supervisor) {
		this.supervisor = supervisor;
		comprobarInvariantes();
	}

	public List<IntervencionMecanico> getAsignaciones() {
		return Collections.unmodifiableList(this.asignaciones);
	}

	/** Rol "mecanicos" del modelo USE (navegación a través de la clase asociación). */
	public List<Mecanico> getMecanicos() {
		List<Mecanico> resultado = new ArrayList<>();
		for (IntervencionMecanico im : this.asignaciones) {
			resultado.add(im.getMecanico());
		}
		return Collections.unmodifiableList(resultado);
	}

	/** Atributo derivado costeManoObra = suma de los subtotales de sus asignaciones. */
	public double getCosteManoObra() {
		double total = 0.0;
		for (IntervencionMecanico im : this.asignaciones) {
			total += im.getSubtotal();
		}
		return total;
	}

	/** Solo la invoca IntervencionMecanico (visibilidad de paquete). */
	void addAsignacion(IntervencionMecanico im) {
		this.asignaciones.add(im);
	}

	/** Solo la invoca IntervencionMecanico (visibilidad de paquete). */
	void removeAsignacion(IntervencionMecanico im) {
		this.asignaciones.remove(im);
	}

	// ---------------- Transiciones de estado ----------------

	/** pendiente -> enCurso */
	public void iniciar() {
		// TODO assert pre: estado pendiente
		this.estado = EstadoIntervencion.enCurso;
		comprobarInvariantesAfectados();
	}

	/** enCurso -> finalizada */
	public void finalizar() {
		// TODO assert pre: estado enCurso
		this.estado = EstadoIntervencion.finalizada;
		comprobarInvariantesAfectados();
	}

	// ---------------- Invariantes ----------------

	void comprobarInvariantes() {
		// TODO assert: IntervencionEnCursoSoloSiCitaEnCurso, MecanicoObligatorioSiNoPendiente
	}

	/**
	 * Al cambiar el estado de la intervención pueden romperse invariantes de su
	 * cita y de sus mecánicos (UnicaIntervencionEnCurso). Reparacion lo
	 * redefine para incluir también sus repuestos.
	 */
	protected void comprobarInvariantesAfectados() {
		comprobarInvariantes();
		this.cita.comprobarInvariantes();
		for (Mecanico m : getMecanicos()) {
			m.comprobarInvariantes();
		}
	}

}
// ++++ FIN DE BLOQUE DE CÓDIGO GENERADO POR IA ++++
