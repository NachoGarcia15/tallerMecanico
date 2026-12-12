package taller.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;
import java.util.function.DoubleFunction;

import javax.swing.JComponent;

/** Gráficos ligeros y animados: columnas (1–2 series apiladas) y barras horizontales. */
public final class Graficos {

	private Graficos() {
	}

	/** Paleta categórica fría validada (ranura 1 azul, ranura 2 turquesa), por modo. */
	public static Color serie(int i) {
		boolean o = Tema.oscuro();
		return switch (i) {
			case 0 -> o ? new Color(0x6D8BFF) : new Color(0x2F5BD9);
			default -> o ? new Color(0x1FADC2) : new Color(0x14A3B8);
		};
	}

	/** Columna con extremo de datos redondeado (4 px) y base recta. */
	static java.awt.Shape columna(double x, double y, double w, double h, boolean redondear) {
		double r = redondear ? Math.min(4, Math.min(w / 2, h)) : 0;
		Path2D.Double p = new Path2D.Double();
		p.moveTo(x, y + h);
		p.lineTo(x, y + r);
		p.quadTo(x, y, x + r, y);
		p.lineTo(x + w - r, y);
		p.quadTo(x + w, y, x + w, y + r);
		p.lineTo(x + w, y + h);
		p.closePath();
		return p;
	}

	static java.awt.Shape barraH(double x, double y, double w, double h) {
		double r = Math.min(4, Math.min(h / 2, w));
		Path2D.Double p = new Path2D.Double();
		p.moveTo(x, y);
		p.lineTo(x + w - r, y);
		p.quadTo(x + w, y, x + w, y + r);
		p.lineTo(x + w, y + h - r);
		p.quadTo(x + w, y + h, x + w - r, y + h);
		p.lineTo(x, y + h);
		p.closePath();
		return p;
	}

	static double techo(double max) {
		if (max <= 0) {
			return 1;
		}
		double e = Math.pow(10, Math.floor(Math.log10(max)));
		double[] pasos = { 1, 2, 2.5, 5, 10 };
		for (double s : pasos) {
			if (s * e >= max) {
				return s * e;
			}
		}
		return 10 * e;
	}

	// ======================================================================
	/** Columnas por categoría; con dos series se apilan (con hueco de 2 px). */
	public static final class Columnas extends JComponent {
		private final List<String> etiquetas;
		private final List<String> subetiquetas;
		private final List<double[]> valores;
		private final String[] series;
		private final DoubleFunction<String> formato, formatoEje;
		private double progreso = 0;
		private int hover = -1;
		private int alto = 260;

		public Columnas(List<String> etiquetas, List<String> subetiquetas, List<double[]> valores, String[] series,
				DoubleFunction<String> formato, DoubleFunction<String> formatoEje) {
			this.etiquetas = etiquetas;
			this.subetiquetas = subetiquetas;
			this.valores = valores;
			this.series = series;
			this.formato = formato;
			this.formatoEje = formatoEje;
			setToolTipText("");
			MouseAdapter ma = new MouseAdapter() {
				@Override
				public void mouseMoved(MouseEvent e) {
					int i = indice(e.getX());
					if (i != hover) {
						hover = i;
						repaint();
					}
				}

				@Override
				public void mouseExited(MouseEvent e) {
					hover = -1;
					repaint();
				}
			};
			addMouseListener(ma);
			addMouseMotionListener(ma);
			Anim.animar(800, 80, t -> {
				progreso = t;
				repaint();
			}, null, Anim::salida);
		}

		public Columnas alto(int a) {
			this.alto = a;
			return this;
		}

		private static final int IZQ = 56, ABAJO = 44, ARRIBA = 40;

		private int indice(int mx) {
			int n = etiquetas.size();
			if (n == 0) {
				return -1;
			}
			double banda = (getWidth() - IZQ - 8) / (double) n;
			int i = (int) ((mx - IZQ) / banda);
			return mx < IZQ || i < 0 || i >= n ? -1 : i;
		}

		@Override
		public String getToolTipText(MouseEvent e) {
			int i = indice(e.getX());
			if (i < 0) {
				return null;
			}
			StringBuilder sb = new StringBuilder("<html><b>" + etiquetas.get(i) + "</b>");
			double tot = 0;
			for (int s = 0; s < series.length; s++) {
				sb.append("<br>").append(series[s]).append(": ").append(formato.apply(valores.get(i)[s]));
				tot += valores.get(i)[s];
			}
			if (series.length > 1) {
				sb.append("<br>Total: ").append(formato.apply(tot));
			}
			return sb.append("</html>").toString();
		}

		@Override
		public Dimension getPreferredSize() {
			return new Dimension(300, alto);
		}

