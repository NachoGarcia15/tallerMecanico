import java.util.*;

public class Vehiculo {

	Cliente propietario;
	Collection<Cita> citas;
	private String matricula;
	private String marca;
	private String modelo;
	private Integer anio;
	private Integer kilometraje;
	private TipoVehiculo tipo;

	/**
	 * 
	 * @param matricula
	 * @param marca
	 * @param modelo
	 * @param anio
	 * @param kilometraje
	 * @param tipo
	 * @param propietario
	 */
	public Vehiculo(String matricula, String marca, String modelo, Integer anio, Integer kilometraje, TipoVehiculo tipo, Cliente propietario) {
		// TODO - implement Vehiculo.Vehiculo
		throw new UnsupportedOperationException();
	}

	public String getMatricula() {
		return this.matricula;
	}

	/**
	 * 
	 * @param kilometraje
	 */
	public void setKilometraje(Integer kilometraje) {
		this.kilometraje = kilometraje;
	}

	public TipoVehiculo getTipo() {
		return this.tipo;
	}

	public List<Cita> getCitas() {
		// TODO - implement Vehiculo.getCitas
		throw new UnsupportedOperationException();
	}

}