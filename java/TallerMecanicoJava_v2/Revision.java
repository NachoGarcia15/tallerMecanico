import java.util.*;

public class Revision extends Intervencion {

	Collection<Reparacion> reparacionesDerivadas;
	private String diagnostico;
	private Boolean apto;

	/**
	 * 
	 * @param descripcion
	 * @param cita
	 * @param diagnostico
	 * @param apto
	 */
	public Revision(String descripcion, Cita cita, String diagnostico, Boolean apto) {
		super(descripcion, cita);
		this.diagnostico = diagnostico;
		this.apto = apto;
	}

	public Collection<Reparacion> getReparacionesDerivadas() {
		return reparacionesDerivadas;
	}

	public String getDiagnostico() {
		return diagnostico;
	}

	public Boolean isApto() {
		return apto;
	}
}