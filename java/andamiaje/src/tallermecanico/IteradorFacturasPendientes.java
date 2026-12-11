package tallermecanico;

import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;

public class IteradorFacturasPendientes implements Iterador<Factura> {

	private final List<Factura> pendientes = new ArrayList<>();
	private int posicionActual;

	protected IteradorFacturasPendientes(Cliente cliente) {
		assert cliente != null : "Pre crearIterador: el cliente no puede ser null";
		// Facturas no pagadas del todo de todas las citas de todos los vehículos del cliente
		Enumeration<Vehiculo> vehiculos = cliente.getVehiculos();
		while (vehiculos.hasMoreElements()) {
			Enumeration<Cita> citas = vehiculos.nextElement().getCitas();
			while (citas.hasMoreElements()) {
				Factura f = citas.nextElement().getFactura();
				if (f != null && f.getEstadoPago() != EstadoPago.pagada) {
					this.pendientes.add(f);
				}
			}
		}
		this.posicionActual = 0;
	}

	@Override
	public boolean hayMas() {
		return this.posicionActual < this.pendientes.size();
	}

	@Override
	public Factura siguiente() {
		assert hayMas() : "Pre siguiente: no quedan facturas pendientes por recorrer";
		Factura f = this.pendientes.get(this.posicionActual);
		this.posicionActual++;
		return f;
	}

}
