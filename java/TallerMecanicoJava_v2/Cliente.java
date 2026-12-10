import java.util.*;

public class Cliente extends Usuario {

	Collection<Vehiculo> vehiculos;
	private String direccion;
	private Boolean moroso;

	/**
	 * 
	 * @param dni
	 * @param nombre
	 * @param apellidos
	 * @param telefono
	 * @param correoElectronico
	 * @param direccion
	 * @param vehiculos
	 */
	public Cliente(String dni, String nombre, String apellidos, String telefono,
				   String correoElectronico, String direccion, List<Vehiculo> vehiculos) {
		super(dni, nombre, apellidos, telefono, correoElectronico);
		if (vehiculos == null || vehiculos.isEmpty()) {
			throw new IllegalArgumentException("Un cliente debe tener al menos un vehículo.");
		}
		this.direccion = direccion;
		this.vehiculos = new ArrayList<>(vehiculos);
	}

	/**
	 * 
	 * @param direccion
	 */
	public void setDireccion(String direccion) {
		this.direccion = direccion;
	}

	public Boolean isMoroso(Clock clock) {
		if (vehiculos == null) {
			return false;
		}

		int tiempoActual = clock.getNow();

		return vehiculos.stream()
				.filter(Objects::nonNull)
				.flatMap(v -> v.getCitas().stream())
				.filter(Objects::nonNull)
				.map(Cita::getFactura)
				.filter(Objects::nonNull)
				.anyMatch(f -> f.getEstadoPago() != EstadoPago.pagada
						&& (tiempoActual - f.getFechaEmision()) > 30);
	}

	public List<Vehiculo> getVehiculos() {
		return vehiculos.stream().toList();
	}

}