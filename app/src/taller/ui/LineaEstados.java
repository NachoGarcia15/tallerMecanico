package taller.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.util.HashMap;
import java.util.Map;

import javax.swing.JComponent;

/**
 * Línea de estados de una cita (patrón State): Programada → En curso → Completada,
 * o la rama Cancelada. Anima el avance desde el último estado visto.
 */
public class LineaEstados extends JComponent {

	private static final Map<String, Double> vistos = new HashMap<>();
	private final String[] pasos;
	private final String[] notas;
	private final int actual;
	private final boolean cancelada;
	private double progreso;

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
			Anim.animar(700, 150, t -> {
				progreso = ini + (this.actual - ini) * t;
				repaint();
			}, null, Anim::entradaSalida);
		}
	}

	@Override
	public Dimension getPreferredSize() {
		return new Dimension(400, 64);
	}

	@Override
	protected void paintComponent(Graphics g0) {
		Graphics2D g = Tema.g2(g0);
		Tema.Paleta p = Tema.p();
		int n = pasos.length;
		double margen = 50;
		double w = getWidth() - margen * 2;
		double cy = 16;
		Color activo = cancelada ? p.textoSec : p.acento;
		g.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g.setColor(p.oscuro ? p.superficieHover : Tema.mezcla(p.fondo, p.borde, 0.6));
		g.draw(new Line2D.Double(margen, cy, margen + w, cy));
		double fx = margen + w * progreso / (n - 1);
		g.setColor(activo);
		if (progreso > 0.001) {
			g.draw(new Line2D.Double(margen, cy, fx, cy));
		}
		for (int i = 0; i < n; i++) {
			double x = margen + w * i / (n - 1);
			boolean hecho = progreso >= i - 0.001;
			boolean esActual = i == actual && Math.abs(progreso - actual) < 0.01;
			if (esActual && !cancelada) {
				g.setColor(Tema.alfa(activo, 50));
				g.fill(new Ellipse2D.Double(x - 14, cy - 14, 28, 28));
			}
			g.setColor(hecho ? activo : (p.oscuro ? p.superficieAlt : p.superficie));
			g.fill(new Ellipse2D.Double(x - 9, cy - 9, 18, 18));
			g.setStroke(new BasicStroke(2f));
			g.setColor(hecho ? activo : p.bordeFuerte);
			g.draw(new Ellipse2D.Double(x - 9, cy - 9, 18, 18));
			if (hecho) {
				String ic = cancelada && i == 1 ? "cerrar" : (i < actual || (i == actual && i == n - 1)) ? "check" : null;
				if (ic != null) {
					Iconos.pintar(g, ic, x - 6, cy - 6, 12, Color.WHITE);
				} else {
					g.setColor(Color.WHITE);
					g.fill(new Ellipse2D.Double(x - 3, cy - 3, 6, 6));
				}
			}
			g.setFont(i == actual ? Tema.fs(12.8f) : Tema.f(12.8f));
			g.setColor(i <= actual ? p.texto : p.textoTer);
			FontMetrics fm = g.getFontMetrics();
			g.drawString(pasos[i], (float) (x - fm.stringWidth(pasos[i]) / 2.0), (float) (cy + 30));
			if (notas != null && i < notas.length && notas[i] != null) {
				g.setFont(Tema.f(11.5f));
				g.setColor(p.textoTer);
				fm = g.getFontMetrics();
				g.drawString(notas[i], (float) (x - fm.stringWidth(notas[i]) / 2.0), (float) (cy + 46));
			}
		}
		g.dispose();
	}
}
