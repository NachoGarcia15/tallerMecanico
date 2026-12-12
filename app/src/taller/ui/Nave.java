package taller.ui;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Consumer;

import javax.swing.JComponent;
import javax.swing.SwingUtilities;

import taller.modelo.Fechas;
import taller.modelo.Fmt;
import taller.modelo.Taller;
import tallermecanico.Cita;
import tallermecanico.TipoVehiculo;
import tallermecanico.ZonaTrabajo;

/**
 * La nave del taller hoy: una plaza por hueco de cada zona. Los vehículos en reparación están subidos al elevador con la
 * luz encendida; los que se esperan hoy aparecen solo en contorno; las plazas libres se pulsan para dar una cita.
 */
public class Nave extends JComponent {

	private record Plaza(ZonaTrabajo zona, Cita cita, boolean primera) {
	}

	private static final int MARGEN = 14, PARED = 164, PIE = 104, MIN_PLAZA = 138;

	private static final Color LUZ = new Color(0xFFFDF4);

	private final Taller t;
	private final List<Plaza> plazas = new ArrayList<>();
	private Consumer<Cita> alClicCita = c -> {
	};
	private Consumer<ZonaTrabajo> alClicLibre = z -> {
	};
	private int activa = -1;
	private double entrada = 1;

	public Nave(Taller t, List<ZonaTrabajo> zonas, boolean animar) {
		this.t = t;
		int hoy = t.hoy();
		for (ZonaTrabajo z : zonas) {
			List<Cita> cs = new ArrayList<>();
			for (Cita c : t.citasDe(z)) {
				if (c.estaEnCurso() || c.estaProgramada() && c.getInicio() <= hoy && c.getFinEstimado() > hoy) {
					cs.add(c);
				}
			}
			cs.sort(Comparator.comparing(Cita::estaProgramada).thenComparingInt(Cita::getInicio));
			// una zona enorme no puede echar a las demás: se ven sus vehículos y algún hueco
			int n = Math.min(Math.max(z.getMaxVehiculos(), cs.size()), Math.max(4, cs.size() + 1));
			for (int i = 0; i < n; i++) {
				plazas.add(new Plaza(z, i < cs.size() ? cs.get(i) : null, i == 0));
			}
		}
		setFocusable(true);
		setToolTipText("");
		MouseAdapter ma = new MouseAdapter() {
			@Override
			public void mouseMoved(MouseEvent e) {
				marcar(indice(e.getX(), e.getY()));
			}

			@Override
			public void mouseExited(MouseEvent e) {
				marcar(-1);
			}

			@Override
			public void mouseClicked(MouseEvent e) {
				if (SwingUtilities.isLeftMouseButton(e)) {
					marcar(indice(e.getX(), e.getY()));
					abrir();
				}
			}
		};
		addMouseListener(ma);
		addMouseMotionListener(ma);
		addKeyListener(new KeyAdapter() {
			@Override
			public void keyPressed(KeyEvent e) {
				int k = e.getKeyCode();
				if (k == KeyEvent.VK_RIGHT && e.getModifiersEx() == 0) {
					marcar(Math.min(plazas.size() - 1, activa + 1));
				} else if (k == KeyEvent.VK_LEFT && e.getModifiersEx() == 0) {
					marcar(Math.max(0, activa - 1));
				} else if (k == KeyEvent.VK_ENTER || k == KeyEvent.VK_SPACE) {
					abrir();
				}
			}
		});
		addFocusListener(new FocusAdapter() {
			@Override
			public void focusGained(FocusEvent e) {
				if (e.getCause() == FocusEvent.Cause.TRAVERSAL_FORWARD
						|| e.getCause() == FocusEvent.Cause.TRAVERSAL_BACKWARD) {
					marcar(0);
				}
			}

			@Override
			public void focusLost(FocusEvent e) {
				marcar(-1);
			}
		});
		if (animar) {
			// al arrancar esperan a que termine la animación de entrada; después llegan rodando a su plaza
			boolean arranque = System.getProperty("taller.sinIntro") == null && !Ctx.ventana.isShowing();
			Anim.animar(1600, arranque ? 2650 : 60, x -> {
				entrada = x;
				repaint();
			}, null, Anim::lineal);
		}
	}

