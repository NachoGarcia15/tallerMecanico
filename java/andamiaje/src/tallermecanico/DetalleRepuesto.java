package tallermecanico;

// ++++ COMIENZO DE BLOQUE DE CÓDIGO GENERADO POR IA ++++
// Clase asociación reificada (Reparacion -- Repuesto)
public class DetalleRepuesto {

	private final Reparacion reparacion;
	private final Repuesto repuesto;
	private int cantidad;
	private final double precioUnitarioAplicado;

	public DetalleRepuesto(Reparacion reparacion, Repuesto repuesto, int cantidad) {
		// TODO (M) assert multiplicidad DetalleRepuesto: reparacion [1]
		// TODO (M) assert multiplicidad DetalleRepuesto: repuesto [1]
		// TODO (par) assert: un solo enlace por par (Reparacion, Repuesto)
		// TODO (29) assert DatosDetalleRepuestoValidos: cantidad > 0 and precioUnitarioAplicado >= 0
		this.reparacion = reparacion;
		this.repuesto = repuesto;
		this.cantidad = cantidad;
		this.precioUnitarioAplicado = repuesto.getPrecioUnitario(); // precio del momento: no cambia después
		reparacion.addDetalle(this);
		repuesto.addDetalle(this);
		// TODO (28) assert StockComprometidoNoSuperaDisponible: unidades de detalles con reparación pendiente y cita no cancelada <= repuesto.stock
	}

	public Reparacion getReparacion() {
		return this.reparacion;
	}

	public Repuesto getRepuesto() {
		return this.repuesto;
	}

	public int getCantidad() {
		return this.cantidad;
	}

	protected void setCantidad(int cantidad) {
		// TODO (29) assert DatosDetalleRepuestoValidos: cantidad > 0 and precioUnitarioAplicado >= 0
		this.cantidad = cantidad;
		// TODO (28) assert StockComprometidoNoSuperaDisponible: unidades de detalles con reparación pendiente y cita no cancelada <= repuesto.stock
	}

	public double getPrecioUnitarioAplicado() {
		return this.precioUnitarioAplicado;
	}

	// Derivado: cantidad * precioUnitarioAplicado
	public double getSubtotal() {
		return this.cantidad * this.precioUnitarioAplicado;
	}

	// Quita el enlace de los dos extremos
	public void eliminar() {
		this.reparacion.removeDetalle(this);
		this.repuesto.removeDetalle(this);
	}

}
// ++++ FIN DE BLOQUE DE CÓDIGO GENERADO POR IA ++++
