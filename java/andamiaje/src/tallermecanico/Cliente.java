package tallermecanico;

import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;

import static java.util.Collections.enumeration;

public class Cliente extends Usuario implements ColeccionIterable<Factura> {

	private String direccion;
	private final List<Vehiculo> vehiculos = new ArrayList<>();

	public Cliente(String dni, String nombre, String apellidos, String telefono, String correoElectronico,
			String direccion,
			String matricula, String marca, String modelo, int anio, int kilometraje, TipoVehiculo tipo) {
		super(dni, nombre, apellidos, telefono, correoElectronico);
		this.direccion = direccion;
		// //// COMIENZO DE BLOQUE DE CÓDIGO DE IA MODIFICADO ////
		new Vehiculo(matricula, marca, modelo, anio, kilometraje, tipo, this); // primer vehículo: se añade a
																				// this.vehiculos
		// //// FIN DE BLOQUE DE CÓDIGO DE IA MODIFICADO ////
		//Multiplicidad VehiculosCliente: vehiculos [1..*]
		assert !this.vehiculos.isEmpty() : "Multiplicidad VehiculosCliente: El cliente debe tener al menos un vehículo";
	}

	public String getDireccion() {
		return this.direccion;
	}

	protected void setDireccion(String direccion) {
		this.direccion = direccion;
	}

	public Enumeration<Vehiculo> getVehiculos() {
		return enumeration(this.vehiculos);
	}

	protected void addVehiculo(Vehiculo vehiculo) {
		this.vehiculos.add(vehiculo);
	}

	// Derivado: alguna factura no pagada del todo emitida hace más de 30 días
	public boolean isMoroso() {
		int now = Clock.ejemplar().getNow();
		Iterador<Factura> it = crearIterador();
		while (it.hayMas()) {
			if (now - it.siguiente().getFechaEmision() > 30) {
				return true;
			}
		}
		return false;
	}

	@Override
	public Iterador<Factura> crearIterador() {
		return new IteradorFacturasPendientes(this);
	}

}
