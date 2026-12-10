public class IntervencionMecanico {

	Mecanico mecanico;
	Intervencion intervencion;
	private float horasTrabajadas;
	private float tarifaHora;
	private String tareaRealizada;
	private float subtotal;

	/**
	 * 
	 * @param horasTrabajadas
	 * @param tarifaHora
	 * @param tareaRealizada
	 * @param mecanico
	 * @param intervencion
	 */
	public IntervencionMecanico(float horasTrabajadas, float tarifaHora, String tareaRealizada, Mecanico mecanico, Intervencion intervencion) {
		this.horasTrabajadas = horasTrabajadas;
		this.tarifaHora = tarifaHora;
		this.tareaRealizada = tareaRealizada;
		this.mecanico = mecanico;
		this.intervencion = intervencion;
	}

	public float getSubtotal() {
		return this.subtotal;
	}

}