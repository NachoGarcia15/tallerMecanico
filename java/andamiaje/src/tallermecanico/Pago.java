package tallermecanico;

// ++++ COMIENZO DE BLOQUE DE CÓDIGO GENERADO POR IA ++++
public class Pago {

	private final int fechaPago;
	private final double importe;
	private final MetodoPago metodoPago;
	private final Factura factura;

	public Pago(int fechaPago, double importe, MetodoPago metodoPago, Factura factura) {
		//Multiplicidad PagosFactura: factura [1]
		assert factura != null : "Multiplicidad PagosFactura: factura [1] no puede ser null";
		//(34) ImportePagoPositivo
		assert importe > 0 : "(34) ImportePagoPositivo: el importe del pago debe ser mayor que 0";

		this.fechaPago = fechaPago;
		this.importe = importe;
		this.metodoPago = metodoPago;
		this.factura = factura;
		factura.addPago(this);

		//(35) FechaPagoValida
		assert fechaPago >= factura.getFechaEmision()
				: "(35) FechaPagoValida: fechaPago debe ser >= factura.fechaEmision";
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
