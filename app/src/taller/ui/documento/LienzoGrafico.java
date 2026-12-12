package taller.ui.documento;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Line2D;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;

/**
 * Lienzo sobre Graphics2D. Con objetivo = -1 apila todas las páginas en vertical (vista en pantalla);
 * con objetivo = n solo dibuja la página n (impresión).
 */
public class LienzoGrafico implements Lienzo {

	public static final double SEPARACION = 24;
	private final Graphics2D g;
	private final int objetivo;
	private int pagina;

	public LienzoGrafico(Graphics2D g, int objetivo) {
		this.g = g;
		this.objetivo = objetivo;
		g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
		g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
		g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
		if (objetivo < 0) {
			papel();
		}
	}

	private void papel() {
		double y0 = pagina * (ALTO + SEPARACION);
		g.setColor(Color.WHITE);
		g.fill(new Rectangle2D.Double(0, y0, ANCHO, ALTO));
	}

	private boolean visible() {
		return objetivo < 0 || objetivo == pagina;
	}

	private double dy() {
		return objetivo < 0 ? pagina * (ALTO + SEPARACION) : 0;
	}

	@Override
	public void nuevaPagina() {
		pagina++;
		if (objetivo < 0) {
			papel();
		}
	}

	public int paginas() {
		return pagina + 1;
	}

	@Override
	public void texto(String s, double x, double y, double tam, boolean negrita, Color c) {
		if (!visible() || s == null || s.isEmpty()) {
			return;
		}
		g.setFont(new Font("Arial", negrita ? Font.BOLD : Font.PLAIN, 100).deriveFont((float) tam));
		g.setColor(c);
		g.drawString(s, (float) x, (float) (y + dy()));
	}

	@Override
	public void rect(double x, double y, double w, double h, Color relleno) {
		if (!visible()) {
			return;
		}
		g.setColor(relleno);
		g.fill(new Rectangle2D.Double(x, y + dy(), w, h));
	}

	@Override
	public void rectRedondeado(double x, double y, double w, double h, double r, Color relleno) {
		if (!visible()) {
			return;
		}
		g.setColor(relleno);
		g.fill(new RoundRectangle2D.Double(x, y + dy(), w, h, r * 2, r * 2));
	}

	@Override
	public void linea(double x1, double y1, double x2, double y2, double grosor, Color c) {
		if (!visible()) {
			return;
		}
		g.setColor(c);
		g.setStroke(new BasicStroke((float) grosor));
		g.draw(new Line2D.Double(x1, y1 + dy(), x2, y2 + dy()));
	}

	@Override
	public void forma(java.awt.Shape s, Color relleno) {
		if (!visible()) {
			return;
		}
		g.setColor(relleno);
		g.fill(java.awt.geom.AffineTransform.getTranslateInstance(0, dy()).createTransformedShape(s));
	}
}
