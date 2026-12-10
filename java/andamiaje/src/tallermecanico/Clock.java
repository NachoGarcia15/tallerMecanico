package tallermecanico;

import java.util.ArrayList;
import java.util.List;

// ++++ COMIENZO DE BLOQUE DE CÓDIGO GENERADO POR IA ++++
/**
 * Reloj del sistema (1 unidad = 1 día).
 * Invariantes USE: SingletonClock, TiempoNoNegativo.
 *
 * Versión SIN patrones: la unicidad (SingletonClock) se comprueba con un
 * registro estático de instancias (equivalente a Clock.allInstances() de OCL).
 * En la fase de patrones se sustituirá por el patrón Singular.
 */
public class Clock {

	/** Equivalente a Clock.allInstances() de OCL (para SingletonClock). */
	private static final List<Clock> instancias = new ArrayList<>();

	private int now;

	public Clock(int now) {
		this.now = now;
		instancias.add(this);
		comprobarInvariantes();
	}

	public int getNow() {
		return this.now;
	}

	public void setNow(int now) {
		this.now = now;
		comprobarInvariantes();
	}

	/** Avanza el reloj el número de días indicado. */
	public void avanzar(int dias) {
		setNow(this.now + dias);
	}

	void comprobarInvariantes() {
		// TODO assert: SingletonClock, TiempoNoNegativo
	}

}
// ++++ FIN DE BLOQUE DE CÓDIGO GENERADO POR IA ++++
