public abstract class Intervencion {

	Cita cita;
	Jefe supervisor;
	private String descripcion;
	private EstadoIntervencion estado;
	private Real costeManoObra;

	public EstadoIntervencion getEstado() {
		return this.estado;
	}

	public Real getCosteManoObra() {
		return this.costeManoObra;
	}

	public void iniciar() {
		// TODO - implement Intervencion.iniciar
		throw new UnsupportedOperationException();
	}

	public void finalizar() {
		// TODO - implement Intervencion.finalizar
		throw new UnsupportedOperationException();
	}

}