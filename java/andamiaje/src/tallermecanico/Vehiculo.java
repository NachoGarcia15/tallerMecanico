package tallermecanico;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// ++++ COMIENZO DE BLOQUE DE CÓDIGO GENERADO POR IA ++++
/**
 * Invariantes USE: MatriculaUnica, DatosVehiculoValidos,
 * SinSolapamientoCitasVehiculo, UnicaCitaEnCursoPorVehiculo.
 *
 * Asociaciones:
 *  - VehiculosCliente: propietario [1]. Se fija en el constructor y no cambia.
 *  - CitasVehiculo: citas [0..*]. Las añade el constructor de Cita.
 */
public class Vehiculo {

	/** Equivalente a Vehiculo.allInstances() de OCL (para MatriculaUnica). */
	private static final List<Vehiculo> instancias = new ArrayList<>();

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
		// TODO assert multiplicidad: propietario [1] (propietario != null)
		this.matricula = matricula;
		this.marca = marca;
		this.modelo = modelo;
		this.anio = anio;
		this.kilometraje = kilometraje;
		this.tipo = tipo;
		this.propietario = propietario;
		propietario.addVehiculo(this);
		instancias.add(this);
		comprobarInvariantes();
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

	public void setKilometraje(int kilometraje) {
		this.kilometraje = kilometraje;
		comprobarInvariantes();
	}

	public TipoVehiculo getTipo() {
		return this.tipo;
	}

	public Cliente getPropietario() {
		return this.propietario;
	}

	public List<Cita> getCitas() {
		return Collections.unmodifiableList(this.citas);
	}

	/** Solo la invoca el constructor de Cita (visibilidad de paquete). */
	void addCita(Cita cita) {
		this.citas.add(cita);
	}

	void comprobarInvariantes() {
		// TODO assert: MatriculaUnica, DatosVehiculoValidos,
		//              SinSolapamientoCitasVehiculo, UnicaCitaEnCursoPorVehiculo
	}

}
// ++++ FIN DE BLOQUE DE CÓDIGO GENERADO POR IA ++++