		@Override
		protected void paintComponent(Graphics g0) {
			Graphics2D g = Tema.g2(g0);
			Tema.Paleta p = Tema.p();
			int w = getWidth(), h = getHeight();
			// leyenda (2+ series)
			if (series.length > 1) {
				g.setFont(Tema.f(12.3f));
				FontMetrics fm = g.getFontMetrics();
				int x = IZQ;
				for (int s = 0; s < series.length; s++) {
					g.setColor(serie(s));
					g.fill(new RoundRectangle2D.Double(x, 8, 10, 10, 3, 3));
					g.setColor(p.textoSec);
					g.drawString(series[s], x + 16, 8 + (10 - fm.getHeight()) / 2 + fm.getAscent());
					x += 16 + fm.stringWidth(series[s]) + 22;
				}
			}
			double max = 0;
			for (double[] v : valores) {
				double s = 0;
				for (double x : v) {
					s += x;
				}
				max = Math.max(max, s);
			}
			double top = techo(max);
			double y0 = h - ABAJO, alturaPlot = y0 - ARRIBA;
			g.setFont(Tema.f(11.5f));
			FontMetrics fm = g.getFontMetrics();
			for (int k = 0; k <= 4; k++) {
				double v = top * k / 4;
				double y = y0 - alturaPlot * k / 4;
				g.setColor(Tema.alfa(p.borde, k == 0 ? 255 : 150));
				g.setStroke(new BasicStroke(1f));
				g.draw(new Line2D.Double(IZQ, y, w - 8, y));
				g.setColor(p.textoTer);
				String s = formatoEje.apply(v);
				g.drawString(s, IZQ - 10 - fm.stringWidth(s), (float) (y - fm.getHeight() / 2.0 + fm.getAscent()));
			}
			int n = etiquetas.size();
			if (n == 0) {
				g.dispose();
				return;
			}
			double banda = (w - IZQ - 8) / (double) n;
			double bw = Math.min(24, banda * 0.56);
			for (int i = 0; i < n; i++) {
				double cx = IZQ + banda * i + banda / 2;
				if (i == hover) {
					g.setColor(Tema.alfa(p.texto, p.oscuro ? 14 : 8));
					g.fill(new RoundRectangle2D.Double(cx - banda / 2 + 2, ARRIBA - 8, banda - 4, alturaPlot + 8, 8, 8));
				}
				double base = y0;
				double[] v = valores.get(i);
				int ultima = -1;
				for (int s = 0; s < v.length; s++) {
					if (v[s] > 0) {
						ultima = s;
					}
				}
				for (int s = 0; s < v.length; s++) {
					if (v[s] <= 0) {
						continue;
					}
					double hh = alturaPlot * v[s] / top * progreso;
					double gap = s > 0 && base < y0 ? 2 : 0;
					Color c = serie(s);
					if (hover >= 0 && hover != i) {
						c = Tema.mezcla(c, p.superficie, 0.35);
					}
					g.setColor(c);
					g.fill(columna(cx - bw / 2, base - hh, bw, Math.max(0, hh - gap), s == ultima));
					base -= hh;
				}
				// etiquetas del eje X
				g.setColor(i == hover ? p.texto : p.textoSec);
				g.setFont(Tema.f(11.8f));
				fm = g.getFontMetrics();
				String et = etiquetas.get(i);
				if (fm.stringWidth(et) < banda - 2 || i % Math.max(1, (int) Math.ceil(fm.stringWidth(et) / banda + 0.2)) == 0) {
					g.drawString(et, (float) (cx - fm.stringWidth(et) / 2.0), (float) (y0 + 18));
				}
				if (subetiquetas != null && i < subetiquetas.size() && subetiquetas.get(i) != null) {
					g.setColor(p.textoTer);
					g.setFont(Tema.f(10.8f));
					FontMetrics f2 = g.getFontMetrics();
					String se = subetiquetas.get(i);
					g.drawString(se, (float) (cx - f2.stringWidth(se) / 2.0), (float) (y0 + 33));
				}
			}
			g.dispose();
		}
	}

	// ======================================================================
	/** Barras horizontales con etiqueta a la izquierda y valor en el extremo. */
	public static final class BarrasH extends JComponent {
		public record Fila(String etiqueta, double valor, String texto, Color color) {
		}

		private final List<Fila> filas;
		private double progreso;
		private int hover = -1;
		private int anchoEtiqueta = 150;
		private static final int ALTO = 34;

