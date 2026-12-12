package taller.ui;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.KeyEventDispatcher;
import java.awt.KeyboardFocusManager;
import java.awt.RadialGradientPaint;
import java.awt.Shape;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.AffineTransform;
import java.awt.geom.PathIterator;

import javax.swing.JComponent;
import javax.swing.JLayeredPane;
import javax.swing.Timer;

/**
 * Animación de entrada: se dibuja el contorno del coche, la baldosa se materializa a su alrededor, las ruedas giran
 * sobre la carretera, aparece el nombre letra a letra y, al final, el logotipo vuela a su sitio en la barra lateral
 * mientras el fondo se desvanece y deja ver la aplicación. Un clic o una tecla la adelantan.
 */
public final class Intro extends JComponent {

	private static final int FIN_SALIDA = 3000;
	private static final int INICIO_SALIDA = 2350;

	private static boolean visible;

	/** True mientras la animación tapa la ventana. */
	static boolean visible() {
		return visible;
	}

	private final JLayeredPane capa;
	private final Timer timer;
	private final ComponentAdapter redimension;
	private final KeyEventDispatcher teclas;
	private long inicio = -1;
	private double desfase;
	private double ms;

	private Intro(JLayeredPane capa) {
		this.capa = capa;
		setOpaque(false);
		addMouseListener(new MouseAdapter() {
			@Override
			public void mousePressed(MouseEvent e) {
				saltar();
			}
		});
		redimension = new ComponentAdapter() {
			@Override
			public void componentResized(ComponentEvent e) {
				setBounds(0, 0, capa.getWidth(), capa.getHeight());
			}
		};
		teclas = e -> {
			if (e.getID() == KeyEvent.KEY_PRESSED) {
				saltar();
			}
			return true;
		};
		timer = new Timer(15, e -> {
			long ahora = System.nanoTime();
			if (inicio < 0) {
				inicio = ahora;
			}
			ms = (ahora - inicio) / 1_000_000.0 + desfase;
			repaint();
			if (ms >= FIN_SALIDA) {
				terminar();
			}
		});
	}

	/** Muestra la animación sobre la ventana (antes de hacerla visible). */
	public static void mostrar(JLayeredPane capa) {
		if (System.getProperty("taller.sinIntro") != null || !Anim.activas) {
			return;
		}
		Intro i = new Intro(capa);
		capa.add(i, Integer.valueOf(JLayeredPane.DRAG_LAYER + 50));
		i.setBounds(0, 0, capa.getWidth(), capa.getHeight());
		capa.addComponentListener(i.redimension);
		KeyboardFocusManager.getCurrentKeyboardFocusManager().addKeyEventDispatcher(i.teclas);
		i.timer.setInitialDelay(120);
		i.timer.start();
		visible = true;
	}

	/** Fotograma de la animación en el instante t (ms), para revisarla sin ventana. */
	public static java.awt.image.BufferedImage fotograma(int w, int h, double t) {
		Intro i = new Intro(new JLayeredPane());
		i.setSize(w, h);
		i.ms = t;
		java.awt.image.BufferedImage img = new java.awt.image.BufferedImage(w, h, java.awt.image.BufferedImage.TYPE_INT_RGB);
		Graphics2D g = img.createGraphics();
		g.setColor(Tema.p().fondo);
		g.fillRect(0, 0, w, h);
		i.paintComponent(g);
		g.dispose();
		return img;
	}

	private void saltar() {
		if (ms < INICIO_SALIDA) {
			desfase += INICIO_SALIDA - ms;
		}
	}

	private void terminar() {
		timer.stop();
		visible = false;
		KeyboardFocusManager.getCurrentKeyboardFocusManager().removeKeyEventDispatcher(teclas);
		capa.removeComponentListener(redimension);
		capa.remove(this);
		capa.repaint();
	}

	// ------------------------------------------------------------------ tiempo

	/** Progreso 0–1 entre a y b (ms). */
	private double fase(double a, double b) {
		return Math.max(0, Math.min(1, (ms - a) / (b - a)));
	}

	private static double suave(double t) {
		return Anim.salida(t);
	}

	// ------------------------------------------------------------------ pintado

