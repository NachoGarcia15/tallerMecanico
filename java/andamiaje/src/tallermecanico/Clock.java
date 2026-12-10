package tallermecanico;

// ++++ COMIENZO DE BLOQUE DE CÓDIGO GENERADO POR IA ++++
import java.util.ArrayList;
import java.util.List;

public class Clock {

	private static final List<Clock> instancias = new ArrayList<>(); // Clock.allInstances()

	private int now;

	public Clock(int now) {
		// TODO (2) assert TiempoNoNegativo: now >= 0
		this.now = now;
		instancias.add(this);
		// TODO (1) assert SingletonClock: Clock.allInstances()->size() = 1
	}

	public int getNow() {
		return this.now;
	}

	protected void setNow(int now) {
		// TODO (2) assert TiempoNoNegativo: now >= 0
		this.now = now;
	}

	public void avanzar(int dias) {
		setNow(this.now + dias);
	}

}
// ++++ FIN DE BLOQUE DE CÓDIGO GENERADO POR IA ++++
