public class DetalleRepuesto {

	Reparacion reparacion;
	Repuesto repuesto;
	private Integer cantidad;
	private Real precioUnitarioAplicado;
	private Real subtotal;

	/**
	 * 
	 * @param cantidad
	 * @param precioUnitarioAplicado
	 * @param reparacion
	 * @param repuesto
	 */
	public DetalleRepuesto(Integer cantidad, Real precioUnitarioAplicado, Reparacion reparacion, Repuesto repuesto) {
		// TODO - implement DetalleRepuesto.DetalleRepuesto
		throw new UnsupportedOperationException();
	}

	public Real getSubtotal() {
		return this.subtotal;
	}

}