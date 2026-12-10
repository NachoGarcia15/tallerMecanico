package tallermecanico;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// ++++ COMIENZO DE BLOQUE DE CÓDIGO GENERADO POR IA ++++
/**
 * Invariantes USE: NumeroFacturaUnico, FechaEmisionPosteriorFinCita, IvaValido,
 * SumaPagosNoSuperaTotal.
 *
 * Asociaciones:
 *  - FacturacionCita: cita [1]. Se fija en el constructor, que además enlaza
 *    la factura en la cita (cita.factura [0..1]).
 *  - PagosFactura (composición): pagos [0..*]. Los añade el constructor de Pago.
 *
 * baseImponible, importeTotal, totalPagado y estadoPago son derivados: se
 * calculan en sus getters, igual que en USE, y no se guardan.
 */
public class Factura {

	/** Equivalente a Factura.allInstances() de OCL (para NumeroFacturaUnico). */
	private static final List<Factura> instancias = new ArrayList<>();

	private final String numero;
	private final int fechaEmision;
	private final double iva;
	private final Cita cita;
	private final List<Pago> pagos = new ArrayList<>();

	public Factura(String numero, int fechaEmision, double iva, Cita cita) {
		// TODO assert multiplicidad: cita [1] (cita != null)
		this.numero = numero;
		this.fechaEmision = fechaEmision;
		this.iva = iva;
		this.cita = cita;
		cita.setFactura(this);
		instancias.add(this);
		comprobarInvariantes();
		cita.comprobarInvariantes();
	}

	public String getNumero() {
		return this.numero;
	}

	public int getFechaEmision() {
		return this.fechaEmision;
	}

	public double getIva() {
		return this.iva;
	}

	public Cita getCita() {
		return this.cita;
	}

	public List<Pago> getPagos() {
		return Collections.unmodifiableList(this.pagos);
	}

	/** Solo la invoca el constructor de Pago (visibilidad de paquete). */
	void addPago(Pago pago) {
		this.pagos.add(pago);
	}

	/** Mano de obra de todas las intervenciones + repuestos de las reparaciones. */
	public double getBaseImponible() {
		double total = 0.0;
		for (Intervencion i : this.cita.getIntervenciones()) {
			total += i.getCosteManoObra();
			if (i instanceof Reparacion) {
				for (DetalleRepuesto d : ((Reparacion) i).getDetalles()) {
					total += d.getSubtotal();
				}
			}
		}
		return total;
	}

	public double getImporteTotal() {
		return getBaseImponible() * (1.0 + this.iva / 100.0);
	}

	public double getTotalPagado() {
		double total = 0.0;
		for (Pago p : this.pagos) {
			total += p.getImporte();
		}
		return total;
	}

	/** Misma definición (y misma tolerancia de 0.005) que en USE. */
	public EstadoPago getEstadoPago() {
		double importeTotal = getImporteTotal();
		double totalPagado = getTotalPagado();
		if (importeTotal <= 0.0 || totalPagado >= importeTotal - 0.005) {
			return EstadoPago.pagada;
		} else if (totalPagado <= 0.0) {
			return EstadoPago.pendiente;
		} else {
			return EstadoPago.parcial;
		}
	}

	void comprobarInvariantes() {
		// TODO assert: NumeroFacturaUnico, FechaEmisionPosteriorFinCita, IvaValido,
		//              SumaPagosNoSuperaTotal
	}

}
// ++++ FIN DE BLOQUE DE CÓDIGO GENERADO POR IA ++++
