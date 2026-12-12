package taller.ui;

import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;

import javax.swing.JComponent;

import tallermecanico.TipoVehiculo;

/** El vehículo de perfil sobre la calzada, con sus datos al lado. */
public class Escaparate extends JComponent {

	private final TipoVehiculo tipo;
	private final String[][] datos;

	/** @param datos parejas de rótulo y valor */
	public Escaparate(TipoVehiculo tipo, String[]... datos) {
		this.tipo = tipo;
		this.datos = datos;
	}

	@Override
	public Dimension getPreferredSize() {
		return new Dimension(400, 196);
	}

	@Override
	protected void paintComponent(Graphics g0) {
		Graphics2D g = Tema.g2(g0);
		double w = getWidth(), h = getHeight();
		g.setColor(Tema.escena());
		g.fill(new RoundRectangle2D.Double(0, 0, w, h, 18, 18));
		double suelo = h - 46, ancho = Math.min(330, w * 0.5);
		g.setColor(Tema.suelo());
		g.fill(new Rectangle2D.Double(0, suelo, w, 10));
		g.setColor(Tema.p().acento);
		g.fill(new Rectangle2D.Double(0, suelo + 4, w, 2));
		double e = Math.min(2.5, Math.min((ancho - 30) / (81.5 * Silueta.proporcion(tipo)), (suelo - 18) / (tipo == TipoVehiculo.coche || tipo == TipoVehiculo.moto ? 40 : 60)));
		Silueta.macizo(g, tipo, 24 + ancho / 2, suelo, e, -Math.PI / 2);
		int n = Math.max(1, datos.length);
		double x = 24 + ancho + 26, paso = (w - x - 16) / n;
		for (String[] d : datos) {
			g.setFont(Tema.f(13f));
			g.setColor(Tema.p().textoSec);
			FontMetrics fm = g.getFontMetrics();
			g.drawString(Tabla.recortar(d[0], fm, (int) paso - 8), (float) x, 62);
			g.setFont(Tema.titular(23f));
			g.setColor(Tema.p().texto);
			g.drawString(Tabla.recortar(d[1], g.getFontMetrics(), (int) paso - 8), (float) x, 92);
			x += paso;
		}
		g.dispose();
	}
}
