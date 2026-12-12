package taller.ui;

import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.Line2D;
import java.util.function.DoubleFunction;

import javax.swing.JComponent;

/** Cifra del taller: rótulo, número grande y nota. Varias seguidas forman una tira separada por filetes. */
public class Kpi extends Tarjeta {

	private final String etiqueta, pie;
	private final Tema.Tono tono;
	private final double valor;
	private final DoubleFunction<String> formato;
	private double mostrado;
	private boolean animado;

	public Kpi(String etiqueta, double valor, DoubleFunction<String> formato, String icono, Tema.Tono tono, String pie) {
		super(null);
		this.etiqueta = etiqueta;
		this.valor = valor;
		this.formato = formato;
		this.tono = tono;
		this.pie = pie;
		this.mostrado = valor;
		setLayout(new java.awt.BorderLayout());
		add(new Lienzo());
		padding(2, 0, 0, 0);
	}

	public Kpi animar(boolean a) {
		if (a && !animado) {
			animado = true;
			mostrado = 0;
			Anim.animar(950, 120, t -> {
				mostrado = valor * t;
				repaint();
			}, null, Anim::salida);
		}
		return this;
	}

	/** Las cifras van directamente sobre la página: sin caja. */
	@Override
	protected void paintComponent(Graphics g0) {
		if (getParent() != null && getParent().getComponentZOrder(this) > 0) {
			Graphics2D g = Tema.g2(g0);
			g.setColor(Tema.p().bordeFuerte);
			g.draw(new Line2D.Double(0.5, 4, 0.5, getHeight() - 4));
			g.dispose();
		}
	}

	private final class Lienzo extends JComponent {
		@Override
		public Dimension getPreferredSize() {
			return new Dimension(150, 80);
		}

		@Override
		protected void paintComponent(Graphics g0) {
			Graphics2D g = Tema.g2(g0);
			Tema.Paleta p = Tema.p();
			Kpi k = Kpi.this;
			int x = k.getParent() != null && k.getParent().getComponentZOrder(k) > 0 ? 18 : 0;
			int w = getWidth() - x;
			boolean alerta = valor > 0 && (tono == Tema.Tono.PELIGRO || tono == Tema.Tono.AVISO);
			g.setFont(Tema.f(13f));
			g.setColor(p.textoSec);
			FontMetrics fm = g.getFontMetrics();
			g.drawString(Tabla.recortar(etiqueta, fm, w), x, 14);
			g.setFont(Tema.titular(32f));
			g.setColor(alerta ? tono.fuerte() : p.texto);
			fm = g.getFontMetrics();
			g.drawString(Tabla.recortar(formato.apply(mostrado), fm, w), x, 49);
			if (pie != null) {
				g.setFont(Tema.f(12.2f));
				g.setColor(p.textoTer);
				g.drawString(Tabla.recortar(pie, g.getFontMetrics(), w), x, 71);
			}
			g.dispose();
		}
	}
}
