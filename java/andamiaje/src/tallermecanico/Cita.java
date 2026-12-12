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
		//Multiplicidad CitasVehiculo: vehiculo [1]
		assert vehiculo != null : "Multiplicidad CitasVehiculo: vehiculo [1]";
		//Multiplicidad UsoZona: zona [1]
		assert zona != null : "Multiplicidad UsoZona: zona [1]";
		//(12) IntervaloCitaValido
		assert intervaloCitaValido(inicio, finEstimado) : "(12) debe cumplirse 0 <= inicio < finEstimado (inicio: " + inicio + ", finEstimado: " + finEstimado + ")";
		this.inicio = inicio;
		this.finEstimado = finEstimado;
		this.motivo = motivo;
		this.estado = new Programada();
		this.vehiculo = vehiculo;
		this.zona = zona;
		//(13) ZonaCompatibleConVehiculo
		assert zonaCompatibleConVehiculo() : "(13) la zona debe admitir el tipo del vehículo (zona: " + zona.getTipoAdmitido() + ", vehículo: " + vehiculo.getTipo() + ")";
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

	// Consultas de estado comunes: el resto de clases preguntan por el estado
	// de la cita a través de estos métodos, que delegan en el objeto estado

	// Una cita activa es la que está programada o en curso
	public boolean esActiva() {
		return this.estado.esActiva();
	}

	public boolean estaProgramada() {
		return this.estado.estaProgramada();
	}

	public boolean estaEnCurso() {
		return this.estado.estaEnCurso();
	}

	public boolean estaCancelada() {
		return this.estado.estaCancelada();
	}

	public boolean estaCompletada() {
		return this.estado.estaCompletada();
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
		//(15) CitaCanceladaIntervencionesPendientes
		assert citaCanceladaIntervencionesPendientes() : "(15) una cita cancelada solo puede tener intervenciones pendientes";
		//(16) CitaCompletadaIntervencionesFinalizadas
		assert citaCompletadaIntervencionesFinalizadas() : "(16) una cita completada solo puede tener intervenciones finalizadas";
	}

	// Patrón State: lo usan los estados concretos para cambiar el estado de la cita
	protected void cambiarEstado(EstadoCita nuevoEstado) {
		this.estado = nuevoEstado;
	}

	protected void setFactura(Factura factura) {
		//Multiplicidad FacturacionCita: factura [0..1]
		assert this.factura == null : "Multiplicidad FacturacionCita: factura [0..1]";
		this.factura = factura;
		//(14) FacturaSoloEnCitaCompletada
		assert facturaSoloEnCitaCompletada() : "(14) solo se puede facturar una cita completada (estado actual: " + this.estado + ")";
	}

	// programada -> enCurso (la transición y sus pre/post las hace el estado)
	public void iniciar() {
		//Multiplicidad IntervencionesCita: intervenciones [1..*]
		assert !this.intervenciones.isEmpty() : "Multiplicidad IntervencionesCita: intervenciones [1..*]";
		this.estado.iniciar(this);
		//(7) SinSolapamientoCitasVehiculo
		assert !this.vehiculo.tieneSolapamientos() : "(7) El vehículo tiene citas activas que se solapan";
		//(8) UnicaCitaEnCursoPorVehiculo
		assert !this.vehiculo.tieneVariasCitasEnCurso() : "(8) El vehículo tiene más de una cita en curso";
	}

	// programada -> cancelada (la transición y sus pre/post las hace el estado)
	public void cancelar() {
		//Multiplicidad IntervencionesCita: intervenciones [1..*]
		assert !this.intervenciones.isEmpty() : "Multiplicidad IntervencionesCita: intervenciones [1..*]";
		this.estado.cancelar(this);
		//(15) CitaCanceladaIntervencionesPendientes
		assert citaCanceladaIntervencionesPendientes() : "(15) una cita cancelada solo puede tener intervenciones pendientes";
	}

	// enCurso -> completada (la transición y sus pre/post las hace el estado)
	public void completar() {
		//Multiplicidad IntervencionesCita: intervenciones [1..*]
		assert !this.intervenciones.isEmpty() : "Multiplicidad IntervencionesCita: intervenciones [1..*]";
		this.estado.completar(this);
		//(16) CitaCompletadaIntervencionesFinalizadas
		assert citaCompletadaIntervencionesFinalizadas() : "(16) una cita completada solo puede tener intervenciones finalizadas";
	}

	// cancelada -> programada (la transición y sus pre/post las hace el estado)
	public void reprogramar() {
		//Multiplicidad IntervencionesCita: intervenciones [1..*]
		assert !this.intervenciones.isEmpty() : "Multiplicidad IntervencionesCita: intervenciones [1..*]";
		this.estado.reprogramar(this);
		//(7) SinSolapamientoCitasVehiculo
		assert !this.vehiculo.tieneSolapamientos() : "(7) El vehículo tiene citas activas que se solapan";
		//(8) UnicaCitaEnCursoPorVehiculo
		assert !this.vehiculo.tieneVariasCitasEnCurso() : "(8) El vehículo tiene más de una cita en curso";
		//(11) NoSuperarCapacidadZona
		assert this.zona.noSuperarCapacidadZona() : "(11) hay más citas activas a la vez de las que admite la zona (zona: " + this.zona.getCodigo() + ", capacidad: " + this.zona.getMaxVehiculos() + ")";
		//(23) UnicaIntervencionEnCurso
		assert unicaIntervencionEnCurso() : "(23) un mecánico solo puede tener una intervención enCurso a la vez";
		//(24) SinSolapamientoCitasActivasMecanico
		assert sinSolapamientoCitasActivasMecanico() : "(24) las citas activas de un mecánico no pueden solaparse";
		//(28) StockComprometidoNoSuperaDisponible
		assert stockComprometidoNoSuperaDisponible() : "(28) las unidades comprometidas de un repuesto superan su stock";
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
		return this.factura == null || this.estaCompletada();
	}

	// estado = cancelada implies intervenciones->forAll(estado = pendiente)
	private boolean citaCanceladaIntervencionesPendientes() {
		return !this.estaCancelada() || todasIntervencionesEn(EstadoIntervencion.pendiente);
	}

	// estado = completada implies intervenciones->forAll(estado = finalizada)
	private boolean citaCompletadaIntervencionesFinalizadas() {
		return !this.estaCompletada() || todasIntervencionesEn(EstadoIntervencion.finalizada);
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


	// AUX

	// La usan también los estados concretos en sus pre/post
	protected boolean todasIntervencionesEn(EstadoIntervencion estado) {
		for (Intervencion i : this.intervenciones) {
			if (i.getEstado() != estado) {
				return false;
			}
		}
		return true;
	}

}
// //// FIN DE BLOQUE DE CÓDIGO DE IA MODIFICADO ////
