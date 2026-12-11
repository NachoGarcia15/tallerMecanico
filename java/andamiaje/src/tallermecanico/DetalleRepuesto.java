package tallermecanico;

// Clase asociación reificada (Reparacion - Repuesto)
public class DetalleRepuesto {

	private final Reparacion reparacion;
	private final Repuesto repuesto;
	private int cantidad;
	private final double precioUnitarioAplicado;

	public DetalleRepuesto(Reparacion reparacion, Repuesto repuesto, int cantidad) {
		//Multiplicidad DetalleRepuesto: reparacion [1]
		assert reparacion != null : "Multiplicidad DetalleRepuesto: reparacion [1] no puede ser null";
		//Multiplicidad DetalleRepuesto: repuesto [1]
		assert repuesto != null : "Multiplicidad DetalleRepuesto: repuesto [1] no puede ser null";
		//Multiplicidad DetalleRepuesto: un enlace por par (reparacion, repuesto) [0..1]
		assert !repuesto.tieneDetallePara(reparacion)
				: "Multiplicidad DetalleRepuesto: Ya existe un DetalleRepuesto para esa reparación y repuesto";
		//(29) DatosDetalleRepuestoValidos
		assert cantidad > 0 && repuesto.getPrecioUnitario() >= 0
				: "(29) DatosDetalleRepuestoValidos: cantidad > 0 y precioUnitarioAplicado >= 0";

		this.reparacion = reparacion;
		this.repuesto = repuesto;
		this.cantidad = cantidad;
		this.precioUnitarioAplicado = repuesto.getPrecioUnitario();

		reparacion.addDetalle(this);
		repuesto.addDetalle(this);

		//(28) StockComprometidoNoSuperaDisponible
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
		//(29) DatosDetalleRepuestoValidos
		assert cantidad > 0 && this.precioUnitarioAplicado >= 0
				: "(29) DatosDetalleRepuestoValidos: cantidad > 0 y precioUnitarioAplicado >= 0";
		this.cantidad = cantidad;
		//(28) StockComprometidoNoSuperaDisponible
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
