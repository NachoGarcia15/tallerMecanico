package taller.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.font.FontRenderContext;
import java.awt.font.LineMetrics;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Texto de una línea que entiende el vocabulario del taller: las matrículas se dibujan como placas, los datos separados
 * por " · " se reparten con un filete vertical y un recuento final ("Pagos · 2") queda en segundo plano.
 */
public final class Rotulo {

	private static final Pattern MATRICULA = Pattern.compile("(?<![\\w-])\\d{4} ?[A-Z]{3}(?![\\w-])");
	private static final FontRenderContext FRC = new FontRenderContext(null, true, true);
	private static final Color BANDA = new Color(0x2C4A8C), TINTA = new Color(0x17201D);

	private enum Clase {
		TEXTO, PLACA, FILETE, HUECO, CUENTA
	}

	private record Trozo(Clase clase, String texto) {
	}

	private Rotulo() {
	}

	public static boolean esMatricula(String s) {
		return s != null && MATRICULA.matcher(s).matches();
	}

	/** True si el texto necesita algo más que una cadena corriente. */
	public static boolean compuesto(String s) {
		return s != null && (s.contains(" · ") || MATRICULA.matcher(s).find());
	}

	private static List<Trozo> trocear(String s) {
		List<Trozo> r = new ArrayList<>();
		String[] partes = s.split(" · ");
		for (int i = 0; i < partes.length; i++) {
			if (i > 0) {
				if (i == partes.length - 1 && partes[i].matches("\\d+")) {
					r.add(new Trozo(Clase.CUENTA, partes[i]));
					continue;
				}
				r.add(new Trozo(MATRICULA.matcher(partes[i - 1]).matches() ? Clase.HUECO : Clase.FILETE, ""));
			}
			Matcher m = MATRICULA.matcher(partes[i]);
			int fin = 0;
			while (m.find()) {
				if (m.start() > fin) {
					r.add(new Trozo(Clase.TEXTO, partes[i].substring(fin, m.start())));
				}
				r.add(new Trozo(Clase.PLACA, m.group()));
				fin = m.end();
			}
			if (fin < partes[i].length()) {
				r.add(new Trozo(Clase.TEXTO, partes[i].substring(fin)));
			}
		}
		return r;
	}

	private static double ancho(Trozo t, Font f) {
		return switch (t.clase) {
			case TEXTO -> medir(t.texto, f);
			case PLACA -> anchoPlaca(t.texto, altoPlaca(f));
			case FILETE -> f.getSize2D() * 1.35;
			case HUECO -> f.getSize2D() * 0.65;
			case CUENTA -> f.getSize2D() * 0.5 + medir(t.texto, f);
		};
	}

	private static double medir(String s, Font f) {
		return f.getStringBounds(s, FRC).getWidth();
	}

	public static double ancho(String s, Font f) {
		double w = 0;
		for (Trozo t : trocear(s)) {
			w += ancho(t, f);
		}
		return w;
	}

	/** Dibuja el texto con la línea base en y, recortando con puntos suspensivos lo que no quepa en max. */
	public static double pintar(Graphics2D g, String s, double x, double y, double max, Font f, Color color) {
		Tema.Paleta p = Tema.p();
		double fin = x + max;
		LineMetrics lm = f.getLineMetrics("X", FRC);
		double medio = y - lm.getAscent() * 0.34;
		List<Trozo> ts = trocear(s);
		for (int i = 0; i < ts.size(); i++) {
			Trozo t = ts.get(i);
			double w = ancho(t, f);
			if (x + w > fin + 0.6) {
				if (t.clase == Clase.TEXTO) {
					g.setFont(f);
					g.setColor(color);
					String c = Tabla.recortar(t.texto, g.getFontMetrics(), (int) (fin - x));
					if (c.length() > 1) {
						g.drawString(c, (float) x, (float) y);
					}
				}
				return fin;
			}
			switch (t.clase) {
				case TEXTO -> {
					g.setFont(f);
					g.setColor(color);
					g.drawString(t.texto, (float) x, (float) y);
				}
				case PLACA -> placa(g, t.texto, x, medio - altoPlaca(f) / 2, altoPlaca(f));
				case FILETE -> {
					if (i + 1 < ts.size() && x + w + f.getSize2D() * 2 < fin) {
						g.setColor(p.bordeFuerte);
						g.setStroke(new BasicStroke(1f));
						double h = f.getSize2D() * 0.4;
						g.draw(new Line2D.Double(x + w / 2, medio - h, x + w / 2, medio + h));
					}
				}
				case HUECO -> {
				}
				case CUENTA -> {
					g.setFont(f);
					g.setColor(p.textoTer);
					g.drawString(t.texto, (float) (x + f.getSize2D() * 0.5), (float) y);
				}
			}
			x += w;
		}
		return x;
	}

	// ------------------------------------------------------------------ placa

	private static double altoPlaca(Font f) {
		return f.getSize2D() * 1.42;
	}

	/** "1234ABC" se escribe "1234 ABC", como en la placa. */
	static String conEspacio(String m) {
		return m.matches("\\d{4}[A-Z]{3}") ? m.substring(0, 4) + " " + m.substring(4) : m;
	}

	public static double anchoPlaca(String m, double alto) {
		return medir(conEspacio(m), Tema.titular((float) (alto * 0.66))) + alto * 1.02;
	}

	/** Matrícula española: placa blanca con la banda azul a la izquierda. Devuelve su ancho. */
	public static double placa(Graphics2D g0, String m, double x, double y, double alto) {
		Graphics2D g = (Graphics2D) g0.create();
		Tema.hints(g);
		double w = anchoPlaca(m, alto), r = alto * 0.26;
		RoundRectangle2D.Double forma = new RoundRectangle2D.Double(x, y, w, alto, r, r);
		g.setColor(Tema.oscuro() ? new Color(0xE9ECEA) : Color.WHITE);
		g.fill(forma);
		double b = alto * 0.42;
		Path2D.Double banda = new Path2D.Double();
		banda.moveTo(x + b, y);
		banda.lineTo(x + r / 2, y);
		banda.quadTo(x, y, x, y + r / 2);
		banda.lineTo(x, y + alto - r / 2);
		banda.quadTo(x, y + alto, x + r / 2, y + alto);
		banda.lineTo(x + b, y + alto);
		banda.closePath();
		g.setColor(BANDA);
		g.fill(banda);
		if (alto >= 26) {
			Font e = Tema.titular((float) (alto * 0.3));
			g.setFont(e);
			g.setColor(Color.WHITE);
			g.drawString("E", (float) (x + (b - medir("E", e)) / 2), (float) (y + alto * 0.84));
		}
		g.setColor(new Color(23, 32, 29, 120));
		g.setStroke(new BasicStroke((float) Math.max(0.8, alto / 26)));
		g.draw(forma);
		Font f = Tema.titular((float) (alto * 0.66));
		g.setFont(f);
		g.setColor(TINTA);
		LineMetrics lm = f.getLineMetrics("0", FRC);
		g.drawString(conEspacio(m), (float) (x + b + alto * 0.28),
				(float) (y + alto / 2 + (lm.getAscent() - lm.getDescent()) / 2 - alto * 0.02));
		g.dispose();
		return w;
	}
}
