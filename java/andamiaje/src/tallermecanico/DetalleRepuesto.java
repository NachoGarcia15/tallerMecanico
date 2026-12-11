package tallermecanico;

// Clase asociación reificada (Reparacion - Repuesto)
public class DetalleRepuesto {

	private final Reparacion reparacion;
	private final Repuesto repuesto;
	private int cantidad;
	private final double precioUnitarioAplicado;

	public DetalleRepuesto(Reparacion reparacion, Repuesto repuesto, int cantidad) {
		assert reparacion != null : "(M) Multiplicidad DetalleRepuesto: reparacion [1] no puede ser null";
		assert repuesto != null : "(M) Multiplicidad DetalleRepuesto: repuesto [1] no puede ser null";
		assert !repuesto.tieneDetallePara(reparacion)
				: "(par) Ya existe un DetalleRepuesto para esa reparación y repuesto";
		assert cantidad > 0 && repuesto.getPrecioUnitario() >= 0
				: "(29) DatosDetalleRepuestoValidos: cantidad > 0 y precioUnitarioAplicado >= 0";

		this.reparacion = reparacion;
		this.repuesto = repuesto;
		this.cantidad = cantidad;
		this.precioUnitarioAplicado = repuesto.getPrecioUnitario();

		reparacion.addDetalle(this);
		repuesto.addDetalle(this);

		assert repuesto.getUnidadesComprometidas() <= repuesto.getStock()
				: "(28) StockComprometidoNoSuperaDisponible: unidades comprometidas superan el stock del repuesto";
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
		assert cantidad > 0 && this.precioUnitarioAplicado >= 0
				: "(29) DatosDetalleRepuestoValidos: cantidad > 0 y precioUnitarioAplicado >= 0";
		this.cantidad = cantidad;
		assert this.repuesto.getUnidadesComprometidas() <= this.repuesto.getStock()
				: "(28) StockComprometidoNoSuperaDisponible: unidades comprometidas superan el stock del repuesto";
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
