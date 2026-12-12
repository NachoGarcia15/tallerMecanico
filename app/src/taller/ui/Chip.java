package taller.ui;

import java.awt.BasicStroke;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;

import javax.swing.JComponent;

/** Estado: un testigo como los del cuadro de mandos y su nombre. */
public class Chip extends JComponent {

	public record Spec(String texto, Tema.Tono tono) {
	}

	private Spec spec;
	private boolean punto = true;

	public Chip(String texto, Tema.Tono tono) {
		this.spec = new Spec(texto, tono);
		setFont(Tema.fs(12.8f));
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
		return (int) Math.ceil(Rotulo.ancho(texto, fm.getFont())) + (punto ? 18 : 2);
	}

	@Override
	public Dimension getPreferredSize() {
		return new Dimension(ancho(getFontMetrics(getFont()), spec.texto(), punto), 24);
	}

	/** Dibuja un estado en (x, y-centro): un testigo, con forma propia para no depender del color, y su nombre. */
	public static int pintar(Graphics2D g, Spec s, double x, double cy, boolean punto) {
		Tema.Paleta p = Tema.p();
		Font f = Tema.fs(12.8f);
		g.setFont(f);
		FontMetrics fm = g.getFontMetrics();
		double tx = x;
		if (punto) {
			testigo(g, s.tono(), x + 5, cy + 0.5);
			tx += 17;
		}
		boolean alerta = s.tono() == Tema.Tono.PELIGRO || s.tono() == Tema.Tono.AVISO;
		g.setColor(alerta ? s.tono().fuerte() : s.tono() == Tema.Tono.NEUTRO ? p.textoSec : p.texto);
		Rotulo.pintar(g, s.texto(), tx, cy - fm.getHeight() / 2.0 + fm.getAscent(), 1000, f, g.getColor());
		return ancho(fm, s.texto(), punto);
	}

	/** Testigo de estado: encendido, anillo, marca de hecho, triángulo de aviso o raya. */
	static void testigo(Graphics2D g0, Tema.Tono t, double cx, double cy) {
		Graphics2D g = (Graphics2D) g0.create();
		g.setColor(t.fuerte());
		switch (t) {
			case SENAL, ACENTO -> {
				g.setColor(Tema.alfa(t.fuerte(), 70));
				g.fill(new Ellipse2D.Double(cx - 6, cy - 6, 12, 12));
				g.setColor(t.fuerte());
				g.fill(new Ellipse2D.Double(cx - 3.6, cy - 3.6, 7.2, 7.2));
			}
			case INFO, VIOLETA -> {
				g.setStroke(new BasicStroke(1.8f));
				g.draw(new Ellipse2D.Double(cx - 4, cy - 4, 8, 8));
			}
			case EXITO -> Iconos.pintar(g, "check", cx - 7, cy - 7, 14, t.fuerte());
			case AVISO, PELIGRO -> {
				Path2D.Double tr = new Path2D.Double();
				tr.moveTo(cx, cy - 5);
				tr.lineTo(cx + 5.4, cy + 4.4);
				tr.lineTo(cx - 5.4, cy + 4.4);
				tr.closePath();
				g.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
				g.draw(tr);
				g.fill(tr);
			}
			default -> {
				g.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
				g.draw(new Line2D.Double(cx - 4, cy, cx + 4, cy));
			}
		}
		g.dispose();
	}

	@Override
	protected void paintComponent(Graphics g0) {
		Graphics2D g = Tema.g2(g0);
		pintar(g, spec, 0, getHeight() / 2.0, punto);
		g.dispose();
	}
}
