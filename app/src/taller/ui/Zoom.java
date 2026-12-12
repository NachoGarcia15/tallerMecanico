package taller.ui;

import java.awt.GraphicsEnvironment;
import java.awt.Toolkit;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import javax.swing.Timer;

import taller.modelo.Ajustes;

/**
 * Zoom de toda la interfaz. Se aplica como la escala de pantalla de Java (todo se ve nítido y más grande), por lo que
 * al cambiarlo la aplicación se vuelve a abrir al momento en la misma sección.
 */
public final class Zoom {

	public static final double[] NIVELES = { 0.9, 1.0, 1.1, 1.25, 1.4, 1.5, 1.75 };
	/** Tamaño mínimo (en píxeles de la interfaz) para el que está pensada la ventana. */
	private static final int ANCHO_MIN = 1180, ALTO_MIN = 700;

	private Zoom() {
	}

	/** Debe llamarse antes de crear cualquier ventana (con los ajustes ya cargados). */
	public static void aplicarAlArrancar() {
		double z = Ajustes.zoom();
		if (Math.abs(z - 1.0) > 0.001) {
			double escala = Ajustes.escalaSistema() * z;
			System.setProperty("sun.java2d.uiScale.enabled", "true");
			System.setProperty("sun.java2d.uiScale", String.format(Locale.ROOT, "%.4f", escala));
		}
	}

	/** Con el zoom al 100 % se anota la escala real del sistema para poder multiplicarla después. */
	public static void medirSistema() {
		if (Math.abs(Ajustes.zoom() - 1.0) > 0.001) {
			return;
		}
		double e = escalaActual();
		if (Math.abs(e - Ajustes.escalaSistema()) > 0.001) {
			Ajustes.setEscalaSistema(e);
		}
	}

	private static double escalaActual() {
		try {
			return GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice().getDefaultConfiguration()
					.getDefaultTransform().getScaleX();
		} catch (RuntimeException e) {
			return 1.0;
		}
	}

	public static double actual() {
		return Ajustes.zoom();
	}

	/** Niveles que caben en la pantalla actual sin que la ventana quede demasiado pequeña. */
	public static List<Double> permitidos() {
		java.awt.Dimension d = Toolkit.getDefaultToolkit().getScreenSize();
		double fisicoAncho = d.width * escalaActual(), fisicoAlto = d.height * escalaActual();
		double base = Ajustes.escalaSistema();
		List<Double> r = new ArrayList<>();
		for (double n : NIVELES) {
			boolean cabe = fisicoAncho / (base * n) >= ANCHO_MIN && fisicoAlto / (base * n) >= ALTO_MIN;
			if (n <= 1.0 || cabe || Math.abs(n - actual()) < 0.001) {
				r.add(n);
			}
		}
		return r;
	}

	public static String texto(double z) {
		return Math.round(z * 100) + " %";
	}

	/** Paso siguiente (+1) o anterior (-1) entre los niveles permitidos; 0 vuelve al 100 %. */
	public static void paso(int dir) {
		if (dir == 0) {
			cambiar(1.0);
			return;
		}
		List<Double> ns = permitidos();
		double z = actual();
		int i = 0;
		for (int k = 0; k < ns.size(); k++) {
			if (Math.abs(ns.get(k) - z) < 0.001) {
				i = k;
			}
		}
		int j = Math.max(0, Math.min(ns.size() - 1, i + dir));
		if (j == i) {
			Toasts.info("Zoom " + texto(z), dir > 0 ? "Es el tamaño máximo que cabe en esta pantalla."
					: "Es el tamaño mínimo.");
			return;
		}
		cambiar(ns.get(j));
	}

	/** Guarda el nuevo zoom y reabre la aplicación en la sección actual. */
	public static void cambiar(double z) {
		double antes = actual();
		if (Math.abs(z - antes) < 0.001) {
			return;
		}
		Ajustes.setZoom(z);
		Toasts.info("Zoom " + texto(z), "Reabriendo la aplicación con el nuevo tamaño…");
		Timer t = new Timer(450, e -> {
			try {
				relanzar();
				System.exit(0);
			} catch (Exception ex) {
				Ajustes.setZoom(antes);
				Toasts.error("No se pudo aplicar el zoom", "Cierra y vuelve a abrir la aplicación para verlo.");
			}
		});
		t.setRepeats(false);
		t.start();
	}

	private static void relanzar() throws java.io.IOException {
		List<String> cmd = new ArrayList<>();
		String exe = System.getProperty("jpackage.app-path");
		String seccion = Ctx.nav != null && Ctx.nav.seccionActual() != null ? Ctx.nav.seccionActual() : "inicio";
		if (exe != null && new File(exe).exists()) {
			cmd.add(exe);
		} else {
			String bin = System.getProperty("java.home") + File.separator + "bin" + File.separator;
			File javaw = new File(bin + "javaw.exe");
			cmd.add(javaw.exists() ? javaw.getPath() : bin + "java");
			cmd.add("-ea");
			cmd.add("-Dfile.encoding=UTF-8");
			String datos = System.getProperty("taller.datos");
			if (datos != null) {
				cmd.add("-Dtaller.datos=" + datos);
			}
			cmd.add("-cp");
			cmd.add(System.getProperty("java.class.path"));
			cmd.add("taller.App");
		}
		cmd.add("--sin-intro");
		cmd.add("--seccion=" + seccion);
		new ProcessBuilder(cmd).inheritIO().start();
	}
}
