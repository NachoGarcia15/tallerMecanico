package tallermecanico;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// ++++ COMIENZO DE BLOQUE DE CÓDIGO GENERADO POR IA ++++
/**
 * Asociación VehiculosCliente: Cliente [1] propietario -- Vehiculo [1..*] vehiculos.
 *
 * Multiplicidad 1..*: un cliente no puede existir sin vehículos y un vehículo no
 * puede existir sin propietario. Para romper el ciclo, el constructor de Cliente
 * recibe los datos de su PRIMER vehículo y lo crea él mismo; así el cliente
 * tiene al menos un vehículo desde el primer momento. Los demás vehículos se
 * crean con new Vehiculo(..., cliente).
 *
 * No hay removeVehiculo(): un vehículo no puede quedarse sin propietario [1].
 */
public class Cliente extends Usuario {

	private String direccion;
	private final List<Vehiculo> vehiculos = new ArrayList<>();

	public Cliente(String dni, String nombre, String apellidos, String telefono, String correoElectronico,
				   String direccion,
				   String matricula, String marca, String modelo, int anio, int kilometraje, TipoVehiculo tipo) {
		super(dni, nombre, apellidos, telefono, correoElectronico);
		this.direccion = direccion;
		new Vehiculo(matricula, marca, modelo, anio, kilometraje, tipo, this); // se añade a this.vehiculos
		comprobarInvariantes();
	}

	public String getDireccion() {
		return this.direccion;
	}

	public void setDireccion(String direccion) {
		this.direccion = direccion;
		comprobarInvariantes();
	}

	public List<Vehiculo> getVehiculos() {
		return Collections.unmodifiableList(this.vehiculos);
	}

	/** Solo la invoca el constructor de Vehiculo (visibilidad de paquete). */
	void addVehiculo(Vehiculo vehiculo) {
		this.vehiculos.add(vehiculo);
	}

	/**
	 * Atributo derivado moroso: tiene alguna factura no pagada del todo
	 * emitida hace más de 30 días.
	 */
	public boolean isMoroso(Clock clock) {
		for (Vehiculo v : this.vehiculos) {
			for (Cita c : v.getCitas()) {
				Factura f = c.getFactura();
				if (f != null && f.getEstadoPago() != EstadoPago.pagada
						&& clock.getNow() - f.getFechaEmision() > 30) {
					return true;
				}
			}
		}
		return false;
	}

	@Override
	void comprobarInvariantes() {
		super.comprobarInvariantes();
		// TODO assert multiplicidad: vehiculos [1..*]
	}

}
// ++++ FIN DE BLOQUE DE CÓDIGO GENERADO POR IA ++++
