package tallermecanico;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// ++++ COMIENZO DE BLOQUE DE CÓDIGO GENERADO POR IA ++++
/**
 * Invariantes USE: EspecialidadMecanicoCompatible, UnicaIntervencionEnCurso,
 * SinSolapamientoCitasActivasMecanico.
 *
 * La clase asociación IntervencionMecanico está reificada: el mecánico guarda
 * sus asignaciones [0..*] y la clase IntervencionMecanico mantiene la
 * consistencia de ambos extremos.
 */
public class Mecanico extends Empleado {

	private final TipoVehiculo especialidad;
	private final List<IntervencionMecanico> asignaciones = new ArrayList<>();

	public Mecanico(String dni, String nombre, String apellidos, String telefono, String correoElectronico,
					int antiguedad, double salario, TipoVehiculo especialidad) {
		super(dni, nombre, apellidos, telefono, correoElectronico, antiguedad, salario);
		this.especialidad = especialidad;
		comprobarInvariantes();
	}

	public TipoVehiculo getEspecialidad() {
		return this.especialidad;
	}

	public List<IntervencionMecanico> getAsignaciones() {
		return Collections.unmodifiableList(this.asignaciones);
	}

	/** Rol "intervenciones" del modelo USE (navegación a través de la clase asociación). */
	public List<Intervencion> getIntervenciones() {
		List<Intervencion> resultado = new ArrayList<>();
		for (IntervencionMecanico im : this.asignaciones) {
			resultado.add(im.getIntervencion());
		}
		return Collections.unmodifiableList(resultado);
	}

	/** Solo la invoca IntervencionMecanico (visibilidad de paquete). */
	void addAsignacion(IntervencionMecanico im) {
		this.asignaciones.add(im);
	}

	/** Solo la invoca IntervencionMecanico (visibilidad de paquete). */
	void removeAsignacion(IntervencionMecanico im) {
		this.asignaciones.remove(im);
	}

	@Override
	void comprobarInvariantes() {
		super.comprobarInvariantes();
		// TODO assert: EspecialidadMecanicoCompatible, UnicaIntervencionEnCurso,
		//              SinSolapamientoCitasActivasMecanico
	}

}
// ++++ FIN DE BLOQUE DE CÓDIGO GENERADO POR IA ++++
