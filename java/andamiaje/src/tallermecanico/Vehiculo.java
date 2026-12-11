package tallermecanico;

import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;

import static java.util.Collections.enumeration;

public class Vehiculo {

	private static final List<Vehiculo> instancias = new ArrayList<>(); // Vehiculo.allInstances()

	private final String matricula;
	private final String marca;
	private final String modelo;
	private final int anio;
	private int kilometraje;
	private final TipoVehiculo tipo;
	private final Cliente propietario;
	private final List<Cita> citas = new ArrayList<>();

	public Vehiculo(String matricula, String marca, String modelo, int anio, int kilometraje,
			TipoVehiculo tipo, Cliente propietario) {

		//Multiplicidad VehiculosCliente: propietario [1]
		assert propietario != null : "Multiplicidad VehiculosCliente: El propietario no puede ser nulo";
		//(6) DatosVehiculoValidos
		assert anio >= 1900 : "(6) El año del vehículo debe ser mayor o igual a 1900";
		assert kilometraje >= 0 : "(6) El kilometraje del vehículo no puede ser negativo";

		this.matricula = matricula;
		this.marca = marca;
		this.modelo = modelo;
		this.anio = anio;
		this.kilometraje = kilometraje;
		this.tipo = tipo;
		this.propietario = propietario;
		propietario.addVehiculo(this);
		instancias.add(this);

		//(5) MatriculaUnica
		assert matriculaUnica() : "(5) Ya existe un vehículo con la matrícula " + matricula;
	}

	public String getMatricula() {
		return this.matricula;
	}

	public String getMarca() {
		return this.marca;
	}

	public String getModelo() {
		return this.modelo;
	}

	public int getAnio() {
		return this.anio;
	}

	public int getKilometraje() {
		return this.kilometraje;
	}

	protected void setKilometraje(int kilometraje) {

		//(6) DatosVehiculoValidos
		assert kilometraje >= 0 : "(6) El kilometraje del vehículo no puede ser negativo: " + kilometraje;
		this.kilometraje = kilometraje;
	}

	public TipoVehiculo getTipo() {
		return this.tipo;
	}

	public Cliente getPropietario() {
		return this.propietario;
	}

	public Enumeration<Cita> getCitas() {
		return enumeration(this.citas);
	}

	protected void addCita(Cita cita) {
		this.citas.add(cita);
		//(7) SinSolapamientoCitasVehiculo
		assert !tieneSolapamientos() : "(7) El vehículo " + matricula + " tiene citas activas que se solapan";
		//(8) UnicaCitaEnCursoPorVehiculo
		assert !tieneVariasCitasEnCurso() : "(8) El vehículo " + matricula + " tiene más de una cita en curso";

	}

	// //// COMIENZO DE BLOQUE DE CÓDIGO DE IA MODIFICADO ////
	// Métodos para comprobar restricciones

	// Basta con comparar este vehículo con los demás: antes de crearlo ya no había
	// matrículas repetidas
	private boolean matriculaUnica() {
		for (Vehiculo v : instancias) {
			if (v != this && v.matricula.equals(this.matricula)) {
				return false;
			}
		}
		return true;
	}

	// Dos citas activas se solapan si cada una empieza antes de que acabe la otra
	public boolean tieneSolapamientos() {
		for (Cita c1 : this.citas) {
			for (Cita c2 : this.citas) {
				if (c1 != c2 && esActiva(c1) && esActiva(c2)
						&& c1.getInicio() < c2.getFinEstimado() && c2.getInicio() < c1.getFinEstimado()) {
					return true;
				}
			}
		}
		return false;
	}

	public boolean tieneVariasCitasEnCurso() {
		int enCurso = 0;
		for (Cita c : this.citas) {
			if (c.getEstado() == EstadoCita.enCurso) {
				enCurso++;
			}
		}
		return enCurso > 1;
	}

	// Una cita activa es la que está programada o en curso
	private boolean esActiva(Cita cita) {
		return cita.getEstado() == EstadoCita.programada || cita.getEstado() == EstadoCita.enCurso;
	}
	// //// FIN DE BLOQUE DE CÓDIGO DE IA MODIFICADO ////
}
