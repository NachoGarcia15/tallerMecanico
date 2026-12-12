package taller.ui;

import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;

import javax.swing.JComponent;

/** Insignia de estado: píldora de color suave con punto y texto. */
public class Chip extends JComponent {

	public record Spec(String texto, Tema.Tono tono) {
	}

	private Spec spec;
	private boolean punto = true;

	public Chip(String texto, Tema.Tono tono) {
		this.spec = new Spec(texto, tono);
		setFont(Tema.fs(11.8f));
	}

	public Chip(Spec s) {
		this(s.texto(), s.tono());
	}

	public Chip sinPunto() {
		punto = false;
		return this;
	}

	public void set(Spec s) {
		this.spec = s;
		revalidate();
		repaint();
	}

	public static int ancho(FontMetrics fm, String texto, boolean punto) {
		return fm.stringWidth(texto) + (punto ? 26 : 18);
	}

	@Override
	public Dimension getPreferredSize() {
		return new Dimension(ancho(getFontMetrics(getFont()), spec.texto(), punto), 24);
	}

	/** Dibuja una insignia en (x, y-centro). Devuelve su ancho. */
	public static int pintar(Graphics2D g, Spec s, double x, double cy, boolean punto) {
		g.setFont(Tema.fs(11.8f));
		FontMetrics fm = g.getFontMetrics();
		int w = ancho(fm, s.texto(), punto);
		double h = 22;
		g.setColor(s.tono().suave());
		g.fill(new RoundRectangle2D.Double(x, cy - h / 2, w, h, h, h));
		double tx = x + 9;
		if (punto) {
			g.setColor(s.tono().fuerte());
			g.fill(new Ellipse2D.Double(x + 9, cy - 3, 6, 6));
			tx += 9;
		}
		g.setColor(Tema.oscuro() ? s.tono().fuerte() : Tema.mezcla(s.tono().fuerte(), java.awt.Color.BLACK, 0.22));
		g.drawString(s.texto(), (float) tx, (float) (cy - fm.getHeight() / 2.0 + fm.getAscent()));
		return w;
	}

	@Override
	protected void paintComponent(Graphics g0) {
		Graphics2D g = Tema.g2(g0);
		pintar(g, spec, 0, getHeight() / 2.0, punto);
		g.dispose();
	}
}
