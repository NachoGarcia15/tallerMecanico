public class Reparacion extends Intervencion {

	Revision revisionOrigen;
	private String averia;
	private GravedadAveria gravedad;

	public GravedadAveria getGravedad() {
		return this.gravedad;
	}

	/**
	 * 
	 * @param descripcion
	 * @param cita
	 * @param averia
	 * @param gravedad
	 */
	public Reparacion(String descripcion, Cita cita, String averia, GravedadAveria gravedad) {
		// TODO - implement Reparacion.Reparacion
		throw new UnsupportedOperationException();
	}

}