package tallermecanico;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// ++++ COMIENZO DE BLOQUE DE CÓDIGO GENERADO POR IA ++++
/**
 * Invariantes USE: IntervaloCitaValido, ZonaCompatibleConVehiculo,
 * FacturaSoloEnCitaCompletada, CitaCanceladaIntervencionesPendientes,
 * CitaCompletadaIntervencionesFinalizadas.
 * Operaciones con pre/post en USE: iniciar(), cancelar(), completar(), reprogramar().
 *
 * Asociaciones:
 *  - CitasVehiculo: vehiculo [1]. Se fija en el constructor.
 *  - UsoZona: zona [1]. Se fija en el constructor.
 *  - IntervencionesCita (composición): intervenciones [1..*].
 *    Intervencion es abstracta y necesita su cita, así que la cita se crea
 *    primero y sus intervenciones justo después (new Revision/Reparacion/Lavado(..., cita)).
 *    El [1..*] se comprueba en las operaciones de la cita (no se puede iniciar,
 *    cancelar, completar ni reprogramar una cita sin intervenciones).
 *  - FacturacionCita: factura [0..1]. La asigna el constructor de Factura.
 *
 * Toda cita nace en estado programada: el estado solo cambia con las operaciones.
 */
public class Cita {

	private final int inicio;
	private final int finEstimado;
	private final String motivo;
	private EstadoCita estado;
	private final Vehiculo vehiculo;
	private final ZonaTrabajo zona;
	private final List<Intervencion> intervenciones = new ArrayList<>();
	private Factura factura;

	public Cita(int inicio, int finEstimado, String motivo, Vehiculo vehiculo, ZonaTrabajo zona) {
		// TODO assert multiplicidad: vehiculo [1] y zona [1] (no null)
		this.inicio = inicio;
		this.finEstimado = finEstimado;
		this.motivo = motivo;
		this.estado = EstadoCita.programada;
		this.vehiculo = vehiculo;
		this.zona = zona;
		vehiculo.addCita(this);
		zona.addCita(this);
		comprobarInvariantesAfectados();
	}

	public int getInicio() {
		return this.inicio;
	}

	public int getFinEstimado() {
		return this.finEstimado;
	}

	/** Atributo derivado duracionEstimada = finEstimado - inicio. */
	public int getDuracionEstimada() {
		return this.finEstimado - this.inicio;
	}

	public String getMotivo() {
		return this.motivo;
	}

	public EstadoCita getEstado() {
		return this.estado;
	}

	public Vehiculo getVehiculo() {
		return this.vehiculo;
	}

	public ZonaTrabajo getZona() {
		return this.zona;
	}

	public List<Intervencion> getIntervenciones() {
		return Collections.unmodifiableList(this.intervenciones);
	}

	public Factura getFactura() {
		return this.factura;
	}

	/** Solo la invoca el constructor de Intervencion (visibilidad de paquete). */
	void addIntervencion(Intervencion intervencion) {
		this.intervenciones.add(intervencion);
	}

	/** Solo la invoca el constructor de Factura (visibilidad de paquete). */
	void setFactura(Factura factura) {
		// TODO assert multiplicidad: factura [0..1] (la cita no tenía ya factura)
		this.factura = factura;
	}

	// ---------------- Transiciones de estado (USE) ----------------

	/** programada -> enCurso */
	public void iniciar() {
		// TODO assert multiplicidad: intervenciones [1..*]
		// TODO assert pre puedeIniciarCita
		this.estado = EstadoCita.enCurso;
		// TODO assert post citaAhoraEnCurso
		comprobarInvariantesAfectados();
	}

	/** programada -> cancelada */
	public void cancelar() {
		// TODO assert multiplicidad: intervenciones [1..*]
		// TODO assert pre puedeCancelarCita
		this.estado = EstadoCita.cancelada;
		// TODO assert post citaAhoraCancelada
		comprobarInvariantesAfectados();
	}

	/** enCurso -> completada (todas las intervenciones finalizadas) */
	public void completar() {
		// TODO assert multiplicidad: intervenciones [1..*]
		// TODO assert pre puedeCompletarCita
		this.estado = EstadoCita.completada;
		// TODO assert post citaAhoraCompletada
		comprobarInvariantesAfectados();
	}

	/** cancelada -> programada */
	public void reprogramar() {
		// TODO assert multiplicidad: intervenciones [1..*]
		// TODO assert pre puedeReprogramarCita
		this.estado = EstadoCita.programada;
		// TODO assert post citaAhoraProgramada
		comprobarInvariantesAfectados();
	}

	// ---------------- Invariantes ----------------

	void comprobarInvariantes() {
		// TODO assert: IntervaloCitaValido, ZonaCompatibleConVehiculo,
		//              FacturaSoloEnCitaCompletada, CitaCanceladaIntervencionesPendientes,
		//              CitaCompletadaIntervencionesFinalizadas
	}

	/**
	 * Al crear la cita o cambiar su estado pueden romperse invariantes de otros
	 * objetos: solapamientos del vehículo, capacidad de la zona, solapamientos
	 * de los mecánicos y stock comprometido de los repuestos.
	 */
	private void comprobarInvariantesAfectados() {
		comprobarInvariantes();
		this.vehiculo.comprobarInvariantes();
		this.zona.comprobarInvariantes();
		for (Intervencion i : this.intervenciones) {
			i.comprobarInvariantes();
			for (Mecanico m : i.getMecanicos()) {
				m.comprobarInvariantes();
			}
			if (i instanceof Reparacion) {
				for (Repuesto r : ((Reparacion) i).getRepuestos()) {
					r.comprobarInvariantes();
				}
			}
		}
	}

}
// ++++ FIN DE BLOQUE DE CÓDIGO GENERADO POR IA ++++
