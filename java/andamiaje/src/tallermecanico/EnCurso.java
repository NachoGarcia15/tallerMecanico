package tallermecanico;

// ++++ COMIENZO DE BLOQUE DE CÓDIGO DE IA MODIFICADO ++++
// Autoría
//   Sergio: 80 %
// 	 IA: 20%
//   La totalidad del código generado por IA ha sido revisado por Sergio

// Estado concreto: la cita está en curso.
// Transiciones permitidas: completar -> Completada
public class EnCurso extends EstadoCita {

	// enCurso -> completada
	@Override
	protected void completar(Cita cita) {
		assert puedeCompletarCita(cita) : "Pre puedeCompletarCita: todas las intervenciones de la cita deben estar finalizadas";
		cita.cambiarEstado(new Completada());
		assert citaAhoraCompletada(cita) : "Post citaAhoraCompletada: la cita debe estar completada, pero está " + cita.getEstado();
	}

	@Override
	public boolean esActiva() {
		return true;
	}

	@Override
	public boolean estaEnCurso() {
		return true;
	}

	@Override
	public String toString() {
		return "enCurso";
	}


	// PREs

	private boolean puedeCompletarCita(Cita cita) {
		return cita.todasIntervencionesEn(EstadoIntervencion.finalizada);
	}


	// POSTs

	private boolean citaAhoraCompletada(Cita cita) {
		return cita.estaCompletada();
	}
}
// ++++ FIN DE BLOQUE DE CÓDIGO DE IA MODIFICADO ++++
