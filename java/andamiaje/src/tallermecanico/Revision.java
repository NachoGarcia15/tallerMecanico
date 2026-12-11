package tallermecanico;

// ++++ COMIENZO DE BLOQUE DE CÓDIGO GENERADO POR IA ++++
// Autoría
//   José Luis: 85 %
//   IA: 15 %
//	 Assert de isApto y addReparacionDerivada por José Luis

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

	// ++++ FIN DE BLOQUE DE CÓDIGO GENERADO POR IA ++++

	public boolean isApto() {
		return this.apto;
	}

	protected void setApto(boolean apto) {
		this.apto = apto;

		//(19) RevisionAptaSinReparaciones
		assert (!this.apto || this.reparacionesDerivadas.isEmpty())
				: "(19) una revisión apta no puede tener reparaciones derivadas";

		//(20) ReparacionesDerivadasValidas
		for (Reparacion r : this.reparacionesDerivadas) {
			assert r.getCita().getVehiculo().equals(this.getCita().getVehiculo())
					: "(20) la reparación derivada debe ser del mismo vehículo";
			assert r.getCita().getInicio() > this.getCita().getInicio()
					: "(20) la cita derivada debe empezar después";
		}
	}

	public Enumeration<Reparacion> getReparacionesDerivadas() {
		return enumeration(this.reparacionesDerivadas);
	}

	protected void addReparacionDerivada(Reparacion reparacion) {
		this.reparacionesDerivadas.add(reparacion);

		//(19) RevisionAptaSinReparaciones
		assert !this.apto
				: "(19) no se puede añadir una reparación a una revisión apta";

		//(20) ReparacionesDerivadasValidas
		for (Reparacion r : this.reparacionesDerivadas) {
			assert r.getCita().getVehiculo().equals(this.getCita().getVehiculo())
					: "(20) la reparación derivada debe ser del mismo vehículo";
			assert r.getCita().getInicio() > this.getCita().getInicio()
					: "(20) la cita derivada debe empezar después";
		}
	}

	protected void removeReparacionDerivada(Reparacion reparacion) {
		this.reparacionesDerivadas.remove(reparacion);
	}

}