		public BarrasH(List<Fila> filas) {
			this.filas = new ArrayList<>(filas);
			MouseAdapter ma = new MouseAdapter() {
				@Override
				public void mouseMoved(MouseEvent e) {
					int i = e.getY() / ALTO;
					i = i >= filas.size() ? -1 : i;
					if (i != hover) {
						hover = i;
						repaint();
					}
				}

				@Override
				public void mouseExited(MouseEvent e) {
					hover = -1;
					repaint();
				}
			};
			addMouseListener(ma);
			addMouseMotionListener(ma);
			Anim.animar(800, 120, t -> {
				progreso = t;
				repaint();
			}, null, Anim::salida);
		}

		public BarrasH anchoEtiqueta(int w) {
			this.anchoEtiqueta = w;
			return this;
		}

		@Override
		public Dimension getPreferredSize() {
			return new Dimension(300, Math.max(ALTO, filas.size() * ALTO));
		}

		@Override
		protected void paintComponent(Graphics g0) {
			Graphics2D g = Tema.g2(g0);
			Tema.Paleta p = Tema.p();
			double max = 0;
			for (Fila f : filas) {
				max = Math.max(max, f.valor);
			}
			if (max <= 0) {
				max = 1;
			}
			g.setFont(Tema.fs(12.5f));
			FontMetrics fmv = g.getFontMetrics();
			int anchoValor = 0;
			for (Fila f : filas) {
				anchoValor = Math.max(anchoValor, fmv.stringWidth(f.texto));
			}
			double x0 = anchoEtiqueta + 12;
			double ancho = getWidth() - x0 - anchoValor - 14;
			for (int i = 0; i < filas.size(); i++) {
				Fila f = filas.get(i);
				double y = i * ALTO;
				if (i == hover) {
					g.setColor(Tema.alfa(p.texto, p.oscuro ? 14 : 8));
					g.fill(new RoundRectangle2D.Double(0, y + 2, getWidth(), ALTO - 4, 8, 8));
				}
				g.setFont(Tema.f(12.8f));
				g.setColor(p.textoSec);
				FontMetrics fm = g.getFontMetrics();
				String et = Tabla.recortar(f.etiqueta, fm, anchoEtiqueta - 8);
				g.drawString(et, 6, (float) (y + (ALTO - fm.getHeight()) / 2.0 + fm.getAscent()));
				double bw = Math.max(f.valor > 0 ? 4 : 0, ancho * f.valor / max * progreso);
				g.setColor(p.oscuro ? p.superficieHover : Tema.mezcla(p.fondo, p.borde, 0.35));
				g.fill(new RoundRectangle2D.Double(x0, y + ALTO / 2.0 - 5, ancho, 10, 4, 4));
				if (bw > 0) {
					g.setColor(f.color);
					g.fill(barraH(x0, y + ALTO / 2.0 - 5, bw, 10));
				}
				g.setFont(Tema.fs(12.5f));
				g.setColor(p.texto);
				g.drawString(f.texto, (float) (x0 + ancho + 12),
						(float) (y + (ALTO - fmv.getHeight()) / 2.0 + fmv.getAscent()));
			}
			g.dispose();
		}
	}

	// ======================================================================
	/** Anillo de ocupación (0..1) con texto central. */
	public static final class Anillo extends JComponent {
		private final double fraccion;
		private final String texto;
		private final Tema.Tono tono;
		private double progreso;
		private final int d;

		public Anillo(double fraccion, String texto, Tema.Tono tono, int diametro) {
			this.fraccion = Math.max(0, Math.min(1, fraccion));
			this.texto = texto;
			this.tono = tono;
			this.d = diametro;
			Anim.animar(900, 100, t -> {
				progreso = t;
				repaint();
			}, null, Anim::salida);
		}

		@Override
		public Dimension getPreferredSize() {
			return new Dimension(d, d);
		}

		@Override
		protected void paintComponent(Graphics g0) {
			Graphics2D g = Tema.g2(g0);
			Tema.Paleta p = Tema.p();
			double s = 7, x = s / 2 + 1, y = s / 2 + 1, dd = d - s - 2;
			g.setStroke(new BasicStroke((float) s, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g.setColor(p.oscuro ? p.superficieHover : Tema.mezcla(p.fondo, p.borde, 0.45));
			g.draw(new java.awt.geom.Ellipse2D.Double(x, y, dd, dd));
			double ang = 360 * fraccion * progreso;
			if (ang > 0.5) {
				g.setColor(tono.fuerte());
				g.draw(new java.awt.geom.Arc2D.Double(x, y, dd, dd, 90, -ang, java.awt.geom.Arc2D.OPEN));
			}
			g.setFont(Tema.fs(d * 0.22f));
			g.setColor(p.texto);
			FontMetrics fm = g.getFontMetrics();
			g.drawString(texto, (float) ((d - fm.stringWidth(texto)) / 2.0),
					(float) ((d - fm.getHeight()) / 2.0 + fm.getAscent()));
			g.dispose();
		}
	}
}
