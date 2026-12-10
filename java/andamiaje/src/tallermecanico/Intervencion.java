package tallermecanico;

// ++++ COMIENZO DE BLOQUE DE CÓDIGO GENERADO POR IA ++++
import java.util.ArrayList;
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
		// TODO (M) assert multiplicidad IntervencionesCita: cita [1]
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
		// TODO (21) assert JefeObligatorioEnReparacionGrave: gravedad = grave implies supervisor.isDefined()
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

	// pendiente -> enCurso
	public void iniciar() {
		// TODO (pre) assert intervencionPendiente: estado = pendiente
		this.estado = EstadoIntervencion.enCurso;
		// TODO (17) assert IntervencionEnCursoSoloSiCitaEnCurso: estado = enCurso implies cita.estado = enCurso
		// TODO (18) assert MecanicoObligatorioSiNoPendiente: estado <> pendiente implies mecanicos->notEmpty()
		// TODO (23) assert UnicaIntervencionEnCurso: cada mecánico tiene <= 1 intervención enCurso
		// TODO (24) assert SinSolapamientoCitasActivasMecanico: las citas activas de cada mecánico no se solapan
	}

	// enCurso -> finalizada
	public void finalizar() {
		// TODO (pre) assert intervencionEnCurso: estado = enCurso
		this.estado = EstadoIntervencion.finalizada;
		// TODO (25) assert DatosTrabajoValidos: intervencion finalizada implies horasTrabajadas > 0 en cada asignación
	}

}
// ++++ FIN DE BLOQUE DE CÓDIGO GENERADO POR IA ++++
