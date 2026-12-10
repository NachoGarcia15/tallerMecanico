import java.util.*;

public class Factura {

	Cita cita;
	Collection<Pago> pagos;
	private String numero;
	private Integer fechaEmision;
	private float iva;
	private float baseImponible;
	private float importeTotal;
	private float totalPagado;
	private EstadoPago estadoPago;

	/**
	 * 
	 * @param numero
	 * @param fechaEmision
	 * @param iva
	 * @param cita
	 */
	public Factura(String numero, Integer fechaEmision, float iva, Cita cita) {
		this.numero = numero;
		this.fechaEmision = fechaEmision;
		this.iva = iva;
		this.cita = cita;
	}

	public Integer getFechaEmision() {
		return this.fechaEmision;
	}

	public float getBaseImponible() {
		return this.baseImponible;
	}

	public float getImporteTotal() {
		return this.importeTotal;
	}

	public float getTotalPagado() {
		return this.totalPagado;
	}

	public EstadoPago getEstadoPago() {
		return this.estadoPago;
	}

	public List<Pago> getPagos() { return pagos.stream().toList(); }

}