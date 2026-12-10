import java.util.*;

public class Factura {

	Cita cita;
	Collection<Pago> pagos;
	private String numero;
	private Integer fechaEmision;
	private Real iva;
	private Real baseImponible;
	private Real importeTotal;
	private Real totalPagado;
	private EstadoPago estadoPago;

	/**
	 * 
	 * @param numero
	 * @param fechaEmision
	 * @param iva
	 * @param cita
	 */
	public Factura(String numero, Integer fechaEmision, Real iva, Cita cita) {
		// TODO - implement Factura.Factura
		throw new UnsupportedOperationException();
	}

	public Integer getFechaEmision() {
		return this.fechaEmision;
	}

	public Real getBaseImponible() {
		return this.baseImponible;
	}

	public Real getImporteTotal() {
		return this.importeTotal;
	}

	public Real getTotalPagado() {
		return this.totalPagado;
	}

	public EstadoPago getEstadoPago() {
		return this.estadoPago;
	}

	public List<Pago> getPagos() {
		// TODO - implement Factura.getPagos
		throw new UnsupportedOperationException();
	}

}