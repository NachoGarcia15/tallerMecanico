package tallermecanico;

// ++++ COMIENZO DE BLOQUE DE CÓDIGO GENERADO POR IA ++++
/**
 * Reificación de la clase asociación IntervencionMecanico (Intervencion -- Mecanico).
 * Como indica el Tema 5, la clase asociación es la que mantiene la
 * consistencia: el constructor se añade a los dos extremos y eliminar() se
 * quita de ambos.
 *
 * Invariantes USE: DatosTrabajoValidos.
 * Además, la clase asociación de USE admite como máximo un enlace por cada
 * par (intervención, mecánico); en Java hay que comprobarlo explícitamente.
 */
public class IntervencionMecanico {

	private final Intervencion intervencion;
	private final Mecanico mecanico;
	private double horasTrabajadas;
	private double tarifaHora;
	private String tareaRealizada;

	public IntervencionMecanico(Intervencion intervencion, Mecanico mecanico,
								double horasTrabajadas, double tarifaHora, String tareaRealizada) {
		// TODO assert multiplicidad: intervencion [1] y mecanico [1] (no null)
		// TODO assert: no existe ya una IntervencionMecanico para este par (intervencion, mecanico)
		this.intervencion = intervencion;
		this.mecanico = mecanico;
		this.horasTrabajadas = horasTrabajadas;
		this.tarifaHora = tarifaHora;
		this.tareaRealizada = tareaRealizada;
		intervencion.addAsignacion(this);
		mecanico.addAsignacion(this);
		comprobarInvariantes();
		intervencion.comprobarInvariantes();
		mecanico.comprobarInvariantes();
	}

	public Intervencion getIntervencion() {
		return this.intervencion;
	}

	public Mecanico getMecanico() {
		return this.mecanico;
	}

	public double getHorasTrabajadas() {
		return this.horasTrabajadas;
	}

	/** Las horas se van registrando a medida que avanza el trabajo. */
	public void setHorasTrabajadas(double horas) {
		this.horasTrabajadas = horas;
		comprobarInvariantes();
	}

	public double getTarifaHora() {
		return this.tarifaHora;
	}

	public void setTarifaHora(double tarifa) {
		this.tarifaHora = tarifa;
		comprobarInvariantes();
	}

	public String getTareaRealizada() {
		return this.tareaRealizada;
	}

	public void setTareaRealizada(String tarea) {
		this.tareaRealizada = tarea;
	}

	/** Atributo derivado subtotal = horasTrabajadas * tarifaHora. */
	public double getSubtotal() {
		return this.horasTrabajadas * this.tarifaHora;
	}

	/** Elimina el enlace de los dos extremos. */
	public void eliminar() {
		this.intervencion.removeAsignacion(this);
		this.mecanico.removeAsignacion(this);
		this.intervencion.comprobarInvariantes();
		this.mecanico.comprobarInvariantes();
	}

	void comprobarInvariantes() {
		// TODO assert: DatosTrabajoValidos
	}

}
// ++++ FIN DE BLOQUE DE CÓDIGO GENERADO POR IA ++++
