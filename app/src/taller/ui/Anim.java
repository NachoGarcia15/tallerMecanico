package taller.ui;

import java.awt.Component;

import javax.swing.Timer;

/** Motor de animaciones mínimo basado en javax.swing.Timer (60 fps). */
public final class Anim {

	public interface Cuadro {
		void en(double t);
	}

	public static boolean activas = true;

	private Anim() {
	}

	/** Anima de 0 a 1 durante 'ms' con easing out-cubic. */
	public static Timer animar(int ms, Cuadro cuadro, Runnable fin) {
		return animar(ms, 0, cuadro, fin, Anim::salida);
	}

	public static Timer animar(int ms, int retraso, Cuadro cuadro, Runnable fin,
			java.util.function.DoubleUnaryOperator easing) {
		if (!activas || ms <= 0) {
			cuadro.en(1);
			if (fin != null) {
				fin.run();
			}
			return null;
		}
		final long[] inicio = { -1 };
		Timer timer = new Timer(15, null);
		timer.addActionListener(e -> {
			long ahora = System.nanoTime();
			if (inicio[0] < 0) {
				inicio[0] = ahora;
			}
			double t = Math.min(1.0, (ahora - inicio[0]) / 1_000_000.0 / ms);
			cuadro.en(easing.applyAsDouble(t));
			if (t >= 1.0) {
				timer.stop();
				if (fin != null) {
					fin.run();
				}
			}
		});
		timer.setInitialDelay(Math.max(0, retraso));
		cuadro.en(0);
		timer.start();
		return timer;
	}

	public static double salida(double t) {
		double u = 1 - t;
		return 1 - u * u * u;
	}

	public static double entradaSalida(double t) {
		return t < 0.5 ? 4 * t * t * t : 1 - Math.pow(-2 * t + 2, 3) / 2;
	}

	public static double rebote(double t) {
		double c1 = 1.70158, c3 = c1 + 1;
		return 1 + c3 * Math.pow(t - 1, 3) + c1 * Math.pow(t - 1, 2);
	}

	public static double lineal(double t) {
		return t;
	}

	/** Valor que persigue suavemente a su objetivo (hover, foco, indicadores). */
	public static final class Valor {
		private double actual, objetivo;
		private final Component comp;
		private final double factor;
		private Timer timer;

		public Valor(Component comp, double inicial) {
			this(comp, inicial, 0.22);
		}

		public Valor(Component comp, double inicial, double factor) {
			this.comp = comp;
			this.actual = inicial;
			this.objetivo = inicial;
			this.factor = factor;
		}

		public double get() {
			return actual;
		}

		public void fijar(double v) {
			actual = v;
			objetivo = v;
			if (timer != null) {
				timer.stop();
			}
			comp.repaint();
		}

		public void ir(double v) {
			objetivo = v;
			if (!activas) {
				fijar(v);
				return;
			}
			if (timer == null) {
				timer = new Timer(15, e -> {
					actual += (objetivo - actual) * factor;
					if (Math.abs(objetivo - actual) < 0.002) {
						actual = objetivo;
						timer.stop();
					}
					comp.repaint();
				});
			}
			if (!timer.isRunning()) {
				timer.start();
			}
		}
	}
}
