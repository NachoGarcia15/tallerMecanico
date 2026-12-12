package taller.ui;

import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import javax.swing.JComponent;

/** Interruptor de encendido/apagado con la bolita animada. */
public class Interruptor extends JComponent {

	private boolean activo;
	private final Anim.Valor pos;
	private final List<Consumer<Boolean>> oyentes = new ArrayList<>();

	public Interruptor(boolean activo) {
		this.activo = activo;
		this.pos = new Anim.Valor(this, activo ? 1 : 0, 0.28);
		setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent e) {
				if (isEnabled()) {
					setActivo(!Interruptor.this.activo, true);
				}
			}
		});
	}

	public boolean activo() {
		return activo;
	}

	public void setActivo(boolean a, boolean notificar) {
		boolean cambio = a != activo;
		activo = a;
		pos.ir(a ? 1 : 0);
		if (notificar && cambio) {
			for (Consumer<Boolean> c : oyentes) {
				c.accept(a);
			}
		}
	}

	public Interruptor alCambiar(Consumer<Boolean> c) {
		oyentes.add(c);
		return this;
	}

	@Override
	public Dimension getPreferredSize() {
		return new Dimension(38, 22);
	}

	@Override
	protected void paintComponent(Graphics g0) {
		Graphics2D g = Tema.g2(g0);
		Tema.Paleta p = Tema.p();
		double t = pos.get();
		double w = 38, h = 22;
		double y0 = (getHeight() - h) / 2;
		g.setColor(Tema.mezcla(p.bordeFuerte, p.acento, t));
		if (!isEnabled()) {
			g.setColor(Tema.mezcla(g.getColor(), p.fondo, 0.5));
		}
		g.fill(new RoundRectangle2D.Double(0, y0, w, h, h, h));
		double d = h - 6;
		double x = 3 + (w - 6 - d) * t;
		g.setColor(new java.awt.Color(0, 0, 0, 30));
		g.fill(new Ellipse2D.Double(x, y0 + 4, d, d));
		g.setColor(p.oscuro ? Tema.mezcla(java.awt.Color.WHITE, p.senalTexto, t) : java.awt.Color.WHITE);
		g.fill(new Ellipse2D.Double(x, y0 + 3, d, d));
		g.dispose();
	}
}
