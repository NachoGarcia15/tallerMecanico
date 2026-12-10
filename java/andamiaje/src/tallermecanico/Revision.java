package tallermecanico;

// ++++ COMIENZO DE BLOQUE DE CÓDIGO GENERADO POR IA ++++
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;

import static java.util.Collections.enumeration;

public class Revision extends Intervencion {

	private String diagnostico;
	private boolean apto;
	private final List<Reparacion> reparacionesDerivadas = new ArrayList<>();

	public Revision(String descripcion, Cita cita, String diagnostico, boolean apto) {
		super(descripcion, cita);
		this.diagnostico = diagnostico;
		this.apto = apto;
	}

	public String getDiagnostico() {
		return this.diagnostico;
	}

	protected void setDiagnostico(String diagnostico) {
		this.diagnostico = diagnostico;
	}

	public boolean isApto() {
		return this.apto;
	}

	protected void setApto(boolean apto) {
		this.apto = apto;
		// TODO (19) assert RevisionAptaSinReparaciones: apto implies reparacionesDerivadas->isEmpty()
		// TODO (20) assert ReparacionesDerivadasValidas: cada reparación derivada es del mismo vehículo y su cita empieza después
	}

	public Enumeration<Reparacion> getReparacionesDerivadas() {
		return enumeration(this.reparacionesDerivadas);
	}

	protected void addReparacionDerivada(Reparacion reparacion) {
		this.reparacionesDerivadas.add(reparacion);
		// TODO (19) assert RevisionAptaSinReparaciones: apto implies reparacionesDerivadas->isEmpty()
		// TODO (20) assert ReparacionesDerivadasValidas: cada reparación derivada es del mismo vehículo y su cita empieza después
	}

	protected void removeReparacionDerivada(Reparacion reparacion) {
		this.reparacionesDerivadas.remove(reparacion);
	}

}
// ++++ FIN DE BLOQUE DE CÓDIGO GENERADO POR IA ++++
