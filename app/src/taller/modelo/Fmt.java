package taller.modelo;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;

/** Formatos numéricos en español. */
public final class Fmt {

	private static final DecimalFormatSymbols SIM = DecimalFormatSymbols.getInstance(Fechas.ES);
	private static final DecimalFormat EUR = new DecimalFormat("#,##0.00", SIM);
	private static final DecimalFormat EUR0 = new DecimalFormat("#,##0", SIM);
	private static final DecimalFormat DEC = new DecimalFormat("#,##0.##", SIM);
	private static final DecimalFormat ENT = new DecimalFormat("#,##0", SIM);

	static {
		EUR.setGroupingSize(3);
		EUR.setGroupingUsed(true);
	}

	private Fmt() {
	}

	public static String eur(double v) {
		return EUR.format(redondear(v)) + " €";
	}

	public static String eurCorto(double v) {
		return Math.abs(v) >= 10000 ? EUR0.format(v) + " €" : eur(v);
	}

	public static String num(double v) {
		return DEC.format(v);
	}

	public static String ent(long v) {
		return ENT.format(v);
	}

	public static String horas(double h) {
		return DEC.format(h) + " h";
	}

	public static String km(int km) {
		return ENT.format(km) + " km";
	}

	public static String pct(double v) {
		return DEC.format(v) + " %";
	}

	public static double redondear(double v) {
		return Math.round(v * 100.0) / 100.0;
	}

	public static String plural(int n, String singular, String plural) {
		return n + " " + (n == 1 ? singular : plural);
	}

	/** Acepta "12,5", "12.5", "1.234,5" y "12 €". */
	public static double parseDecimal(String texto) {
		String s = texto == null ? "" : texto.trim().replace("€", "").replace(" ", "");
		if (s.isEmpty()) {
			throw new NumberFormatException("vacío");
		}
		if (s.contains(",")) {
			s = s.replace(".", "").replace(',', '.');
		} else if (s.matches("-?\\d{1,3}(\\.\\d{3})+")) {
			s = s.replace(".", "");
		}
		return Double.parseDouble(s);
	}

	public static String capitalizar(String s) {
		if (s == null || s.isEmpty()) {
			return s;
		}
		return Character.toUpperCase(s.charAt(0)) + s.substring(1);
	}
}
