package tallermecanico;

// ++++ COMIENZO DE BLOQUE DE CÓDIGO GENERADO POR IA ++++
// Clase asociación reificada (Intervencion -- Mecanico)
public class IntervencionMecanico {

	private final Intervencion intervencion;
	private final Mecanico mecanico;
	private double horasTrabajadas;
	private double tarifaHora;
	private String tareaRealizada;

	public IntervencionMecanico(Intervencion intervencion, Mecanico mecanico,
								double horasTrabajadas, double tarifaHora, String tareaRealizada) {
		// TODO (M) assert multiplicidad IntervencionMecanico: intervencion [1]
		// TODO (M) assert multiplicidad IntervencionMecanico: mecanico [1]
		// TODO (par) assert: un solo enlace por par (Intervencion, Mecanico)
		// TODO (25) assert DatosTrabajoValidos: horasTrabajadas >= 0 and tarifaHora > 0 and (intervencion finalizada implies horasTrabajadas > 0)
		this.intervencion = intervencion;
		this.mecanico = mecanico;
		this.horasTrabajadas = horasTrabajadas;
		this.tarifaHora = tarifaHora;
		this.tareaRealizada = tareaRealizada;
		intervencion.addAsignacion(this);
		mecanico.addAsignacion(this);
		// TODO (22) assert EspecialidadMecanicoCompatible: mecanico.intervenciones->forAll(i | i.cita.vehiculo.tipo = mecanico.especialidad)
		// TODO (23) assert UnicaIntervencionEnCurso: el mecánico tiene <= 1 intervención enCurso
		// TODO (24) assert SinSolapamientoCitasActivasMecanico: las citas activas del mecánico no se solapan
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

	protected void setHorasTrabajadas(double horas) {
		// TODO (25) assert DatosTrabajoValidos: horasTrabajadas >= 0 and tarifaHora > 0 and (intervencion finalizada implies horasTrabajadas > 0)
		this.horasTrabajadas = horas;
	}

	public double getTarifaHora() {
		return this.tarifaHora;
	}

	protected void setTarifaHora(double tarifa) {
		// TODO (25) assert DatosTrabajoValidos: horasTrabajadas >= 0 and tarifaHora > 0 and (intervencion finalizada implies horasTrabajadas > 0)
		this.tarifaHora = tarifa;
	}

	public String getTareaRealizada() {
		return this.tareaRealizada;
	}

	protected void setTareaRealizada(String tarea) {
		this.tareaRealizada = tarea;
	}

	// Derivado: horasTrabajadas * tarifaHora
	public double getSubtotal() {
		return this.horasTrabajadas * this.tarifaHora;
	}

	// Quita el enlace de los dos extremos
	public void eliminar() {
		this.intervencion.removeAsignacion(this);
		this.mecanico.removeAsignacion(this);
		// TODO (18) assert MecanicoObligatorioSiNoPendiente: intervencion.estado <> pendiente implies intervencion.mecanicos->notEmpty()
	}

}
// ++++ FIN DE BLOQUE DE CÓDIGO GENERADO POR IA ++++
