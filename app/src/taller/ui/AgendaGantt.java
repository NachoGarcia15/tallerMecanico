package taller.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Line2D;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

import javax.swing.JComponent;

import taller.modelo.Fechas;
import taller.modelo.Taller;
import tallermecanico.Cita;
import tallermecanico.ZonaTrabajo;

/** Agenda visual: zonas de trabajo en filas, días en columnas y citas como barras. */
public class AgendaGantt extends JComponent {

	private record Barra(Cita cita, int carril, ZonaTrabajo zona) {
	}

	private record Fila(ZonaTrabajo zona, int y, int alto, int carriles) {
	}

	private static final int IZQ = 206, CAB = 60, CARRIL = 44, PAD = 7;

	private final Taller t;
	private final int desde, dias, hoy;
	private final boolean verCanceladas;
	private final List<Fila> filas = new ArrayList<>();
	private final List<Barra> barras = new ArrayList<>();
	private final List<Rectangle2D> rects = new ArrayList<>();
	private Consumer<Cita> alClicCita = c -> {
	};
	private BiConsumer<ZonaTrabajo, Integer> alClicVacio = (z, d) -> {
	};
	private int hoverBarra = -1;
	private int hoverFila = -1, hoverDia = -1;
	private double progreso;
	private int altoTotal;

	public AgendaGantt(Taller t, List<ZonaTrabajo> zonas, int desde, int dias, boolean verCanceladas, boolean animar) {
		this.t = t;
		this.desde = desde;
		this.dias = dias;
		this.hoy = t.hoy();
		this.verCanceladas = verCanceladas;
		int y = CAB;
		for (ZonaTrabajo z : zonas) {
			List<Cita> cs = new ArrayList<>();
			for (Cita c : t.citasDe(z)) {
				if (!verCanceladas && c.estaCancelada()) {
					continue;
				}
				if (c.getFinEstimado() > desde && c.getInicio() < desde + dias) {
					cs.add(c);
				}
			}
			cs.sort(Comparator.comparingInt(Cita::getInicio).thenComparingInt(Cita::getFinEstimado));
			List<Integer> finCarril = new ArrayList<>();
			for (Cita c : cs) {
				int carril = -1;
				for (int k = 0; k < finCarril.size(); k++) {
					if (finCarril.get(k) <= c.getInicio()) {
						carril = k;
						break;
					}
				}
				if (carril < 0) {
					carril = finCarril.size();
					finCarril.add(0);
				}
				finCarril.set(carril, c.getFinEstimado());
				barras.add(new Barra(c, carril, z));
			}
			int carriles = Math.max(Math.max(1, finCarril.size()), Math.min(z.getMaxVehiculos(), 3));
			int alto = carriles * CARRIL + PAD * 2;
			filas.add(new Fila(z, y, alto, carriles));
			y += alto;
		}
		altoTotal = y + 2;
		for (Barra b : barras) {
			rects.add(new Rectangle2D.Double());
		}
		if (animar) {
			Anim.animar(650, 60, tt -> {
				progreso = tt;
				repaint();
			}, null, Anim::salida);
		} else {
			progreso = 1;
		}
		setToolTipText("");
		MouseAdapter ma = new MouseAdapter() {
			@Override
			public void mouseMoved(MouseEvent e) {
				actualizarHover(e.getX(), e.getY());
			}

			@Override
			public void mouseExited(MouseEvent e) {
				hoverBarra = -1;
				hoverFila = -1;
				repaint();
			}

			@Override
			public void mouseClicked(MouseEvent e) {
				actualizarHover(e.getX(), e.getY());
				if (hoverBarra >= 0) {
					alClicCita.accept(barras.get(hoverBarra).cita);
				} else if (hoverFila >= 0 && hoverDia >= 0 && hoverDia >= hoy) {
					alClicVacio.accept(filas.get(hoverFila).zona, hoverDia);
				}
			}
		};
		addMouseListener(ma);
		addMouseMotionListener(ma);
	}

	public AgendaGantt alClicCita(Consumer<Cita> c) {
		this.alClicCita = c;
		return this;
	}

	public AgendaGantt alClicVacio(BiConsumer<ZonaTrabajo, Integer> c) {
		this.alClicVacio = c;
		return this;
	}

	private double anchoDia() {
		return (getWidth() - IZQ) / (double) dias;
	}

