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
	public Cliente(String dni, String nombre, String apellidos, String telefono, String correoElectronico, String direccion, List<Vehiculo> vehiculos) {
		// TODO - implement Cliente.Cliente
		throw new UnsupportedOperationException();
	}

	/**
	 * 
	 * @param direccion
	 */
	public void setDireccion(String direccion) {
		this.direccion = direccion;
	}

	public Boolean isMoroso() {
		// TODO - implement Cliente.isMoroso
		throw new UnsupportedOperationException();
	}

	public List<Vehiculo> getVehiculos() {
		// TODO - implement Cliente.getVehiculos
		throw new UnsupportedOperationException();
	}

}