package tallermecanico;

// ++++ COMIENZO DE BLOQUE DE CÓDIGO GENERADO POR IA ++++
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;

import static java.util.Collections.enumeration;

public class Factura {

	private static final List<Factura> instancias = new ArrayList<>(); // Factura.allInstances()

	private final String numero;
	private final int fechaEmision;
	private final double iva;
	private final Cita cita;
	private final List<Pago> pagos = new ArrayList<>();

	public Factura(String numero, int fechaEmision, double iva, Cita cita) {
		// TODO (M) assert multiplicidad FacturacionCita: cita [1]
		// TODO (32) assert IvaValido: iva >= 0 and iva <= 100
		this.numero = numero;
		this.fechaEmision = fechaEmision;
		this.iva = iva;
		this.cita = cita;
		cita.setFactura(this);
		instancias.add(this);
		// TODO (30) assert NumeroFacturaUnico: Factura.allInstances()->isUnique(f | f.numero)
		// TODO (31) assert FechaEmisionPosteriorFinCita: fechaEmision > cita.finEstimado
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

	public Enumeration<Pago> getPagos() {
		return enumeration(this.pagos);
	}

	protected void addPago(Pago pago) {
		this.pagos.add(pago);
		// TODO (33) assert SumaPagosNoSuperaTotal: totalPagado <= importeTotal + 0.01
	}

	// Derivado: mano de obra de todas las intervenciones + repuestos de las reparaciones
	public double getBaseImponible() {
		double total = 0.0;
		Enumeration<Intervencion> intervenciones = this.cita.getIntervenciones();
		while (intervenciones.hasMoreElements()) {
			Intervencion i = intervenciones.nextElement();
			total += i.getCosteManoObra();
			if (i instanceof Reparacion) {
				Enumeration<DetalleRepuesto> detalles = ((Reparacion) i).getDetalles();
				while (detalles.hasMoreElements()) {
					total += detalles.nextElement().getSubtotal();
				}
			}
		}
		return total;
	}

	// Derivado: baseImponible * (1 + iva / 100)
	public double getImporteTotal() {
		return getBaseImponible() * (1.0 + this.iva / 100.0);
	}

	// Derivado: suma de los importes de los pagos
	public double getTotalPagado() {
		double total = 0.0;
		for (Pago p : this.pagos) {
			total += p.getImporte();
		}
		return total;
	}

	// Derivado: misma definición (y tolerancia de 0.005) que en USE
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

}
// ++++ FIN DE BLOQUE DE CÓDIGO GENERADO POR IA ++++
