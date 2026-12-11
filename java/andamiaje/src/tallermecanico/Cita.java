package tallermecanico;

import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;

import static java.util.Collections.enumeration;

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
		assert vehiculo != null : "Multiplicidad CitasVehiculo: vehiculo [1]";
		assert zona != null : "Multiplicidad UsoZona: zona [1]";
		assert intervaloCitaValido() : "Invariante IntervaloCitaValido violado: debe cumplirse 0 <= inicio < finEstimado (inicio: " + inicio + ", finEstimado: " + finEstimado + ")";
		this.inicio = inicio;
		this.finEstimado = finEstimado;
		this.motivo = motivo;
		this.estado = EstadoCita.programada;
		this.vehiculo = vehiculo;
		this.zona = zona;
		// TODO (13) assert ZonaCompatibleConVehiculo: zona.tipoAdmitido = vehiculo.tipo
		vehiculo.addCita(this);
		zona.addCita(this);
	}

	public int getInicio() {
		return this.inicio;
	}

	public int getFinEstimado() {
		return this.finEstimado;
	}

	// Derivado: finEstimado - inicio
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

	public Enumeration<Intervencion> getIntervenciones() {
		return enumeration(this.intervenciones);
	}

	public Factura getFactura() {
		return this.factura;
	}

	protected void addIntervencion(Intervencion intervencion) {
		this.intervenciones.add(intervencion);
		// TODO (15) assert CitaCanceladaIntervencionesPendientes: estado = cancelada implies intervenciones->forAll(estado = pendiente)
		// TODO (16) assert CitaCompletadaIntervencionesFinalizadas: estado = completada implies intervenciones->forAll(estado = finalizada)
	}

	protected void setFactura(Factura factura) {
		assert this.factura == null : "Multiplicidad FacturacionCita: factura [0..1]";
		this.factura = factura;
		// TODO (14) assert FacturaSoloEnCitaCompletada: factura.isDefined() implies estado = completada
	}

	// programada -> enCurso
	public void iniciar() {
		assert !this.intervenciones.isEmpty() : "Multiplicidad IntervencionesCita: intervenciones [1..*]";
		assert puedeIniciarCita() : "Cita::iniciar() pre puedeIniciarCita: la cita debe estar programada, pero está " + this.estado;
		this.estado = EstadoCita.enCurso;
		assert citaAhoraEnCurso() : "Cita::iniciar() post citaAhoraEnCurso: la cita debe estar en curso, pero está " + this.estado;
		// TODO (7) assert SinSolapamientoCitasVehiculo: citas activas (programada/enCurso) del vehículo no se solapan
		// TODO (8) assert UnicaCitaEnCursoPorVehiculo: vehiculo.citas->select(estado = enCurso)->size() <= 1
	}

	// programada -> cancelada
	public void cancelar() {
		assert !this.intervenciones.isEmpty() : "Multiplicidad IntervencionesCita: intervenciones [1..*]";
		assert puedeCancelarCita() : "Cita::cancelar() pre puedeCancelarCita: la cita debe estar programada, pero está " + this.estado;
		this.estado = EstadoCita.cancelada;
		assert citaAhoraCancelada() : "Cita::cancelar() post citaAhoraCancelada: la cita debe estar cancelada y todas sus intervenciones pendientes, pero está " + this.estado + " (y / o alguna intervencion no pendiente)";
		// TODO (15) assert CitaCanceladaIntervencionesPendientes: estado = cancelada implies intervenciones->forAll(estado = pendiente)
	}

	// enCurso -> completada
	public void completar() {
		assert !this.intervenciones.isEmpty() : "Multiplicidad IntervencionesCita: intervenciones [1..*]";
		assert puedeCompletarCita() : "Cita::completar() pre puedeCompletarCita: la cita debe estar enCurso y todas sus intervenciones finalizadas, pero está " + this.estado + " (y / o alguna intervencion no finalizada)";
		this.estado = EstadoCita.completada;
		assert citaAhoraCompletada() : "Cita::completar() post citaAhoraCompletada: la cita debe estar completada, pero está " + this.estado;
		// TODO (16) assert CitaCompletadaIntervencionesFinalizadas: estado = completada implies intervenciones->forAll(estado = finalizada)
	}

	// cancelada -> programada
	public void reprogramar() {
		assert !this.intervenciones.isEmpty() : "Multiplicidad IntervencionesCita: intervenciones [1..*]";
		assert puedeReprogramarCita() : "Cita::reprogramar() pre puedeReprogramarCita: la cita debe estar cancelada, pero está " + this.estado;
		this.estado = EstadoCita.programada;
		assert citaAhoraProgramada() : "Cita::reprogramar() post citaAhoraProgramada: la cita debe estar programada, pero está " + this.estado;
		// TODO (7) assert SinSolapamientoCitasVehiculo: citas activas (programada/enCurso) del vehículo no se solapan
		// TODO (8) assert UnicaCitaEnCursoPorVehiculo: vehiculo.citas->select(estado = enCurso)->size() <= 1
		// TODO (11) assert NoSuperarCapacidadZona: en ningún instante hay más de zona.maxVehiculos citas activas a la vez
		// TODO (23) assert UnicaIntervencionEnCurso: cada mecánico de la cita tiene <= 1 intervención enCurso
		// TODO (24) assert SinSolapamientoCitasActivasMecanico: las citas activas de cada mecánico de la cita no se solapan
		// TODO (28) assert StockComprometidoNoSuperaDisponible: unidades comprometidas de cada repuesto de la cita <= stock
	}


	// ASSERTS

	private boolean intervaloCitaValido() {
		return this.getInicio() >= 0 && this.getInicio() < this.getFinEstimado();
	}


	// PREs

	private boolean puedeIniciarCita() {
		return this.estado == EstadoCita.programada;
	}

	private boolean puedeCancelarCita() {
		return this.estado == EstadoCita.programada;
	}

	private boolean puedeCompletarCita() {
		if (this.estado != EstadoCita.enCurso) {
			return false;
		}

		return todasIntervencionesEn(EstadoIntervencion.finalizada);
	}

	private boolean puedeReprogramarCita() {
		return this.estado == EstadoCita.cancelada;
	}


	// POSTs

	private  boolean citaAhoraEnCurso() {
		return this.estado == EstadoCita.enCurso;
	}

	private  boolean citaAhoraCancelada() {
		if (this.estado != EstadoCita.cancelada) {
			return false;
		}

		return todasIntervencionesEn(EstadoIntervencion.pendiente);
	}

	private boolean citaAhoraCompletada() {
		return this.estado == EstadoCita.completada;
	}

	private boolean citaAhoraProgramada() {
		return this.estado == EstadoCita.programada;
	}


	// AUX

	private boolean todasIntervencionesEn(EstadoIntervencion estado) {
		for (Intervencion i : this.intervenciones) {
			if (i.getEstado() != estado) {
				return false;
			}
		}
		return true;
	}

}