public class Pago {

	Factura factura;
	private Integer fechaPago;
	private Real importe;
	private MetodoPago metodoPago;

	/**
	 * 
	 * @param fechaPago
	 * @param importe
	 * @param metodoPago
	 * @param factura
	 */
	public Pago(Integer fechaPago, Real importe, MetodoPago metodoPago, Factura factura) {
		// TODO - implement Pago.Pago
		throw new UnsupportedOperationException();
	}

	public Real getImporte() {
		return this.importe;
	}

	public MetodoPago getMetodoPago() {
		return this.metodoPago;
	}

	public Factura getFactura() {
		return this.factura;
	}

}