package taller.ui;

import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.util.function.IntConsumer;

import javax.swing.JComponent;

import taller.modelo.Fechas;
import taller.modelo.Reglas;
import taller.modelo.Taller;
import tallermecanico.Vehiculo;
import tallermecanico.ZonaTrabajo;

/** Tira de 14 días con disponibilidad de la zona/vehículo para la duración elegida. */
public class SelectorDias extends JComponent {

	private static final int DIAS = 14;
	private final Taller t;
	private Vehiculo vehiculo;
	private ZonaTrabajo zona;
	private int duracion = 1;
	private int desde;
	private int seleccion = -1;
	private int hover = -1;
	private final int minimo;
	private IntConsumer alElegir = d -> {
	};
	private final Anim.Valor xSel = new Anim.Valor(this, -1, 0.3);

	public SelectorDias(Taller t, int minimo) {
		this.t = t;
		this.minimo = minimo;
		this.desde = minimo;
		setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		MouseAdapter ma = new MouseAdapter() {
			@Override
			public void mouseMoved(MouseEvent e) {
				int h = indice(e.getX(), e.getY());
				if (h != hover) {
					hover = h;
					repaint();
				}
			}

			@Override
			public void mouseExited(MouseEvent e) {
				hover = -1;
				repaint();
			}

			@Override
			public void mouseClicked(MouseEvent e) {
				int i = indice(e.getX(), e.getY());
				if (i == -2) {
					desplazar(-7);
				} else if (i == -3) {
					desplazar(7);
				} else if (i >= 0) {
					seleccionar(desde + i, true);
				}
			}
		};
		addMouseListener(ma);
		addMouseMotionListener(ma);
	}

	public void alElegir(IntConsumer c) {
		this.alElegir = c;
	}

	public void configurar(Vehiculo v, ZonaTrabajo z, int duracion) {
		this.vehiculo = v;
		this.zona = z;
		this.duracion = Math.max(1, duracion);
		repaint();
	}

	public int seleccion() {
		return seleccion;
	}

	public void seleccionar(int dia, boolean notificar) {
		seleccion = dia;
		if (dia < desde || dia >= desde + DIAS) {
			desde = Math.max(minimo, dia - 3);
			xSel.fijar(-1);
		}
		double x = xCelda(dia - desde);
		if (xSel.get() < 0) {
			xSel.fijar(x);
		} else {
			xSel.ir(x);
		}
		repaint();
		if (notificar) {
			alElegir.accept(dia);
		}
	}

	private void desplazar(int d) {
		desde = Math.max(minimo, desde + d);
		xSel.fijar(seleccion >= desde && seleccion < desde + DIAS ? xCelda(seleccion - desde) : -1);
		repaint();
	}

	private static final int FLECHA = 30;

	private double anchoCelda() {
		return (getWidth() - FLECHA * 2 - 8) / (double) DIAS;
	}

	private double xCelda(int i) {
		return FLECHA + 4 + anchoCelda() * i;
	}

	private int indice(int mx, int my) {
		if (mx < FLECHA) {
			return desde > minimo ? -2 : -1;
		}
		if (mx > getWidth() - FLECHA) {
			return -3;
		}
		int i = (int) ((mx - FLECHA - 4) / anchoCelda());
		if (i < 0 || i >= DIAS) {
			return -1;
		}
		return i;
	}

	@Override
	public void setBounds(int x, int y, int w, int h) {
		boolean cambio = w != getWidth();
		super.setBounds(x, y, w, h);
		if (cambio && seleccion >= desde && seleccion < desde + DIAS) {
			xSel.fijar(xCelda(seleccion - desde));
		}
	}

	@Override
	public Dimension getPreferredSize() {
		return new Dimension(560, 92);
	}

	@Override
	protected void paintComponent(Graphics g0) {
		Graphics2D g = Tema.g2(g0);
		Tema.Paleta p = Tema.p();
		double cw = anchoCelda();
		int h = getHeight();
		Iconos.pintar(g, "chevronIzq", 6, h / 2.0 - 18, 18, desde > minimo ? p.textoSec : Tema.alfa(p.textoTer, 80));
		Iconos.pintar(g, "chevronDer", getWidth() - 24, h / 2.0 - 18, 18, p.textoSec);
		double xs = xSel.get();
		if (seleccion >= desde && seleccion < desde + DIAS && xs >= 0) {
			g.setColor(p.acento);
			g.fill(new RoundRectangle2D.Double(xs + 2, 0, cw - 4, h - 22, 12, 12));
		}
		for (int i = 0; i < DIAS; i++) {
			int dia = desde + i;
			double x = xCelda(i);
			boolean sel = dia == seleccion;
			if (i == hover && !sel) {
				g.setColor(Tema.alfa(p.texto, p.oscuro ? 16 : 9));
				g.fill(new RoundRectangle2D.Double(x + 2, 0, cw - 4, h - 22, 12, 12));
			}
			String sem = Fechas.reales() ? Fechas.diaSemanaCorto(dia) : "día";
			String num = Fechas.reales() ? Integer.toString(Fechas.fecha(dia).getDayOfMonth()) : Integer.toString(dia);
			g.setFont(Tema.f(11.3f));
			FontMetrics fm = g.getFontMetrics();
			g.setColor(sel ? p.acentoTexto : (Fechas.finDeSemana(dia) ? p.textoTer : p.textoSec));
			g.drawString(sem, (float) (x + (cw - fm.stringWidth(sem)) / 2), 19);
			g.setFont(Tema.fs(16f));
			fm = g.getFontMetrics();
			g.setColor(sel ? p.acentoTexto : p.texto);
			g.drawString(num, (float) (x + (cw - fm.stringWidth(num)) / 2), 42);
			if (vehiculo != null || zona != null) {
				Reglas.Ocupacion o = Reglas.ocupacion(t, vehiculo, zona, dia, duracion);
				java.awt.Color c = switch (o) {
					case LIBRE -> p.exito;
					case PARCIAL -> p.aviso;
					case OCUPADO -> p.peligro;
				};
				g.setColor(sel ? p.acentoTexto : c);
				g.fill(new Ellipse2D.Double(x + cw / 2 - 3.5, 52, 7, 7));
			}
			if (i == 0 || Fechas.fecha(dia).getDayOfMonth() == 1) {
				if (Fechas.reales()) {
					g.setFont(Tema.fs(10.5f));
					g.setColor(p.textoTer);
					g.drawString(Fechas.mesCorto(dia).toUpperCase(), (float) (x + 6), h - 4);
				}
			}
		}
		g.dispose();
	}
}
