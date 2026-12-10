package tallermecanico;

// ++++ COMIENZO DE BLOQUE DE CÓDIGO GENERADO POR IA ++++
/**
 * Reificación de la clase asociación DetalleRepuesto (Reparacion -- Repuesto).
 * Como indica el Tema 5, la clase asociación es la que mantiene la
 * consistencia: el constructor se añade a los dos extremos y eliminar() se
 * quita de ambos.
 *
 * Invariantes USE: DatosDetalleRepuestoValidos.
 * Además, la clase asociación de USE admite como máximo un enlace por cada
 * par (reparación, repuesto); en Java hay que comprobarlo explícitamente.
 *
 * precioUnitarioAplicado se copia del repuesto al crear el detalle (requisitos:
 * "el precio por unidad aplicado en ese momento") y ya no cambia aunque cambie
 * el precio del repuesto.
 */
public class DetalleRepuesto {

	private final Reparacion reparacion;
	private final Repuesto repuesto;
	private int cantidad;
	private final double precioUnitarioAplicado;

	public DetalleRepuesto(Reparacion reparacion, Repuesto repuesto, int cantidad) {
		// TODO assert multiplicidad: reparacion [1] y repuesto [1] (no null)
		// TODO assert: no existe ya un DetalleRepuesto para este par (reparacion, repuesto)
		this.reparacion = reparacion;
		this.repuesto = repuesto;
		this.cantidad = cantidad;
		this.precioUnitarioAplicado = repuesto.getPrecioUnitario();
		reparacion.addDetalle(this);
		repuesto.addDetalle(this);
		comprobarInvariantes();
		reparacion.comprobarInvariantes();
		repuesto.comprobarInvariantes();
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

	public void setCantidad(int cantidad) {
		this.cantidad = cantidad;
		comprobarInvariantes();
		this.repuesto.comprobarInvariantes();
	}

	public double getPrecioUnitarioAplicado() {
		return this.precioUnitarioAplicado;
	}

	/** Atributo derivado subtotal = cantidad * precioUnitarioAplicado. */
	public double getSubtotal() {
		return this.cantidad * this.precioUnitarioAplicado;
	}

	/** Elimina el enlace de los dos extremos. */
	public void eliminar() {
		this.reparacion.removeDetalle(this);
		this.repuesto.removeDetalle(this);
		this.reparacion.comprobarInvariantes();
		this.repuesto.comprobarInvariantes();
	}

	void comprobarInvariantes() {
		// TODO assert: DatosDetalleRepuestoValidos
	}

}
// ++++ FIN DE BLOQUE DE CÓDIGO GENERADO POR IA ++++
