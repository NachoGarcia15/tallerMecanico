package tallermecanico;

// ++++ COMIENZO DE BLOQUE DE CÓDIGO DE IA MODIFICADO ++++
// Autoría
//   Sergio: 90 %
//	 IA: 10%
//   La totalidad del código generado por IA ha sido revisado por Sergio

// Estado concreto: la cita está cancelada.
// Transiciones permitidas: reprogramar -> Programada
public class Cancelada extends EstadoCita {

	// cancelada -> programada
	@Override
	protected void reprogramar(Cita cita) {
		cita.cambiarEstado(new Programada());
		assert citaAhoraProgramada(cita) : "Post citaAhoraProgramada: la cita debe estar programada, pero está " + cita.getEstado();
	}

	@Override
	public boolean estaCancelada() {
		return true;
	}

	@Override
	public String toString() {
		return "cancelada";
	}


	// POSTs

	private boolean citaAhoraProgramada(Cita cita) {
		return cita.estaProgramada();
	}
}
// ++++ FIN DE BLOQUE DE CÓDIGO DE IA MODIFICADO ++++
