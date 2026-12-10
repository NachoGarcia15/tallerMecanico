package tallermecanico;

// ++++ COMIENZO DE BLOQUE DE CÓDIGO GENERADO POR IA ++++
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
		// TODO (M) assert multiplicidad VehiculosCliente: propietario [1]
		// TODO (6) assert DatosVehiculoValidos: anio >= 1900 and kilometraje >= 0
		this.matricula = matricula;
		this.marca = marca;
		this.modelo = modelo;
		this.anio = anio;
		this.kilometraje = kilometraje;
		this.tipo = tipo;
		this.propietario = propietario;
		propietario.addVehiculo(this);
		instancias.add(this);
		// TODO (5) assert MatriculaUnica: Vehiculo.allInstances()->isUnique(v | v.matricula)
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
		// TODO (6) assert DatosVehiculoValidos: anio >= 1900 and kilometraje >= 0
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
		// TODO (7) assert SinSolapamientoCitasVehiculo: citas activas (programada/enCurso) no se solapan
		// TODO (8) assert UnicaCitaEnCursoPorVehiculo: citas->select(estado = enCurso)->size() <= 1
	}

}
// ++++ FIN DE BLOQUE DE CÓDIGO GENERADO POR IA ++++
