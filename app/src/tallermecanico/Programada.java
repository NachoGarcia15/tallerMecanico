package tallermecanico;

// ++++ COMIENZO DE BLOQUE DE CÓDIGO DE IA MODIFICADO ++++
// Autoría
//   Sergio: 80 %
//	 IA: 20%
//   La totalidad del código generado por IA ha sido revisado por Sergio

// Estado concreto: la cita está programada (estado inicial).
// Transiciones permitidas: iniciar -> EnCurso, cancelar -> Cancelada
public class Programada extends EstadoCita {

	// programada -> enCurso
	@Override
	protected void iniciar(Cita cita) {
		cita.cambiarEstado(new EnCurso());
		assert citaAhoraEnCurso(cita) : "Post citaAhoraEnCurso: la cita debe estar en curso, pero está " + cita.getEstado();
	}

	// programada -> cancelada
	@Override
	protected void cancelar(Cita cita) {
		cita.cambiarEstado(new Cancelada());
		assert citaAhoraCancelada(cita) : "Post citaAhoraCancelada: la cita debe estar cancelada y todas sus intervenciones pendientes, pero está " + cita.getEstado() + " (y / o alguna intervencion no pendiente)";
	}

	@Override
	public boolean esActiva() {
		return true;
	}

	@Override
	public boolean estaProgramada() {
		return true;
	}

	@Override
	public String toString() {
		return "programada";
	}


	// POSTs

	private boolean citaAhoraEnCurso(Cita cita) {
		return cita.estaEnCurso();
	}

	private boolean citaAhoraCancelada(Cita cita) {
		return cita.estaCancelada() && cita.todasIntervencionesEn(EstadoIntervencion.pendiente);
	}
}
// ++++ FIN DE BLOQUE DE CÓDIGO DE IA MODIFICADO ++++
