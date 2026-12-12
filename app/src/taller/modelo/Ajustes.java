package taller.modelo;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Properties;

/** Preferencias de la aplicación (no forman parte de los datos del taller). */
public final class Ajustes {

	private static Path fichero;
	private static final Properties props = new Properties();

	private Ajustes() {
	}

	public static void cargar(Path dir) {
		fichero = dir.resolve("ajustes.properties");
		props.clear();
		if (Files.exists(fichero)) {
			try (Reader r = Files.newBufferedReader(fichero, StandardCharsets.UTF_8)) {
				props.load(r);
			} catch (IOException ignorada) {
				// se usan los valores por defecto
			}
		}
	}

	private static void guardar() {
		if (fichero == null) {
			return;
		}
		try {
			Files.createDirectories(fichero.getParent());
			try (Writer w = Files.newBufferedWriter(fichero, StandardCharsets.UTF_8)) {
				props.store(w, "Ajustes de Rodaje - Gestion de taller");
			}
		} catch (IOException ignorada) {
			// no es crítico
		}
	}

	public static boolean temaOscuro() {
		return "oscuro".equals(props.getProperty("tema", "claro"));
	}

	public static void setTemaOscuro(boolean oscuro) {
		props.setProperty("tema", oscuro ? "oscuro" : "claro");
		guardar();
	}

	public static boolean fechasReales() {
		return !"dia".equals(props.getProperty("fechas", "real"));
	}

	public static void setFechasReales(boolean reales) {
		props.setProperty("fechas", reales ? "real" : "dia");
		guardar();
	}

	public static LocalDate fechaBase() {
		try {
			return LocalDate.parse(props.getProperty("fechaBase", "2026-11-02"));
		} catch (RuntimeException e) {
			return LocalDate.of(2026, 11, 2);
		}
	}

	public static void setFechaBase(LocalDate fecha) {
		props.setProperty("fechaBase", fecha.toString());
		guardar();
	}

	public static int alertasVistas() {
		try {
			return Integer.parseInt(props.getProperty("alertasVistas", "0"));
		} catch (NumberFormatException e) {
			return 0;
		}
	}

	public static void setAlertasVistas(int n) {
		props.setProperty("alertasVistas", Integer.toString(n));
		guardar();
	}

	/** Zoom de la interfaz (1 = 100 %). */
	public static double zoom() {
		return decimal("zoom", 1.0);
	}

	public static void setZoom(double z) {
		props.setProperty("zoom", Double.toString(z));
		guardar();
	}

	/** Escala que aplica el sistema operativo a la pantalla (medida con el zoom al 100 %). */
	public static double escalaSistema() {
		return decimal("escalaSistema", 1.0);
	}

	public static void setEscalaSistema(double e) {
		props.setProperty("escalaSistema", Double.toString(e));
		guardar();
	}

	private static double decimal(String clave, double defecto) {
		try {
			double v = Double.parseDouble(props.getProperty(clave, Double.toString(defecto)));
			return v > 0.3 && v < 5 ? v : defecto;
		} catch (NumberFormatException e) {
			return defecto;
		}
	}
}
