package tallermecanico;

// ++++ COMIENZO DE BLOQUE DE CÓDIGO GENERADO POR IA ++++
public class Pago {

	private final int fechaPago;
	private final double importe;
	private final MetodoPago metodoPago;
	private final Factura factura;

	public Pago(int fechaPago, double importe, MetodoPago metodoPago, Factura factura) {
		// TODO (M) assert multiplicidad PagosFactura: factura [1]
		// TODO (34) assert ImportePagoPositivo: importe > 0
		this.fechaPago = fechaPago;
		this.importe = importe;
		this.metodoPago = metodoPago;
		this.factura = factura;
		factura.addPago(this);
		// TODO (35) assert FechaPagoValida: fechaPago >= factura.fechaEmision
	}

	public int getFechaPago() {
		return this.fechaPago;
	}

	public double getImporte() {
		return this.importe;
	}

	public MetodoPago getMetodoPago() {
		return this.metodoPago;
	}

	public Factura getFactura() {
		return this.factura;
	}

}
// ++++ FIN DE BLOQUE DE CÓDIGO GENERADO POR IA ++++
