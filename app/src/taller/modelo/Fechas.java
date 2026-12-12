package taller.modelo;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.Locale;

/**
 * El reloj del dominio cuenta días enteros. Aquí se traducen a fechas reales
 * (día 0 = fecha base de los ajustes) o se muestran como "Día N".
 */
public final class Fechas {

	public static final Locale ES = Locale.of("es", "ES");
	private static final String[] MESES_CORTOS = { "ene", "feb", "mar", "abr", "may", "jun", "jul", "ago", "sep",
			"oct", "nov", "dic" };

	private Fechas() {
	}

	public static LocalDate fecha(int dia) {
		return Ajustes.fechaBase().plusDays(dia);
	}

	public static boolean reales() {
		return Ajustes.fechasReales();
	}

	/** "lun 14 dic" o "Día 14". */
	public static String corta(int dia) {
		if (!reales()) {
			return "Día " + dia;
		}
		LocalDate f = fecha(dia);
		return diaSemanaCorto(dia) + " " + f.getDayOfMonth() + " " + MESES_CORTOS[f.getMonthValue() - 1];
	}

	/** "14 dic 2026" o "Día 14". */
	public static String media(int dia) {
		if (!reales()) {
			return "Día " + dia;
		}
		LocalDate f = fecha(dia);
		return f.getDayOfMonth() + " " + MESES_CORTOS[f.getMonthValue() - 1] + " " + f.getYear();
	}

	/** "lunes, 14 de diciembre de 2026" o "Día 14". */
	public static String larga(int dia) {
		if (!reales()) {
			return "Día " + dia;
		}
		LocalDate f = fecha(dia);
		String ds = f.getDayOfWeek().getDisplayName(TextStyle.FULL, ES);
		String mes = f.getMonth().getDisplayName(TextStyle.FULL_STANDALONE, ES);
		return ds + ", " + f.getDayOfMonth() + " de " + mes + " de " + f.getYear();
	}

	/** "14/12/2026" o "Día 14". */
	public static String numerica(int dia) {
		if (!reales()) {
			return "Día " + dia;
		}
		LocalDate f = fecha(dia);
		return String.format("%02d/%02d/%d", f.getDayOfMonth(), f.getMonthValue(), f.getYear());
	}

	public static String diaSemanaCorto(int dia) {
		String s = fecha(dia).getDayOfWeek().getDisplayName(TextStyle.SHORT, ES).replace(".", "");
		return s.length() > 3 ? s.substring(0, 3) : s;
	}

	public static String mesCorto(int dia) {
		return MESES_CORTOS[fecha(dia).getMonthValue() - 1];
	}

	public static String mesLargo(int dia) {
		LocalDate f = fecha(dia);
		String m = f.getMonth().getDisplayName(TextStyle.FULL_STANDALONE, ES);
		return Character.toUpperCase(m.charAt(0)) + m.substring(1) + " " + f.getYear();
	}

	public static boolean finDeSemana(int dia) {
		if (!reales()) {
			return false;
		}
		DayOfWeek d = fecha(dia).getDayOfWeek();
		return d == DayOfWeek.SATURDAY || d == DayOfWeek.SUNDAY;
	}

	/** Intervalo [inicio, fin) de una cita: "lun 14 dic → mié 16 dic". */
	public static String rango(int inicio, int fin) {
		return corta(inicio) + " → " + corta(fin);
	}

	public static String duracion(int dias) {
		return dias == 1 ? "1 día" : dias + " días";
	}

	/** "hace 3 días", "hoy", "en 2 días". */
	public static String relativa(int dia, int hoy) {
		int d = dia - hoy;
		if (d == 0) {
			return "hoy";
		}
		if (d == 1) {
			return "mañana";
		}
		if (d == -1) {
			return "ayer";
		}
		return d > 0 ? "en " + d + " días" : "hace " + (-d) + " días";
	}

	public static int anio(int dia) {
		return fecha(dia).getYear();
	}
}
