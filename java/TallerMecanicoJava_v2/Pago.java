public class Pago {

	Factura factura;
	private Integer fechaPago;
	private float importe;
	private MetodoPago metodoPago;

	/**
	 * 
	 * @param fechaPago
	 * @param importe
	 * @param metodoPago
	 * @param factura
	 */
	public Pago(Integer fechaPago, float importe, MetodoPago metodoPago, Factura factura) {
		this.fechaPago = fechaPago;
		this.importe = importe;
		this.metodoPago = metodoPago;
		this.factura = factura;
	}

	public float getImporte() {
		return this.importe;
	}

	public MetodoPago getMetodoPago() {
		return this.metodoPago;
	}

	public Factura getFactura() {
		return this.factura;
	}

}