package taller.ui;

import java.awt.AlphaComposite;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.image.BufferedImage;

import javax.swing.JPanel;

/**
 * Panel que, mientras se anima, se pinta en una imagen intermedia para poder
 * aplicar transparencia, desplazamiento y escala a todo su contenido.
 */
public class PanelAnimado extends JPanel {

	protected float alfa = 1f;
	protected double dx, dy, escala = 1;

	public PanelAnimado(LayoutManager lm) {
		super(lm);
		setOpaque(false);
	}

	public void estado(float alfa, double dx, double dy, double escala) {
		this.alfa = Math.max(0f, Math.min(1f, alfa));
		this.dx = dx;
		this.dy = dy;
		this.escala = escala;
		repaint();
	}

	public boolean animando() {
		return alfa < 0.999f || Math.abs(dx) > 0.01 || Math.abs(dy) > 0.01 || Math.abs(escala - 1) > 0.0005;
	}

	@Override
	public void paint(Graphics g) {
		if (!animando()) {
			super.paint(g);
			return;
		}
		int w = getWidth(), h = getHeight();
		if (w <= 0 || h <= 0 || alfa <= 0.001f) {
			return;
		}
		Graphics2D g2 = (Graphics2D) g.create();
		double sx = g2.getTransform().getScaleX();
		double sy = g2.getTransform().getScaleY();
		BufferedImage img = new BufferedImage((int) Math.ceil(w * sx), (int) Math.ceil(h * sy),
				BufferedImage.TYPE_INT_ARGB);
		Graphics2D gi = img.createGraphics();
		gi.scale(sx, sy);
		Tema.hints(gi);
		super.paint(gi);
		gi.dispose();
		Tema.hints(g2);
		g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alfa));
		g2.translate(dx, dy);
		if (escala != 1) {
			g2.translate(w / 2.0, h / 2.0);
			g2.scale(escala, escala);
			g2.translate(-w / 2.0, -h / 2.0);
		}
		g2.scale(1 / sx, 1 / sy);
		g2.drawImage(img, 0, 0, null);
		g2.dispose();
	}
}