	private void actualizarHover(int mx, int my) {
		int hb = -1;
		for (int i = 0; i < rects.size(); i++) {
			if (rects.get(i).contains(mx, my)) {
				hb = i;
			}
		}
		int hf = -1;
		for (int i = 0; i < filas.size(); i++) {
			Fila f = filas.get(i);
			if (my >= f.y && my < f.y + f.alto) {
				hf = i;
			}
		}
		int hd = mx >= IZQ ? desde + (int) ((mx - IZQ) / anchoDia()) : -1;
		if (hb != hoverBarra || hf != hoverFila || hd != hoverDia) {
			hoverBarra = hb;
			hoverFila = hf;
			hoverDia = hd;
			setCursor(Cursor.getPredefinedCursor(
					hb >= 0 || (hf >= 0 && hd >= hoy) ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
			repaint();
		}
	}

	@Override
	public String getToolTipText(MouseEvent e) {
		actualizarHover(e.getX(), e.getY());
		if (hoverBarra >= 0) {
			Cita c = barras.get(hoverBarra).cita;
			String motivo = c.getMotivo() == null || c.getMotivo().isEmpty() ? "Sin motivo" : c.getMotivo();
			return "<html><b>" + t.id(c) + " · " + Taller.estado(c) + "</b><br>" + motivo + "<br>"
					+ c.getVehiculo().getMatricula() + " · " + Taller.modelo(c.getVehiculo()) + "<br>"
					+ Taller.nombre(c.getVehiculo().getPropietario()) + "<br>"
					+ Fechas.rango(c.getInicio(), c.getFinEstimado()) + "</html>";
		}
		if (hoverFila >= 0 && hoverDia >= hoy) {
			return "Nueva cita en " + filas.get(hoverFila).zona.getCodigo() + " · " + Fechas.corta(hoverDia);
		}
		return null;
	}

	@Override
	public Dimension getPreferredSize() {
		return new Dimension(IZQ + dias * 40, altoTotal);
	}

	@Override
	protected void paintComponent(Graphics g0) {
		Graphics2D g = Tema.g2(g0);
		Tema.Paleta p = Tema.p();
		int w = getWidth();
		double dw = anchoDia();
		// columnas de fin de semana y hoy
		for (int i = 0; i < dias; i++) {
			int dia = desde + i;
			double x = IZQ + i * dw;
			if (Fechas.reales() && Fechas.finDeSemana(dia)) {
				g.setColor(Tema.alfa(p.texto, p.oscuro ? 8 : 6));
				g.fill(new Rectangle2D.Double(x, CAB, dw, altoTotal - CAB));
			}
			if (dia == hoy) {
				g.setColor(Tema.alfa(p.senal, p.oscuro ? 20 : 20));
				g.fill(new Rectangle2D.Double(x, CAB, dw, altoTotal - CAB));
			}
		}
		// cabecera de días
		for (int i = 0; i < dias; i++) {
			int dia = desde + i;
			double x = IZQ + i * dw;
			String a = Fechas.reales() ? Fechas.diaSemanaCorto(dia) : "día";
			String b = Fechas.reales() ? Integer.toString(Fechas.fecha(dia).getDayOfMonth()) : Integer.toString(dia);
			boolean esHoy = dia == hoy;
			g.setFont(Tema.f(12f));
			FontMetrics fm = g.getFontMetrics();
			g.setColor(esHoy ? p.texto : p.textoTer);
			g.drawString(a, (float) (x + (dw - fm.stringWidth(a)) / 2), 18);
			g.setFont(Tema.titular(16f));
			fm = g.getFontMetrics();
			if (esHoy) {
				g.setColor(p.senal);
				g.fill(new RoundRectangle2D.Double(x + (dw - 32) / 2, 26, 32, 26, 10, 10));
				g.setColor(p.senalTexto);
			} else {
				g.setColor(p.texto);
			}
			g.drawString(b, (float) (x + (dw - fm.stringWidth(b)) / 2), 26 + (26 - fm.getHeight()) / 2f + fm.getAscent());
		}
		g.setStroke(new BasicStroke(1f));
		g.setColor(p.borde);
		g.draw(new Line2D.Double(0, CAB - 0.5, w, CAB - 0.5));
		// filas
		for (int fi = 0; fi < filas.size(); fi++) {
			Fila f = filas.get(fi);
			if (fi == hoverFila && hoverBarra < 0 && hoverDia >= hoy) {
				double x = IZQ + (hoverDia - desde) * dw;
				g.setColor(Tema.alfa(p.acento, 26));
				g.fill(new RoundRectangle2D.Double(x + 3, f.y + 4, dw - 6, f.alto - 8, 8, 8));
				Iconos.pintar(g, "mas", x + dw / 2 - 8, f.y + f.alto / 2.0 - 8, 16, p.acento);
			}
			g.setColor(p.borde);
			g.draw(new Line2D.Double(0, f.y + f.alto - 0.5, w, f.y + f.alto - 0.5));
			ZonaTrabajo z = f.zona;
			Silueta.enCaja(g, z.getTipoAdmitido(), 14, f.y + 16, 42, 24, p.textoSec);
			g.setFont(Tema.titular(14.5f));
			g.setColor(p.texto);
			FontMetrics fm = g.getFontMetrics();
			g.drawString(Tabla.recortar(z.getCodigo(), fm, IZQ - 78), 70, f.y + 26);
			g.setFont(Tema.f(12f));
			g.setColor(p.textoTer);
			fm = g.getFontMetrics();
			g.drawString(Taller.nombreTipo(z.getTipoAdmitido()) + ", " + z.getMaxVehiculos() + " plaza"
					+ (z.getMaxVehiculos() == 1 ? "" : "s"), 70, f.y + 43);
		}
		g.setColor(p.borde);
		g.draw(new Line2D.Double(IZQ - 0.5, 0, IZQ - 0.5, altoTotal));
		for (int i = 1; i < dias; i++) {
			double x = IZQ + i * dw;
			g.setColor(Tema.alfa(p.borde, 120));
			g.draw(new Line2D.Double(x, CAB, x, altoTotal - 2));
		}
		// línea de hoy
		if (hoy >= desde && hoy < desde + dias) {
			double x = IZQ + (hoy - desde) * dw;
			g.setStroke(new BasicStroke(1.6f));
			g.setColor(Tema.Tono.SENAL.fuerte());
			g.draw(new Line2D.Double(x, CAB, x, altoTotal - 2));
		}
		// barras
		Rectangle clip = g.getClipBounds();
		g.clipRect(IZQ, 0, w - IZQ, altoTotal);
		for (int i = 0; i < barras.size(); i++) {
			Barra b = barras.get(i);
			Fila f = null;
			for (Fila ff : filas) {
				if (ff.zona == b.zona) {
					f = ff;
				}
			}
			if (f == null) {
				continue;
			}
			Cita c = b.cita;
			double x1 = IZQ + (c.getInicio() - desde) * dw + 3;
			double x2 = IZQ + (c.getFinEstimado() - desde) * dw - 3;
			double y = f.y + PAD + b.carril * CARRIL + 3;
			double ancho = Math.max(6, (x2 - x1) * progreso);
			double alto = CARRIL - 6;
			rects.get(i).setRect(x1, y, ancho, alto);
			boolean hov = i == hoverBarra;
			RoundRectangle2D.Double forma = new RoundRectangle2D.Double(x1, y, ancho, alto, 9, 9);
			Color fondo = fondoDe(c), tinta = tintaDe(c);
			g.setColor(hov ? Tema.mezcla(fondo, p.texto, 0.1) : fondo);
			g.fill(forma);
			if (c.estaProgramada()) {
				g.setStroke(new BasicStroke(1.5f));
				g.setColor(p.acento);
				g.draw(new RoundRectangle2D.Double(x1 + 0.75, y + 0.75, Math.max(1, ancho - 1.5), alto - 1.5, 9, 9));
			}
			if (c.estaCancelada()) {
				g.setStroke(new BasicStroke(1.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 1f, new float[] { 4, 3 }, 0));
				g.setColor(p.textoTer);
				g.draw(forma);
			}
			Graphics2D gt = (Graphics2D) g.create();
			gt.clip(forma);
			gt.setFont(Tema.titular(13.2f));
			FontMetrics fm = gt.getFontMetrics();
			gt.setColor(tinta);
			String l1 = Rotulo.conEspacio(c.getVehiculo().getMatricula());
			if (gt.getFontMetrics().stringWidth(l1) > ancho - 14) {
				gt.setFont(Tema.titular(11.4f));
			}
			gt.drawString(l1, (float) (x1 + (ancho < 64 ? 6 : 9)), (float) (y + 16));
			gt.setFont(Tema.f(11.8f));
			gt.setColor(Tema.alfa(tinta, 225));
			String motivo = c.getMotivo() == null || c.getMotivo().isEmpty() ? t.id(c) : c.getMotivo();
			gt.drawString(Tabla.recortar(motivo, gt.getFontMetrics(), (int) Math.max(10, ancho - (ancho < 64 ? 8 : 14))), (float) (x1 + (ancho < 64 ? 6 : 9)),
					(float) (y + 31));
			gt.dispose();
		}
		g.setClip(clip);
		g.dispose();
	}

	/** En curso: verde macizo. Programada: clara y con borde. Completada: apagada. */
	public static Color fondoDe(Cita c) {
		Tema.Paleta p = Tema.p();
		return c.estaEnCurso() ? p.senal : c.estaProgramada() ? p.superficie : c.estaCompletada() ? p.borde
				: new Color(0, 0, 0, 0);
	}

	private static Color tintaDe(Cita c) {
		Tema.Paleta p = Tema.p();
		return c.estaEnCurso() ? p.senalTexto : c.estaProgramada() ? p.texto : p.textoSec;
	}

	public boolean verCanceladas() {
		return verCanceladas;
	}
}
