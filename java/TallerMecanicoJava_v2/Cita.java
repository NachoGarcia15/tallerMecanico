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
	public Cita(ZonaTrabajo zona, Vehiculo vehiculo, Factura factura, Collection<Intervencion> intervenciones, Integer inicio, Integer finEstimado, Integer duracionEstimada, String motivo, EstadoCita estado) {
		this.zona = zona;
		this.vehiculo = vehiculo;
		this.factura = factura;
		this.intervenciones = intervenciones;
		this.inicio = inicio;
		this.finEstimado = finEstimado;
		this.duracionEstimada = duracionEstimada;
		this.motivo = motivo;
		this.estado = estado;
	}

	public Factura getFactura() { return factura; }

	public Integer getDuracionEstimada() {
		return this.duracionEstimada;
	}

	public EstadoCita getEstado() {
		return this.estado;
	}

	public void programar() {
		if (this.estado == EstadoCita.completada) {
			throw new IllegalStateException("No se puede programar una cita que ya está completada.");
		}
		this.estado = EstadoCita.programada;
	}

	public void cancelar() {
		if (this.estado == EstadoCita.completada || this.estado == EstadoCita.cancelada) {
			throw new IllegalStateException("No se puede cancelar una cita completada o ya cancelada.");
		}
		this.estado = EstadoCita.cancelada;
	}

	public void iniciar() {
		if (this.estado != EstadoCita.programada) {
			throw new IllegalStateException("Solo se puede iniciar una cita programada.");
		}
		this.estado = EstadoCita.enCurso;
	}

	public void completar() {
		if (this.estado != EstadoCita.enCurso) {
			throw new IllegalStateException("Solo se puede completar una cita en curso.");
		}
		this.estado = EstadoCita.completada;
	}

	public List<Intervencion> getIntervenciones() {
		return intervenciones.stream().toList();
	}

}