	public Nave alClicCita(Consumer<Cita> c) {
		this.alClicCita = c;
		return this;
	}

	public Nave alClicLibre(Consumer<ZonaTrabajo> c) {
		this.alClicLibre = c;
		return this;
	}

	private void marcar(int i) {
		if (i != activa) {
			activa = i;
			setCursor(Cursor.getPredefinedCursor(i >= 0 ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
			repaint();
		}
	}

	private void abrir() {
		if (activa >= 0 && activa < plazas.size()) {
			Plaza p = plazas.get(activa);
			if (p.cita != null) {
				alClicCita.accept(p.cita);
			} else {
				alClicLibre.accept(p.zona);
			}
		}
	}

	// ------------------------------------------------------------------ medidas

	private int columnas(int ancho) {
		int caben = Math.max(1, (ancho - 2 * MARGEN) / MIN_PLAZA);
		int n = Math.max(1, plazas.size());
		if (n <= caben) {
			return n;
		}
		int filas = (n + caben - 1) / caben;
		return (n + filas - 1) / filas;
	}

	private double anchoPlaza() {
		return (getWidth() - 2.0 * MARGEN) / columnas(getWidth());
	}

	private int indice(int mx, int my) {
		int cols = columnas(getWidth());
		int c = (int) Math.floor((mx - MARGEN) / anchoPlaza()), f = my / (PARED + PIE);
		int i = f * cols + c;
		return c < 0 || c >= cols || my < 0 || i >= plazas.size() ? -1 : i;
	}

	@Override
	public Dimension getPreferredSize() {
		int cols = columnas(getWidth() > 0 ? getWidth() : 1080);
		int filas = Math.max(1, (plazas.size() + cols - 1) / cols);
		return new Dimension(400, filas * (PARED + PIE));
	}

	@Override
	public String getToolTipText(MouseEvent e) {
		int i = indice(e.getX(), e.getY());
		if (i < 0) {
			return null;
		}
		Plaza p = plazas.get(i);
		if (p.cita == null) {
			return "Dar una cita en " + p.zona.getCodigo();
		}
		return "<html><b>" + t.id(p.cita) + ", " + Taller.estado(p.cita).toLowerCase() + "</b><br>"
				+ Taller.modelo(p.cita.getVehiculo()) + "<br>" + Taller.nombre(p.cita.getVehiculo().getPropietario())
				+ "<br>" + Fechas.rango(p.cita.getInicio(), p.cita.getFinEstimado()) + "</html>";
	}

	/** Progreso 0–1 de una parte de la entrada. */
	private double fase(double a, double b) {
		return Math.max(0, Math.min(1, (entrada - a) / (b - a)));
	}

	// ------------------------------------------------------------------ pintado

	@Override
	protected void paintComponent(Graphics g0) {
		Graphics2D g = Tema.g2(g0);
		int w = getWidth(), h = getHeight();
		RoundRectangle2D.Double marco = new RoundRectangle2D.Double(0, 0, w, h, 18, 18);
		g.setColor(Tema.escena());
		g.fill(marco);
		g.clipRect(0, 0, w, h);
		int cols = columnas(w);
		double pw = anchoPlaza();
		for (int ini = 0, fila = 0; ini < plazas.size(); ini += cols, fila++) {
			double y0 = fila * (PARED + PIE), suelo = y0 + PARED;
			int fin = Math.min(plazas.size(), ini + cols);
			g.setPaint(new GradientPaint(0, (float) suelo, Tema.suelo(), 0, (float) (suelo + PIE * 0.7), Tema.escena()));
			g.fill(new Rectangle2D.Double(0, suelo, w, PIE * 0.7));
			for (int i = ini; i < fin; i++) {
				fondo(g, i, MARGEN + (i - ini) * pw, y0, pw, i == ini, i + 1 == fin);
			}
			for (int i = ini; i < fin; i++) {
				vehiculo(g, plazas.get(i), MARGEN + (i - ini) * pw, suelo, pw);
			}
			for (int i = ini; i < fin; i++) {
				pie(g, i, MARGEN + (i - ini) * pw, suelo, pw);
			}
		}
		g.dispose();
	}

	private void fondo(Graphics2D g, int i, double x, double y0, double w, boolean primeraFila, boolean ultima) {
		Plaza p = plazas.get(i);
		double suelo = y0 + PARED;
		boolean sigue = !ultima && plazas.get(i + 1).zona == p.zona;
		boolean rotula = p.primera || primeraFila;
		double izq = x + (rotula ? 6 : 0), der = x + w - (sigue ? 0 : 6);
		// una sola puerta por zona, aunque tenga varias plazas
		Rectangle2D.Double puerta = new Rectangle2D.Double(izq, y0 + 18, der - izq, PARED - 18);
		g.setColor(Tema.puerta());
		g.fill(puerta);
		g.setColor(Tema.lama());
		g.setStroke(new BasicStroke(1f));
		for (double y = y0 + 54; y < suelo - 4; y += 13) {
			g.draw(new Line2D.Double(izq, y, der, y));
		}
		double luz = p.cita != null && p.cita.estaEnCurso() ? fase(0.72, 1) : 0;
		double cx = x + w / 2;
		if (luz > 0) {
			double a = Math.min(w * 0.47, 100);
			Path2D.Double cono = new Path2D.Double();
			cono.moveTo(cx - 25, y0 + 50);
			cono.lineTo(cx + 25, y0 + 50);
			cono.lineTo(cx + a, suelo);
			cono.lineTo(cx - a, suelo);
			cono.closePath();
			g.setPaint(new GradientPaint(0, (float) y0 + 50, Tema.alfa(LUZ, (int) ((Tema.oscuro() ? 70 : 235) * luz)), 0, (float) suelo,
					Tema.alfa(LUZ, (int) ((Tema.oscuro() ? 10 : 60) * luz))));
			g.fill(cono);
		}
		g.setColor(Tema.mezcla(Tema.p().bordeFuerte, Tema.p().acento, luz));
		g.fill(new RoundRectangle2D.Double(cx - 26, y0 + 47, 52, 3.4, 3, 3));
		if (rotula) {
			g.setFont(Tema.titular(15f));
			g.setColor(Tema.p().textoSec);
			double max = der - izq - 22 + (sigue ? w : 0);
			g.drawString(Tabla.recortar(p.zona.getCodigo(), g.getFontMetrics(), (int) max), (float) izq + 11,
					(float) y0 + 39);
		}
		// marcas viales entre plazas, en fuga hacia el centro
		g.setColor(Tema.oscuro() ? new Color(0x7C8A83) : Color.WHITE);
		g.setStroke(new BasicStroke(2.4f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER));
		double centro = getWidth() / 2.0;
		for (double lx : sigue ? new double[] { x } : new double[] { x, x + w }) {
			g.draw(new Line2D.Double(lx, suelo + 1, lx + (lx - centro) / getWidth() * 20, suelo + 12));
		}
		if (i == activa) {
			g.setColor(Tema.alfa(Tema.p().acento, 22));
			g.fill(new Rectangle2D.Double(izq, y0 + 18, der - izq, PARED - 18 + PIE - 8));
			if (isFocusOwner()) {
				g.setColor(Tema.p().acento);
				g.setStroke(new BasicStroke(2f));
				g.draw(new Rectangle2D.Double(izq + 1, y0 + 19, der - izq - 2, PARED - 20 + PIE - 8));
			}
		}
	}

	/** Escala común, salvo para lo que no cabe en su plaza. */
	private static double escala(TipoVehiculo tipo, double w) {
		return Math.min(1.45, (w - 20) / (81.5 * Silueta.proporcion(tipo)));
	}

	private void vehiculo(Graphics2D g, Plaza p, double x, double suelo, double w) {
		if (p.cita == null) {
			return;
		}
		double cx = x + w / 2;
		TipoVehiculo tipo = p.cita.getVehiculo().getTipo();
		double e = escala(tipo, w);
		if (p.cita.estaProgramada()) {
			Silueta.contorno(g, tipo, cx, suelo - 1, e, Tema.p().acento, Anim.salida(fase(0.35, 1)));
			return;
		}
		double dx = (1 - Anim.salida(fase(0, 0.7))) * -(cx + 140);
		double alza = 20 * Anim.entradaSalida(fase(0.68, 1));
		double medio = 81.5 * Silueta.proporcion(tipo) * e * 0.42;
		if (alza > 0.5) {
			// tijera del elevador
			double b = medio * 0.62;
			g.setColor(Tema.oscuro() ? new Color(0x6B7872) : new Color(0x87938D));
			g.setStroke(new BasicStroke(2.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g.draw(new Line2D.Double(cx - b, suelo - 1, cx + b, suelo - alza));
			g.draw(new Line2D.Double(cx + b, suelo - 1, cx - b, suelo - alza));
		}
		g.setColor(Tema.oscuro() ? new Color(0x8A9790) : new Color(0x6C7872));
		g.fill(new RoundRectangle2D.Double(cx - medio, suelo - alza - 3, medio * 2, 4, 3, 3));
		Silueta.macizo(g, tipo, cx + dx, suelo - alza - 2, e, -Math.PI / 2 + dx / (8 * e));
	}

	private void pie(Graphics2D g, int i, double x, double suelo, double w) {
		Plaza p = plazas.get(i);
		double cx = x + w / 2;
		int max = (int) w - 16;
		if (p.cita == null) {
			g.setFont(Tema.fs(13f));
			g.setColor(i == activa ? Tema.p().acento : Tema.p().textoTer);
			centrar(g, i == activa ? "Dar una cita" : "Libre", cx, suelo + 30, max);
			return;
		}
		double alfa = fase(0.55, 0.85);
		if (alfa <= 0) {
			return;
		}
		Composite antes = g.getComposite();
		g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, (float) alfa));
		Cita c = p.cita;
		String m = c.getVehiculo().getMatricula();
		Rotulo.placa(g, m, cx - Rotulo.anchoPlaca(m, 21) / 2, suelo + 10, 21);
		g.setFont(Tema.fs(13f));
		g.setColor(Tema.p().texto);
		double y = parrafo(g, c.getMotivo() == null || c.getMotivo().isEmpty() ? "Cita " + t.id(c) : c.getMotivo(), cx,
				suelo + 51, max);
		int hoy = t.hoy();
		String cuando;
		Color color = Tema.p().textoSec;
		if (c.estaProgramada()) {
			boolean tarde = c.getInicio() < hoy;
			cuando = tarde ? "Se esperaba " + Fechas.relativa(c.getInicio(), hoy) : "Entra hoy";
			color = tarde ? Tema.p().aviso : Tema.p().acento;
		} else if (c.getFinEstimado() < hoy) {
			cuando = "Debía salir " + Fechas.relativa(c.getFinEstimado(), hoy);
			color = Tema.p().aviso;
		} else {
			cuando = "Sale " + Fechas.relativa(c.getFinEstimado(), hoy);
		}
		g.setFont(Tema.f(12.6f));
		g.setColor(color);
		centrar(g, Fmt.capitalizar(cuando), cx, y + 18, max);
		g.setComposite(antes);
	}

	/** Hasta dos líneas centradas; devuelve la base de la última. */
	private static double parrafo(Graphics2D g, String s, double cx, double y, int max) {
		FontMetrics fm = g.getFontMetrics();
		if (fm.stringWidth(s) <= max) {
			centrar(g, s, cx, y, max);
			return y;
		}
		int corte = -1;
		for (int i = s.indexOf(' '); i > 0 && fm.stringWidth(s.substring(0, i)) <= max; i = s.indexOf(' ', i + 1)) {
			corte = i;
		}
		if (corte < 0) {
			centrar(g, s, cx, y, max);
			return y;
		}
		centrar(g, s.substring(0, corte), cx, y, max);
		centrar(g, s.substring(corte + 1), cx, y + 16, max);
		return y + 16;
	}

	private static void centrar(Graphics2D g, String s, double cx, double y, int max) {
		FontMetrics fm = g.getFontMetrics();
		String r = Tabla.recortar(s, fm, max);
		g.drawString(r, (float) (cx - fm.stringWidth(r) / 2.0), (float) y);
	}
}
