package tallermecanico;

public class Clock {

	private static Clock ejemplar;

	private int now;

	private Clock() {
		this.now = 0;
	}

	//(1) SingletonClock: garantizado por el constructor privado y ejemplar()
	public static Clock ejemplar() {
		if (ejemplar == null) {
			ejemplar = new Clock();
		}
		return ejemplar;
	}

	public int getNow() {
		return this.now;
	}

	protected void setNow(int now) {
		//(2) TiempoNoNegativo
		assert now >= 0 : "(2) El tiempo no puede ser negativo";
		this.now = now;
	}

	public void avanzar(int dias) {
		assert dias >= 0 : "Pre avanzar: el reloj no puede retroceder";
		setNow(this.now + dias);
	}

}
