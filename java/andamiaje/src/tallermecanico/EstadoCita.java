package tallermecanico;

// ++++ COMIENZO DE BLOQUE DE CÓDIGO DE IA MODIFICADO ++++
// Autoría
//   IA: 55 %
//	 Sergio: 45%
//   La totalidad del código generado por IA ha sido revisado por Sergio

// Patrón State: estado abstracto de una Cita.
// Por defecto ninguna transición está permitida: cada subclase sobrescribe
// solo las transiciones que admite desde su estado.
public abstract class EstadoCita {

	protected void iniciar(Cita cita) {
		assert false : "Transición no permitida: no se puede iniciar una cita " + this;
	}

	protected void cancelar(Cita cita) {
		assert false : "Transición no permitida: no se puede cancelar una cita " + this;
	}

	protected void completar(Cita cita) {
		assert false : "Transición no permitida: no se puede completar una cita " + this;
	}

	protected void reprogramar(Cita cita) {
		assert false : "Transición no permitida: no se puede reprogramar una cita " + this;
	}

	// Consultas de estado: por defecto falsas, cada subclase activa la suya

	public boolean esActiva() {
		return false;
	}

	public boolean estaProgramada() {
		return false;
	}

	public boolean estaEnCurso() {
		return false;
	}

	public boolean estaCancelada() {
		return false;
	}

	public boolean estaCompletada() {
		return false;
	}

	// Nombre del estado, usado en los mensajes de los asserts y al imprimir
	@Override
	public abstract String toString();
}
// ++++ FIN DE BLOQUE DE CÓDIGO DE IA MODIFICADO ++++
