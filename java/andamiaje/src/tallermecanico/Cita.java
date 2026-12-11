package tallermecanico;

// //// COMIENZO DE BLOQUE DE CÓDIGO DE IA MODIFICADO ////
// Autoría
//   Sergio: 75 %
//   IA: 25 %
//   Los asserts (7) y (8) son de Nacho
//   La totalidad del código generado por IA ha sido revisado por Sergio

import java.util.ArrayList;
import java.util.Enumeration;
import java.util.Iterator;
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
		assert intervaloCitaValido(inicio, finEstimado) : "Invariante IntervaloCitaValido violado: debe cumplirse 0 <= inicio < finEstimado (inicio: " + inicio + ", finEstimado: " + finEstimado + ")";
		this.inicio = inicio;
		this.finEstimado = finEstimado;
		this.motivo = motivo;
		this.estado = EstadoCita.programada;
		this.vehiculo = vehiculo;
		this.zona = zona;
		assert zonaCompatibleConVehiculo() : "Invariante ZonaCompatibleConVehiculo violado: la zona debe admitir el tipo del vehículo (zona: " + zona.getTipoAdmitido() + ", vehículo: " + vehiculo.getTipo() + ")";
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
		assert citaCanceladaIntervencionesPendientes() : "Invariante CitaCanceladaIntervencionesPendientes violado: una cita cancelada solo puede tener intervenciones pendientes";
		assert citaCompletadaIntervencionesFinalizadas() : "Invariante CitaCompletadaIntervencionesFinalizadas violado: una cita completada solo puede tener intervenciones finalizadas";
	}

	protected void setFactura(Factura factura) {
		assert this.factura == null : "Multiplicidad FacturacionCita: factura [0..1]";
		this.factura = factura;
		assert facturaSoloEnCitaCompletada() : "Invariante FacturaSoloEnCitaCompletada violado: solo se puede facturar una cita completada (estado actual: " + this.estado + ")";
	}

	// programada -> enCurso
	public void iniciar() {
		assert !this.intervenciones.isEmpty() : "Multiplicidad IntervencionesCita: intervenciones [1..*]";
		assert puedeIniciarCita() : "Cita::iniciar() pre puedeIniciarCita: la cita debe estar programada, pero está " + this.estado;
		this.estado = EstadoCita.enCurso;
		assert citaAhoraEnCurso() : "Cita::iniciar() post citaAhoraEnCurso: la cita debe estar en curso, pero está " + this.estado;
		assert !this.vehiculo.tieneSolapamientos() : "(7) El vehículo tiene citas activas que se solapan";
		assert !this.vehiculo.tieneVariasCitasEnCurso() : "(8) El vehículo tiene más de una cita en curso";
	}

	// programada -> cancelada
	public void cancelar() {
		assert !this.intervenciones.isEmpty() : "Multiplicidad IntervencionesCita: intervenciones [1..*]";
		assert puedeCancelarCita() : "Cita::cancelar() pre puedeCancelarCita: la cita debe estar programada, pero está " + this.estado;
		this.estado = EstadoCita.cancelada;
		assert citaAhoraCancelada() : "Cita::cancelar() post citaAhoraCancelada: la cita debe estar cancelada y todas sus intervenciones pendientes, pero está " + this.estado + " (y / o alguna intervencion no pendiente)";
		assert citaCanceladaIntervencionesPendientes() : "Invariante CitaCanceladaIntervencionesPendientes violado: una cita cancelada solo puede tener intervenciones pendientes";
	}

	// enCurso -> completada
	public void completar() {
		assert !this.intervenciones.isEmpty() : "Multiplicidad IntervencionesCita: intervenciones [1..*]";
		assert puedeCompletarCita() : "Cita::completar() pre puedeCompletarCita: la cita debe estar enCurso y todas sus intervenciones finalizadas, pero está " + this.estado + " (y / o alguna intervencion no finalizada)";
		this.estado = EstadoCita.completada;
		assert citaAhoraCompletada() : "Cita::completar() post citaAhoraCompletada: la cita debe estar completada, pero está " + this.estado;
		assert citaCompletadaIntervencionesFinalizadas() : "Invariante CitaCompletadaIntervencionesFinalizadas violado: una cita completada solo puede tener intervenciones finalizadas";
	}

	// cancelada -> programada
	public void reprogramar() {
		assert !this.intervenciones.isEmpty() : "Multiplicidad IntervencionesCita: intervenciones [1..*]";
		assert puedeReprogramarCita() : "Cita::reprogramar() pre puedeReprogramarCita: la cita debe estar cancelada, pero está " + this.estado;
		this.estado = EstadoCita.programada;
		assert citaAhoraProgramada() : "Cita::reprogramar() post citaAhoraProgramada: la cita debe estar programada, pero está " + this.estado;
		assert !this.vehiculo.tieneSolapamientos() : "(7) El vehículo tiene citas activas que se solapan";
		assert !this.vehiculo.tieneVariasCitasEnCurso() : "(8) El vehículo tiene más de una cita en curso";
		assert this.zona.noSuperarCapacidadZona() : "Invariante NoSuperarCapacidadZona violado: hay más citas activas a la vez de las que admite la zona (zona: " + this.zona.getCodigo() + ", capacidad: " + this.zona.getMaxVehiculos() + ")";
		assert unicaIntervencionEnCurso() : "Invariante UnicaIntervencionEnCurso violado: un mecánico solo puede tener una intervención enCurso a la vez";
		assert sinSolapamientoCitasActivasMecanico() : "Invariante SinSolapamientoCitasActivasMecanico violado: las citas activas de un mecánico no pueden solaparse";
		assert stockComprometidoNoSuperaDisponible() : "Invariante StockComprometidoNoSuperaDisponible violado: las unidades comprometidas de un repuesto superan su stock";
	}


	// ASSERTS

	private boolean intervaloCitaValido(int inicio, int finEstimado) {
		return inicio >= 0 && inicio < finEstimado;
	}

	// zona.tipoAdmitido = vehiculo.tipo
	private boolean zonaCompatibleConVehiculo() {
		return this.getZona().getTipoAdmitido() == this.getVehiculo().getTipo();
	}

	// factura.isDefined() implies estado = completada
	private boolean facturaSoloEnCitaCompletada() {
		return this.factura == null || this.getEstado() == EstadoCita.completada;
	}

	// estado = cancelada implies intervenciones->forAll(estado = pendiente)
	private boolean citaCanceladaIntervencionesPendientes() {
		return this.getEstado() != EstadoCita.cancelada || todasIntervencionesEn(EstadoIntervencion.pendiente);
	}

	// estado = completada implies intervenciones->forAll(estado = finalizada)
	private boolean citaCompletadaIntervencionesFinalizadas() {
		return this.getEstado() != EstadoCita.completada || todasIntervencionesEn(EstadoIntervencion.finalizada);
	}

	// cada mecánico de la cita tiene <= 1 intervención enCurso
	private boolean unicaIntervencionEnCurso() {
		for(Intervencion i : this.intervenciones) {
			Enumeration<Mecanico> mecanicos = i.getMecanicos();
			while(mecanicos.hasMoreElements()) {
				if(mecanicos.nextElement().getNumeroIntervencionesEnCurso() > 1) {
					return false;
				}
			}
		}
		return true;
	}

	// las citas activas (programada/enCurso) de cada mecánico de la cita no se solapan
	private boolean sinSolapamientoCitasActivasMecanico() {
		for(Intervencion i : this.intervenciones) {
			Enumeration<Mecanico> mecanicos = i.getMecanicos();
			while(mecanicos.hasMoreElements()) {
				if(!mecanicos.nextElement().sinSolapamientoCitasActivas()) {
					return false;
				}
			}
		}
		return true;
	}

	// unidades comprometidas de cada repuesto de la cita <= stock
	private boolean stockComprometidoNoSuperaDisponible() {
		for (Intervencion i :  intervenciones) {
			if(i instanceof Reparacion) {
				Enumeration<Repuesto> repuestos = ((Reparacion) i).getRepuestos();
				while(repuestos.hasMoreElements()) {
					Repuesto r = repuestos.nextElement();
					if(r.getUnidadesComprometidas() > r.getStock()) {
						return false;
					}
				}
			}
		}
		return true;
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
// //// FIN DE BLOQUE DE CÓDIGO DE IA MODIFICADO ////