	@Override
	protected void paintComponent(Graphics g0) {
		Graphics2D g = Tema.g2(g0);
		int w = getWidth(), h = getHeight();
		double salida = Anim.entradaSalida(fase(INICIO_SALIDA, FIN_SALIDA - 80));
		double fondo = 1 - fase(INICIO_SALIDA + 120, FIN_SALIDA);

		// fondo verde con un halo central
		g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, (float) fondo));
		g.setColor(Logo.NOCHE);
		g.fillRect(0, 0, w, h);
		float r = (float) Math.max(w, h) * 0.6f;
		g.setPaint(new RadialGradientPaint(w / 2f, h * 0.44f, r, new float[] { 0f, 1f },
				new Color[] { new Color(0x1F5140), new Color(0x0C1F18) }));
		g.fillRect(0, 0, w, h);
		g.setComposite(AlphaComposite.SrcOver);

		// tamaño y posición del logotipo (vuela hacia la barra lateral al salir)
		double grande = Math.min(w, h) * 0.30;
		double gx = (w - grande) / 2, gy = h * 0.40 - grande / 2;
		double size = grande + (36 - grande) * salida;
		double lx = gx + (20 - gx) * salida, ly = gy + (24 - gy) * salida;
		Logo.Piezas p = Logo.piezas(lx, ly, size);

		// baldosa
		double baldosa = suave(fase(950, 1450));
		if (baldosa > 0) {
			Graphics2D gb = (Graphics2D) g.create();
			double esc = 0.82 + 0.18 * baldosa;
			gb.translate(lx + size / 2, ly + size / 2);
			gb.scale(esc, esc);
			gb.translate(-(lx + size / 2), -(ly + size / 2));
			gb.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, (float) baldosa));
			Logo.baldosa(gb, p, lx, ly, size);
			gb.dispose();
		}

		// contorno que se traza
		double trazo = suave(fase(120, 1150));
		double sinContorno = fase(1250, 1600);
		if (trazo > 0 && sinContorno < 1) {
			Graphics2D gc = (Graphics2D) g.create();
			gc.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, (float) (1 - sinContorno)));
			gc.setColor(Logo.CIAN);
			float grosor = (float) Math.max(1.4, size / 120);
			trazar(gc, p.cuerpo(), trazo, grosor);
			trazar(gc, p.ventanas(), fase(400, 1200), grosor * 0.8f);
			for (Shape s : p.ruedas()) {
				trazar(gc, s, suave(fase(550, 1250)), grosor);
			}
			gc.dispose();
		}

		// carretera, relleno y ruedas que giran hasta detenerse
		Logo.carretera(g, p, suave(fase(900, 1500)));
		double relleno = suave(fase(1050, 1500));
		if (relleno > 0) {
			double giro = -Math.PI / 2 + 9 * suave(fase(300, 2300));
			Logo.coche(g, p, size >= 40, giro, (float) relleno, false);
		}

		// nombre letra a letra y lema
		double nombre = 1 - fase(INICIO_SALIDA, INICIO_SALIDA + 250);
		if (nombre > 0) {
			Font f = Tema.titular((float) Math.max(30, grande * 0.26));
			g.setFont(f);
			FontMetrics fm = g.getFontMetrics();
			String n = Logo.NOMBRE;
			double x = (w - fm.stringWidth(n)) / 2.0;
			double base = gy + grande + grande * 0.30;
			for (int i = 0; i < n.length(); i++) {
				double t = suave(fase(1350 + i * 70, 1750 + i * 70));
				String c = n.substring(i, i + 1);
				g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, (float) (t * nombre)));
				g.setColor(Logo.HIELO);
				g.drawString(c, (float) x, (float) (base + (1 - t) * 14));
				x += fm.stringWidth(c);
			}
			double lema = suave(fase(1800, 2250)) * nombre;
			if (lema > 0) {
				Font fl = Tema.f((float) Math.max(14, grande * 0.07));
				g.setFont(fl);
				FontMetrics fml = g.getFontMetrics();
				String s = "Gestión de taller mecánico";
				g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, (float) lema));
				g.setColor(Logo.ACERO);
				g.drawString(s, (float) ((w - fml.stringWidth(s)) / 2.0), (float) (base + grande * 0.15 + (1 - lema) * 6));
				// línea fina bajo el lema que crece desde el centro
				double ancho = grande * 0.9 * lema;
				g.setColor(new Color(207, 230, 218, (int) (120 * lema)));
				g.fill(new java.awt.geom.RoundRectangle2D.Double(w / 2.0 - ancho / 2, base + grande * 0.22, ancho, 1.6, 1.6,
						1.6));
			}
			g.setComposite(AlphaComposite.SrcOver);
		}
		g.dispose();
	}

	/** Dibuja la fracción 'progreso' del contorno de la forma. */
	static void trazar(Graphics2D g, Shape s, double progreso, float grosor) {
		if (progreso <= 0) {
			return;
		}
		double largo = longitud(s);
		float visible = (float) (largo * progreso);
		g.setStroke(new BasicStroke(grosor, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 10f,
				new float[] { Math.max(0.01f, visible), (float) largo + 1 }, 0f));
		g.draw(s);
	}

	private static double longitud(Shape s) {
		PathIterator it = s.getPathIterator(new AffineTransform(), 0.5);
		double[] c = new double[6];
		double x = 0, y = 0, x0 = 0, y0 = 0, total = 0;
		while (!it.isDone()) {
			int tipo = it.currentSegment(c);
			if (tipo == PathIterator.SEG_MOVETO) {
				x = x0 = c[0];
				y = y0 = c[1];
			} else if (tipo == PathIterator.SEG_LINETO) {
				total += Math.hypot(c[0] - x, c[1] - y);
				x = c[0];
				y = c[1];
			} else if (tipo == PathIterator.SEG_CLOSE) {
				total += Math.hypot(x0 - x, y0 - y);
				x = x0;
				y = y0;
			}
			it.next();
		}
		return total;
	}
}
