public abstract class Intervencion {

	Cita cita;
	Jefe supervisor;
	private String descripcion;
	private EstadoIntervencion estado;
	private float costeManoObra;

	public Intervencion(String descripcion, Cita cita) {
		if (cita == null) {
			throw new IllegalArgumentException("La intervención debe estar asociada a una cita.");
		}
		this.descripcion = descripcion;
		this.cita = cita;
		this.estado = EstadoIntervencion.pendiente;
		this.costeManoObra = 0f;
	}

	public String getDescripcion() {return this.descripcion; }

	public EstadoIntervencion getEstado() {
		return this.estado;
	}

	public float getCosteManoObra() {
		return this.costeManoObra;
	}

	public void iniciar() {
		if (this.estado != EstadoIntervencion.pendiente) {
			throw new IllegalStateException("Solo se puede iniciar una intervención pendiente.");
		}
		this.estado = EstadoIntervencion.enCurso;
	}

	public void finalizar() {
		if (this.estado != EstadoIntervencion.enCurso) {
			throw new IllegalStateException("Solo se puede finalizar una intervención en curso.");
		}
		this.estado = EstadoIntervencion.finalizada;
	}

}