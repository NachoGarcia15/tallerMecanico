package tallermecanico;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// ++++ COMIENZO DE BLOQUE DE CÓDIGO GENERADO POR IA ++++
/**
 * Invariantes USE: CodigoZonaUnico, CapacidadPositiva, NoSuperarCapacidadZona.
 *
 * Asociación UsoZona: citas [0..*]. Las añade el constructor de Cita.
 */
public class ZonaTrabajo {

	/** Equivalente a ZonaTrabajo.allInstances() de OCL (para CodigoZonaUnico). */
	private static final List<ZonaTrabajo> instancias = new ArrayList<>();

	private final String codigo;
	private final TipoVehiculo tipoAdmitido;
	private int maxVehiculos;
	private final List<Cita> citas = new ArrayList<>();

	public ZonaTrabajo(String codigo, TipoVehiculo tipoAdmitido, int maxVehiculos) {
		this.codigo = codigo;
		this.tipoAdmitido = tipoAdmitido;
		this.maxVehiculos = maxVehiculos;
		instancias.add(this);
		comprobarInvariantes();
	}

	public String getCodigo() {
		return this.codigo;
	}

	public TipoVehiculo getTipoAdmitido() {
		return this.tipoAdmitido;
	}

	public int getMaxVehiculos() {
		return this.maxVehiculos;
	}

	public void setMaxVehiculos(int maxVehiculos) {
		this.maxVehiculos = maxVehiculos;
		comprobarInvariantes();
	}

	public List<Cita> getCitas() {
		return Collections.unmodifiableList(this.citas);
	}

	/** Solo la invoca el constructor de Cita (visibilidad de paquete). */
	void addCita(Cita cita) {
		this.citas.add(cita);
	}

	void comprobarInvariantes() {
		// TODO assert: CodigoZonaUnico, CapacidadPositiva, NoSuperarCapacidadZona
	}

}
// ++++ FIN DE BLOQUE DE CÓDIGO GENERADO POR IA ++++
