import java.util.*;

public class Cita {

	ZonaTrabajo zona;
	Vehiculo vehiculo;
	Factura factura;
	Collection<Intervencion> intervenciones;
	private Integer inicio;
	private Integer finEstimado;
	private Integer duracionEstimada;
	private String motivo;
	private EstadoCita estado;

	/**
	 * 
	 * @param inicio
	 * @param finEstimado
	 * @param motivo
	 * @param estado
	 * @param vehiculo
	 * @param zona
	 * @param intervenciones
	 */
	public Cita(Integer inicio, Integer finEstimado, String motivo, EstadoCita estado, Vehiculo vehiculo, ZonaTrabajo zona, List<Intervencion> intervenciones) {
		// TODO - implement Cita.Cita
		throw new UnsupportedOperationException();
	}

	public Integer getDuracionEstimada() {
		return this.duracionEstimada;
	}

	public EstadoCita getEstado() {
		return this.estado;
	}

	public void programar() {
		// TODO - implement Cita.programar
		throw new UnsupportedOperationException();
	}

	public void cancelar() {
		// TODO - implement Cita.cancelar
		throw new UnsupportedOperationException();
	}

	public void iniciar() {
		// TODO - implement Cita.iniciar
		throw new UnsupportedOperationException();
	}

	public void completar() {
		// TODO - implement Cita.completar
		throw new UnsupportedOperationException();
	}

	public List<Intervencion> getIntervenciones() {
		// TODO - implement Cita.getIntervenciones
		throw new UnsupportedOperationException();
	}

}