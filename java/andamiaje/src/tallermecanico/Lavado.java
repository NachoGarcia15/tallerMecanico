package tallermecanico;

// ++++ COMIENZO DE BLOQUE DE CÓDIGO GENERADO POR IA ++++
public class Lavado extends Intervencion {

	private final TipoLavado tipoLavado;

	public Lavado(String descripcion, Cita cita, TipoLavado tipoLavado) {
		super(descripcion, cita);
		this.tipoLavado = tipoLavado;
		comprobarInvariantes();
		cita.comprobarInvariantes();
	}

	public TipoLavado getTipoLavado() {
		return this.tipoLavado;
	}

}
// ++++ FIN DE BLOQUE DE CÓDIGO GENERADO POR IA ++++
