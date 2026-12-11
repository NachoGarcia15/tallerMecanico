package tallermecanico;

// ++++ COMIENZO DE BLOQUE DE CÓDIGO GENERADO POR IA ++++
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
		// TODO (M) assert multiplicidad CitasVehiculo: vehiculo [1]
		// TODO (M) assert multiplicidad UsoZona: zona [1]
		// TODO (12) assert IntervaloCitaValido: inicio >= 0 and inicio < finEstimado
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
		// TODO (15) assert CitaCanceladaIntervencionesPendientes: estado = cancelada
		// implies intervenciones->forAll(estado = pendiente)
		// TODO (16) assert CitaCompletadaIntervencionesFinalizadas: estado = completada
		// implies intervenciones->forAll(estado = finalizada)
	}

	protected void setFactura(Factura factura) {
		// TODO (M) assert multiplicidad FacturacionCita: factura [0..1]
		this.factura = factura;
		// TODO (14) assert FacturaSoloEnCitaCompletada: factura.isDefined() implies
		// estado = completada
	}

	// programada -> enCurso
	public void iniciar() {
		// TODO (M) assert multiplicidad IntervencionesCita: intervenciones [1..*]
		// TODO (pre) assert puedeIniciarCita: estado = programada
		this.estado = EstadoCita.enCurso;
		// TODO (post) assert citaAhoraEnCurso: estado = enCurso
		//(7) SinSolapamientoCitasVehiculo
		assert !this.vehiculo.tieneSolapamientos() : "(7) El vehículo tiene citas activas que se solapan";
		//(8) UnicaCitaEnCursoPorVehiculo
		assert !this.vehiculo.tieneVariasCitasEnCurso() : "(8) El vehículo tiene más de una cita en curso";
	}

	// programada -> cancelada
	public void cancelar() {
		// TODO (M) assert multiplicidad IntervencionesCita: intervenciones [1..*]
		// TODO (pre) assert puedeCancelarCita: estado = programada
		this.estado = EstadoCita.cancelada;
		// TODO (post) assert citaAhoraCancelada: estado = cancelada and
		// intervenciones->forAll(estado = pendiente)
		// TODO (15) assert CitaCanceladaIntervencionesPendientes: estado = cancelada
		// implies intervenciones->forAll(estado = pendiente)
	}

	// enCurso -> completada
	public void completar() {
		// TODO (M) assert multiplicidad IntervencionesCita: intervenciones [1..*]
		// TODO (pre) assert puedeCompletarCita: estado = enCurso and
		// intervenciones->forAll(estado = finalizada)
		this.estado = EstadoCita.completada;
		// TODO (post) assert citaAhoraCompletada: estado = completada
		// TODO (16) assert CitaCompletadaIntervencionesFinalizadas: estado = completada
		// implies intervenciones->forAll(estado = finalizada)
	}

	// cancelada -> programada
	public void reprogramar() {
		// TODO (M) assert multiplicidad IntervencionesCita: intervenciones [1..*]
		// TODO (pre) assert puedeReprogramarCita: estado = cancelada
		this.estado = EstadoCita.programada;
		// TODO (post) assert citaAhoraProgramada: estado = programada
		//(7) SinSolapamientoCitasVehiculo
		assert !this.vehiculo.tieneSolapamientos() : "(7) El vehículo tiene citas activas que se solapan";
		//(8) UnicaCitaEnCursoPorVehiculo
		assert !this.vehiculo.tieneVariasCitasEnCurso() : "(8) El vehículo tiene más de una cita en curso";
		// TODO (11) assert NoSuperarCapacidadZona: en ningún instante hay más de
		// zona.maxVehiculos citas activas a la vez
		// TODO (23) assert UnicaIntervencionEnCurso: cada mecánico de la cita tiene <=
		// 1 intervención enCurso
		// TODO (24) assert SinSolapamientoCitasActivasMecanico: las citas activas de
		// cada mecánico de la cita no se solapan
		// TODO (28) assert StockComprometidoNoSuperaDisponible: unidades comprometidas
		// de cada repuesto de la cita <= stock
	}

}
// ++++ FIN DE BLOQUE DE CÓDIGO GENERADO POR IA ++++
