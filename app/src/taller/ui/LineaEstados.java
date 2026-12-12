package taller.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.Line2D;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;
import java.util.HashMap;
import java.util.Map;

import javax.swing.JComponent;

import tallermecanico.TipoVehiculo;

/**
 * Línea de estados de una cita (patrón State): Programada → En curso → Completada,
 * o la rama Cancelada. Es una carretera: el vehículo rueda desde el último estado visto hasta el actual.
 */
public class LineaEstados extends JComponent {

	private static final Map<String, Double> vistos = new HashMap<>();
	private final String[] pasos;
	private final String[] notas;
	private final int actual;
	private final boolean cancelada;
	private double progreso;
	private TipoVehiculo tipo = TipoVehiculo.coche;

	/**
	 * @param id     identificador de la cita (para recordar el último estado visto)
	 * @param actual índice del estado (0 programada, 1 en curso, 2 completada)
	 */
	public LineaEstados(String id, int actual, boolean cancelada, String[] notas) {
		this.cancelada = cancelada;
		this.pasos = cancelada ? new String[] { "Programada", "Cancelada" }
				: new String[] { "Programada", "En curso", "Completada" };
		this.actual = cancelada ? 1 : actual;
		this.notas = notas;
		String clave = id + (cancelada ? "#c" : "");
		Double previo = vistos.get(clave);
		vistos.put(clave, (double) this.actual);
		if (previo == null || previo >= this.actual) {
			progreso = this.actual;
		} else {
			progreso = previo;
			final double ini = previo;
			Anim.animar(1300, 150, t -> {
				progreso = ini + (this.actual - ini) * t;
				repaint();
			}, null, Anim::entradaSalida);
		}
	}

	/** Vehículo que recorre la línea. */
	public LineaEstados vehiculo(TipoVehiculo t) {
		this.tipo = t;
		return this;
	}

	@Override
	public Dimension getPreferredSize() {
		return new Dimension(400, 162);
	}

	@Override
	protected void paintComponent(Graphics g0) {
		Graphics2D g = Tema.g2(g0);
		int n = pasos.length;
		double w = getWidth();
		g.setColor(Tema.escena());
		g.fill(new RoundRectangle2D.Double(0, 0, w, getHeight(), 18, 18));
		double margen = 124, tramo = (w - margen * 2) / (n - 1), via = 96;
		double x = margen + tramo * progreso;
		// lo recorrido en verde continuo; lo que falta, en discontinua
		g.setColor(Tema.suelo());
		g.fill(new Rectangle2D.Double(0, via, w, 10));
		g.setStroke(new BasicStroke(2f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND, 1f, new float[] { 14, 12 }, 0));
		g.setColor(Tema.oscuro() ? new Color(0x8A9790) : Color.WHITE);
		g.draw(new Line2D.Double(x, via + 5, w, via + 5));
		Color color = cancelada ? Tema.p().textoTer : Tema.p().acento;
		g.setStroke(new BasicStroke(2.6f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND));
		g.setColor(color);
		g.draw(new Line2D.Double(0, via + 5, x, via + 5));
		for (int i = 0; i < n; i++) {
			double px = margen + tramo * i;
			g.setColor(progreso >= i - 0.001 ? color : Tema.oscuro() ? new Color(0x8A9790) : Color.WHITE);
			g.fill(new Rectangle2D.Double(px - 1.5, via, 3, 16));
			g.setFont(i == actual ? Tema.fs(14f) : Tema.f(14f));
			g.setColor(i == actual ? Tema.p().texto : Tema.p().textoSec);
			FontMetrics fm = g.getFontMetrics();
			g.drawString(pasos[i], (float) (px - fm.stringWidth(pasos[i]) / 2.0), (float) (via + 34));
			if (notas != null && i < notas.length && notas[i] != null) {
				g.setFont(Tema.f(12.6f));
				g.setColor(Tema.p().textoSec);
				fm = g.getFontMetrics();
				g.drawString(notas[i], (float) (px - fm.stringWidth(notas[i]) / 2.0), (float) (via + 52));
			}
		}
		double e = Math.min(1.3, 176 / (81.5 * Silueta.proporcion(tipo)));
		if (cancelada) {
			Silueta.contorno(g, tipo, x, via, e, Tema.p().textoSec, 1);
		} else {
			Silueta.macizo(g, tipo, x, via, e, -Math.PI / 2 + tramo * progreso / (8 * e));
		}
		g.dispose();
	}
}
