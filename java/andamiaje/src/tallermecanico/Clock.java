package tallermecanico;

import java.util.ArrayList;
import java.util.List;

public class Clock {

	private static final List<Clock> instancias = new ArrayList<>(); // Clock.allInstances()

	private int now;

	public Clock(int now) {
		//(2) TiempoNoNegativo
		assert now >= 0 : "(2) El tiempo no puede ser negativo";
		this.now = now;
		// //// COMIENZO DE BLOQUE DE CÓDIGO DE IA MODIFICADO ////
		instancias.add(this);
		// //// FIN DE BLOQUE DE CÓDIGO DE IA MODIFICADO ////
		//(1) SingletonClock
		assert instancias.size() == 1 : "(1) Solo puede existir una instancia de Clock";
	}

	public int getNow() {
		return this.now;
	}

	protected void setNow(int now) {
		//(2) TiempoNoNegativo
		assert now >= 0 : "(2) El tiempo no puede ser negativo";
		this.now = now;
	}

	// //// COMIENZO DE BLOQUE DE CÓDIGO DE IA MODIFICADO ////
	public void avanzar(int dias) {
		setNow(this.now + dias);
	}
	// //// FIN DE BLOQUE DE CÓDIGO DE IA MODIFICADO ////

}
