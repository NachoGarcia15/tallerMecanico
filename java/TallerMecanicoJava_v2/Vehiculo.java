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
		this.matricula = matricula;
		this.marca = marca;
		this.modelo = modelo;
		this.anio = anio;
		this.kilometraje = kilometraje;
		this.tipo = tipo;
		this.propietario = propietario;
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
		if (citas == null) return List.of();
		return citas.stream().toList();
	}

}