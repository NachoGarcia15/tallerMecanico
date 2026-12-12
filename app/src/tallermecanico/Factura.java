package tallermecanico;

// ++++ COMIENZO DE BLOQUE DE CÓDIGO GENERADO POR IA ++++
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;
import java.util.Objects;

import static java.util.Collections.enumeration;

public class Factura {

	private static final List<Factura> instancias = new ArrayList<>(); // Factura.allInstances()

	private final String numero;
	private final int fechaEmision;
	private final double iva;
	private final Cita cita;
	private final List<Pago> pagos = new ArrayList<>();

	public Factura(String numero, int fechaEmision, double iva, Cita cita) {
		//Multiplicidad FacturacionCita: cita [1]
		assert cita != null : "Multiplicidad FacturacionCita: cita [1] no puede ser null";
		//(32) IvaValido
		assert iva >= 0 && iva <= 100 : "(32) IvaValido: el IVA debe estar entre 0 y 100";

		this.numero = numero;
		this.fechaEmision = fechaEmision;
		this.iva = iva;
		this.cita = cita;
		cita.setFactura(this);
		instancias.add(this);

		//(30) NumeroFacturaUnico
		assert numeroUnico() : "(30) NumeroFacturaUnico: ya existe una Factura con ese número";
		//(31) FechaEmisionPosteriorFinCita
		assert fechaEmision > cita.getFinEstimado()
				: "(31) FechaEmisionPosteriorFinCita: fechaEmision debe ser mayor que finEstimado de la cita";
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
		assert pago != null : "Pre pagoDefinido: El pago no puede ser null";
		this.pagos.add(pago);
		//(33) SumaPagosNoSuperaTotal
		assert getTotalPagado() <= getImporteTotal() + 0.01
				: "(33) SumaPagosNoSuperaTotal: totalPagado supera importeTotal + 0.01";
	}

	private boolean numeroUnico() {
		long count = instancias.stream()
				.filter(f -> Objects.equals(f.numero, this.numero))
				.count();
		return count == 1;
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
			} else if (i instanceof Lavado) {
				total += ((Lavado) i).getCosteTotal();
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
