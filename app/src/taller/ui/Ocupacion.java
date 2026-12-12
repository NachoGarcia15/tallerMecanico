package taller.ui;

import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;

import javax.swing.JComponent;

import taller.modelo.Fechas;
import taller.modelo.Taller;
import tallermecanico.ZonaTrabajo;

/** Próximos días de una zona: cada casilla se llena según las plazas ocupadas ese día. */
public class Ocupacion extends JComponent {

	private static final int DIAS = 14, PASO = 31, CASILLA = 27, ALTO = 34;
	private final Taller t;
	private final ZonaTrabajo zona;

	public Ocupacion(Taller t, ZonaTrabajo zona) {
		this.t = t;
		this.zona = zona;
		setToolTipText("");
	}

	@Override
	public Dimension getPreferredSize() {
		return new Dimension(DIAS * PASO, ALTO + 22);
	}

	@Override
	public String getToolTipText(MouseEvent e) {
		int i = e.getX() / PASO;
		if (i < 0 || i >= DIAS) {
			return null;
		}
		int dia = t.hoy() + i;
		return Fechas.corta(dia) + ": " + t.activasEnZona(zona, dia) + " de " + zona.getMaxVehiculos() + " ocupadas";
	}

	@Override
	protected void paintComponent(Graphics g0) {
		Graphics2D g = Tema.g2(g0);
		Tema.Paleta p = Tema.p();
		int cap = Math.max(1, zona.getMaxVehiculos());
		int tramos = Math.min(cap, 5);
		for (int i = 0; i < DIAS; i++) {
			int dia = t.hoy() + i;
			double llenos = Math.min(1, t.activasEnZona(zona, dia) / (double) cap) * tramos;
			double h = (ALTO - 2.0 * (tramos - 1)) / tramos;
			for (int k = 0; k < tramos; k++) {
				double y = ALTO - (k + 1) * h - k * 2;
				g.setColor(k < Math.ceil(llenos - 0.001) ? i == 0 ? p.acento : Graficos.serie(1) : p.superficieHover);
				g.fill(new RoundRectangle2D.Double(i * PASO, y, CASILLA, h, 5, 5));
			}
			String s = Fechas.reales() ? Integer.toString(Fechas.fecha(dia).getDayOfMonth()) : Integer.toString(dia);
			g.setFont(i == 0 ? Tema.titular(13f) : Tema.f(12f));
			g.setColor(i == 0 ? p.texto : p.textoTer);
			FontMetrics fm = g.getFontMetrics();
			g.drawString(s, (float) (i * PASO + (CASILLA - fm.stringWidth(s)) / 2.0), ALTO + 17);
		}
		g.dispose();
	}
}
