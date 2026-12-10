public class DetalleRepuesto {

	Reparacion reparacion;
	Repuesto repuesto;
	private Integer cantidad;
	private float precioUnitarioAplicado;
	private float subtotal;

	/**
	 * 
	 * @param cantidad
	 * @param precioUnitarioAplicado
	 * @param reparacion
	 * @param repuesto
	 */
	public DetalleRepuesto(Integer cantidad, float precioUnitarioAplicado, Reparacion reparacion, Repuesto repuesto) {
		this.cantidad = cantidad;
		this.precioUnitarioAplicado = precioUnitarioAplicado;
		this.reparacion = reparacion;
		this.repuesto = repuesto;
	}

	public float getSubtotal() {
		return this.subtotal;
	}

}