package tallermecanico;

// ++++ COMIENZO DE BLOQUE DE CÓDIGO GENERADO POR IA ++++
/**
 * Invariantes USE: ImportePagoPositivo, FechaPagoValida.
 *
 * Asociación PagosFactura (composición): factura [1]. Se fija en el
 * constructor, que además añade el pago a la factura.
 */
public class Pago {

	private final int fechaPago;
	private final double importe;
	private final MetodoPago metodoPago;
	private final Factura factura;

	public Pago(int fechaPago, double importe, MetodoPago metodoPago, Factura factura) {
		// TODO assert multiplicidad: factura [1] (factura != null)
		this.fechaPago = fechaPago;
		this.importe = importe;
		this.metodoPago = metodoPago;
		this.factura = factura;
		factura.addPago(this);
		comprobarInvariantes();
		factura.comprobarInvariantes();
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

	void comprobarInvariantes() {
		// TODO assert: ImportePagoPositivo, FechaPagoValida
	}

}
// ++++ FIN DE BLOQUE DE CÓDIGO GENERADO POR IA ++++
