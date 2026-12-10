package tallermecanico;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// ++++ COMIENZO DE BLOQUE DE CÓDIGO GENERADO POR IA ++++
/**
 * Invariantes USE: RevisionAptaSinReparaciones, ReparacionesDerivadasValidas.
 *
 * Asociación ReparacionesDerivadas: reparacionesDerivadas [0..*].
 * El enlace lo gestiona Reparacion.setRevisionOrigen(), que actualiza ambos extremos.
 */
public class Revision extends Intervencion {

	private String diagnostico;
	private boolean apto;
	private final List<Reparacion> reparacionesDerivadas = new ArrayList<>();

	public Revision(String descripcion, Cita cita, String diagnostico, boolean apto) {
		super(descripcion, cita);
		this.diagnostico = diagnostico;
		this.apto = apto;
		comprobarInvariantes();
		cita.comprobarInvariantes();
	}

	public String getDiagnostico() {
		return this.diagnostico;
	}

	/** El diagnóstico se completa mientras se realiza la revisión. */
	public void setDiagnostico(String diagnostico) {
		this.diagnostico = diagnostico;
		comprobarInvariantes();
	}

	public boolean isApto() {
		return this.apto;
	}

	public void setApto(boolean apto) {
		this.apto = apto;
		comprobarInvariantes();
	}

	public List<Reparacion> getReparacionesDerivadas() {
		return Collections.unmodifiableList(this.reparacionesDerivadas);
	}

	/** Solo la invoca Reparacion.setRevisionOrigen() (visibilidad de paquete). */
	void addReparacionDerivada(Reparacion reparacion) {
		this.reparacionesDerivadas.add(reparacion);
	}

	/** Solo la invoca Reparacion.setRevisionOrigen() (visibilidad de paquete). */
	void removeReparacionDerivada(Reparacion reparacion) {
		this.reparacionesDerivadas.remove(reparacion);
	}

	@Override
	void comprobarInvariantes() {
		super.comprobarInvariantes();
		// TODO assert: RevisionAptaSinReparaciones, ReparacionesDerivadasValidas
	}

}
// ++++ FIN DE BLOQUE DE CÓDIGO GENERADO POR IA ++++
