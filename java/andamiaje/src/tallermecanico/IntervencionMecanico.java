package tallermecanico;

// Clase asociación reificada (Intervencion - Mecanico)
public class IntervencionMecanico {

	private final Intervencion intervencion;
	private final Mecanico mecanico;
	private double horasTrabajadas;
	private double tarifaHora;
	private String tareaRealizada;

	public IntervencionMecanico(Intervencion intervencion, Mecanico mecanico,
								double horasTrabajadas, double tarifaHora, String tareaRealizada) {
		//Multiplicidad IntervencionMecanico: intervencion [1]
		assert intervencion != null : "Multiplicidad IntervencionMecanico: intervencion [1] no puede ser null";
		//Multiplicidad IntervencionMecanico: mecanico [1]
		assert mecanico != null : "Multiplicidad IntervencionMecanico: mecanico [1] no puede ser null";
		//Multiplicidad IntervencionMecanico: un enlace por par (intervencion, mecanico) [0..1]
		assert !mecanico.tieneAsignacionCon(intervencion)
				: "Multiplicidad IntervencionMecanico: Ya existe un enlace IntervencionMecanico para esa intervención y mecánico";
		//(25) DatosTrabajoValidos
		assert horasTrabajadas >= 0 && tarifaHora > 0
				: "(25) DatosTrabajoValidos: horasTrabajadas >= 0 y tarifaHora > 0";
		assert intervencion.getEstado() != EstadoIntervencion.finalizada || horasTrabajadas > 0
				: "(25) DatosTrabajoValidos: si la intervención está finalizada, horasTrabajadas debe ser > 0";

		this.intervencion = intervencion;
		this.mecanico = mecanico;
		this.horasTrabajadas = horasTrabajadas;
		this.tarifaHora = tarifaHora;
		this.tareaRealizada = tareaRealizada;

		intervencion.addAsignacion(this);
		mecanico.addAsignacion(this);

		//(22) EspecialidadMecanicoCompatible
		assert mecanico.cumpleEspecialidadDeIntervenciones()
				: "(22) EspecialidadMecanicoCompatible: el vehículo de cada intervención debe coincidir con la especialidad del mecánico";
		//(23) UnicaIntervencionEnCurso
		assert mecanico.getNumeroIntervencionesEnCurso() <= 1
				: "(23) UnicaIntervencionEnCurso: el mecánico no puede tener más de 1 intervención enCurso";
		//(24) SinSolapamientoCitasActivasMecanico
		assert mecanico.sinSolapamientoCitasActivas()
				: "(24) SinSolapamientoCitasActivasMecanico: las citas activas del mecánico no se solapan";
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
		//(25) DatosTrabajoValidos
		assert horas >= 0 && this.tarifaHora > 0
				: "(25) DatosTrabajoValidos: horasTrabajadas >= 0 y tarifaHora > 0";
		assert this.intervencion.getEstado() != EstadoIntervencion.finalizada || horas > 0
				: "(25) DatosTrabajoValidos: si la intervención está finalizada, horasTrabajadas debe ser > 0";
		this.horasTrabajadas = horas;
	}

	public double getTarifaHora() {
		return this.tarifaHora;
	}

	protected void setTarifaHora(double tarifa) {
		//(25) DatosTrabajoValidos
		assert this.horasTrabajadas >= 0 && tarifa > 0
				: "(25) DatosTrabajoValidos: horasTrabajadas >= 0 y tarifaHora > 0";
		assert this.intervencion.getEstado() != EstadoIntervencion.finalizada || this.horasTrabajadas > 0
				: "(25) DatosTrabajoValidos: si la intervención está finalizada, horasTrabajadas debe ser > 0";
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
		//(18) MecanicoObligatorioSiNoPendiente
		assert this.intervencion.getEstado() == EstadoIntervencion.pendiente || this.intervencion.getMecanicos().hasMoreElements() : "(18) Una intervención que no está pendiente debe tener al menos un mecánico";
	}

}
// ++++ FIN DE BLOQUE DE CÓDIGO GENERADO POR IA ++++
