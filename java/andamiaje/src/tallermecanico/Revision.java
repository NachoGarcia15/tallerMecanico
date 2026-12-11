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

		// (19) RevisionAptaSinReparaciones: apto implies reparacionesDerivadas->isEmpty()
		assert (!this.apto || this.reparacionesDerivadas.isEmpty())
				: "Invariante (19) RevisionAptaSinReparaciones violado: una revisión apta no puede tener reparaciones derivadas";

		// (20) ReparacionesDerivadasValidas: mismo vehículo y su cita empieza después
		for (Reparacion r : this.reparacionesDerivadas) {
			assert r.getCita().getVehiculo().equals(this.getCita().getVehiculo())
					: "Invariante (20) ReparacionesDerivadasValidas violado: la reparación derivada debe ser del mismo vehículo";
			assert r.getCita().getInicio() > this.getCita().getInicio()
					: "Invariante (20) ReparacionesDerivadasValidas violado: la cita derivada debe empezar después";
		}
	}

	public Enumeration<Reparacion> getReparacionesDerivadas() {
		return enumeration(this.reparacionesDerivadas);
	}

	protected void addReparacionDerivada(Reparacion reparacion) {
		this.reparacionesDerivadas.add(reparacion);

		// (19) RevisionAptaSinReparaciones (al haber añadido una reparación, apto debe ser false)
		assert !this.apto
				: "Invariante (19) RevisionAptaSinReparaciones violado: no se puede añadir una reparación a una revisión apta";

		// (20) ReparacionesDerivadasValidas: mismo vehículo y su cita empieza después
		for (Reparacion r : this.reparacionesDerivadas) {
			assert r.getCita().getVehiculo().equals(this.getCita().getVehiculo())
					: "Invariante (20) ReparacionesDerivadasValidas violado: la reparación derivada debe ser del mismo vehículo";
			assert r.getCita().getInicio() > this.getCita().getInicio()
					: "Invariante (20) ReparacionesDerivadasValidas violado: la cita derivada debe empezar después";
		}
	}

	protected void removeReparacionDerivada(Reparacion reparacion) {
		this.reparacionesDerivadas.remove(reparacion);
	}

}
// ++++ FIN DE BLOQUE DE CÓDIGO GENERADO POR IA ++++
