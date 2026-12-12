package taller.ui;

import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.RoundRectangle2D;
import java.util.function.DoubleFunction;

import javax.swing.JComponent;

/** Tarjeta de indicador con número que cuenta hacia arriba al aparecer. */
public class Kpi extends Tarjeta {

	private final String etiqueta, icono, pie;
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
		this.icono = icono;
		this.tono = tono;
		this.pie = pie;
		this.mostrado = valor;
		setLayout(new java.awt.BorderLayout());
		add(new Lienzo());
		padding(18, 20, 18, 20);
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

	private final class Lienzo extends JComponent {
		@Override
		public Dimension getPreferredSize() {
			return new Dimension(150, pie != null ? 92 : 72);
		}

		@Override
		protected void paintComponent(Graphics g0) {
			Graphics2D g = Tema.g2(g0);
			Tema.Paleta p = Tema.p();
			int w = getWidth();
			g.setColor(tono.suave());
			g.fill(new RoundRectangle2D.Double(w - 34, 0, 34, 34, 11, 11));
			Iconos.pintar(g, icono, w - 26, 8, 18, tono.fuerte());
			g.setFont(Tema.fs(12.5f));
			g.setColor(p.textoSec);
			FontMetrics fm = g.getFontMetrics();
			g.drawString(Tabla.recortar(etiqueta, fm, w - 44), 0, fm.getAscent() + 2);
			g.setFont(Tema.fs(27f));
			g.setColor(p.texto);
			fm = g.getFontMetrics();
			String v = formato.apply(mostrado);
			g.drawString(Tabla.recortar(v, fm, w), 0, 30 + fm.getAscent() - 2);
			if (pie != null) {
				g.setFont(Tema.f(12.2f));
				g.setColor(p.textoTer);
				fm = g.getFontMetrics();
				g.drawString(Tabla.recortar(pie, fm, w), 0, getHeight() - fm.getDescent() - 1);
			}
			g.dispose();
		}
	}
}
