package taller.ui;

import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JComponent;
import javax.swing.JLayeredPane;
import javax.swing.SwingUtilities;

/** Superposición sobre la ventana (diálogos, popovers, paleta de comandos) con animación de entrada y salida. */
public class Capa extends JComponent {

	public interface Posicion {
		Rectangle calcular(Capa capa, Dimension pref);
	}

	private static final List<Capa> pila = new ArrayList<>();
	private static JLayeredPane raiz;

	private final PanelAnimado contenido;
	private final boolean velo;
	private final Posicion posicion;
	private boolean cerrarAlClicFuera = true;
	private double progreso;
	private boolean cerrando;
	private Runnable alCerrar;
	private Runnable alEnter;
	private int radioSombra = 18;
	private final ComponentAdapter redimension = new ComponentAdapter() {
		@Override
		public void componentResized(ComponentEvent e) {
			setBounds(0, 0, raiz.getWidth(), raiz.getHeight());
			revalidate();
		}
	};

	public static void instalar(JLayeredPane lp) {
		raiz = lp;
	}

	public Capa(PanelAnimado contenido, boolean velo, Posicion posicion) {
		this.contenido = contenido;
		this.velo = velo;
		this.posicion = posicion;
		setLayout(null);
		add(contenido);
		MouseAdapter ma = new MouseAdapter() {
			@Override
			public void mousePressed(MouseEvent e) {
				if (cerrarAlClicFuera && !contenido.getBounds().contains(e.getPoint())) {
					cerrar();
				}
			}
		};
		addMouseListener(ma);
		addMouseMotionListener(new MouseAdapter() {
		});
		addMouseWheelListener(e -> {
		});
	}

	public Capa cerrarAlClicFuera(boolean b) {
		this.cerrarAlClicFuera = b;
		return this;
	}

	public Capa alCerrar(Runnable r) {
		this.alCerrar = r;
		return this;
	}

	public Capa alEnter(Runnable r) {
		this.alEnter = r;
		return this;
	}

	public Capa radioSombra(int r) {
		this.radioSombra = r;
		return this;
	}

	public PanelAnimado contenido() {
		return contenido;
	}

	public void abrir() {
		setBounds(0, 0, raiz.getWidth(), raiz.getHeight());
		raiz.add(this, Integer.valueOf(JLayeredPane.MODAL_LAYER + pila.size()));
		raiz.addComponentListener(redimension);
		pila.add(this);
		doLayout();
		Anim.animar(velo ? 240 : 170, t -> {
			progreso = t;
			aplicar();
		}, null);
	}

	private void aplicar() {
		float a = (float) progreso;
		if (velo) {
			contenido.estado(a, 0, (1 - progreso) * 14, 0.97 + 0.03 * progreso);
		} else {
			contenido.estado(a, 0, -(1 - progreso) * 6, 1);
		}
		repaint();
	}

	public void cerrar() {
		if (cerrando) {
			return;
		}
		cerrando = true;
		pila.remove(this);
		double desde = progreso;
		Anim.animar(150, 0, t -> {
			progreso = desde * (1 - t);
			aplicar();
		}, () -> {
			raiz.removeComponentListener(redimension);
			raiz.remove(this);
			raiz.repaint();
			if (alCerrar != null) {
				alCerrar.run();
			}
		}, Anim::lineal);
	}

	public boolean estaAbierta() {
		return !cerrando && getParent() != null;
	}

	public static Capa superior() {
		return pila.isEmpty() ? null : pila.get(pila.size() - 1);
	}

	public static boolean hayAbiertas() {
		return !pila.isEmpty();
	}

	public static boolean cerrarSuperior() {
		Capa c = superior();
		if (c != null) {
			c.cerrar();
			return true;
		}
		return false;
	}

	/** Cierra el popover superior (no los diálogos con velo). */
	public static void cerrarSuperiorSiPopover() {
		Capa c = superior();
		if (c != null && !c.velo) {
			c.cerrar();
		}
	}

	public static boolean enterSuperior() {
		Capa c = superior();
		if (c != null && c.alEnter != null) {
			c.alEnter.run();
			return true;
		}
		return false;
	}

	@Override
	public void doLayout() {
		Dimension pref = contenido.getPreferredSize();
		contenido.setBounds(posicion.calcular(this, pref));
	}

	@Override
	protected void paintComponent(Graphics g0) {
		Graphics2D g = Tema.g2(g0);
		Tema.Paleta p = Tema.p();
		if (velo) {
			g.setColor(Tema.alfa(p.velo, (int) (p.velo.getAlpha() * progreso)));
			g.fillRect(0, 0, getWidth(), getHeight());
		}
		Rectangle r = contenido.getBounds();
		int capas = 10;
		double dy = velo ? (1 - progreso) * 14 : -(1 - progreso) * 6;
		for (int i = 0; i < capas; i++) {
			double e = i * 1.6;
			int a = (int) ((p.oscuro ? 16 : 7) * progreso * (1 - i / (double) capas));
			g.setColor(Tema.alfa(java.awt.Color.BLACK, a));
			g.fill(new RoundRectangle2D.Double(r.x - e, r.y - e + 6 + dy, r.width + 2 * e, r.height + 2 * e,
					radioSombra + e * 2, radioSombra + e * 2));
		}
		g.dispose();
	}

	// ------------------------------------------------------------ posiciones

	public static Posicion centro(int ancho) {
		return (capa, pref) -> {
			int w = Math.min(ancho, capa.getWidth() - 48);
			int h = Math.min(pref.height, capa.getHeight() - 64);
			return new Rectangle((capa.getWidth() - w) / 2, Math.max(32, (capa.getHeight() - h) / 2 - 10), w, h);
		};
	}

	public static Posicion arriba(int ancho, int y) {
		return (capa, pref) -> {
			int w = Math.min(ancho, capa.getWidth() - 48);
			int h = Math.min(pref.height, capa.getHeight() - y - 32);
			return new Rectangle((capa.getWidth() - w) / 2, y, w, h);
		};
	}

	/** Bajo el componente ancla, alineado a su borde derecho. */
	public static Posicion bajo(Component ancla, int ancho) {
		return (capa, pref) -> {
			Point pt = SwingUtilities.convertPoint(ancla, 0, ancla.getHeight() + 8, capa);
			int x = pt.x + ancla.getWidth() - ancho;
			x = Math.max(12, Math.min(x, capa.getWidth() - ancho - 12));
			int h = Math.min(pref.height, capa.getHeight() - pt.y - 16);
			return new Rectangle(x, pt.y, ancho, h);
		};
	}

	/** Superficie redondeada para el contenido de una capa. */
	public static PanelAnimado superficie(java.awt.LayoutManager lm, int radio) {
		return new PanelAnimado(lm) {
			@Override
			protected void paintComponent(Graphics g0) {
				Graphics2D g = Tema.g2(g0);
				Tema.Paleta p = Tema.p();
				RoundRectangle2D.Double f = new RoundRectangle2D.Double(0.5, 0.5, getWidth() - 1, getHeight() - 1,
						radio, radio);
				g.setColor(p.oscuro ? p.superficieAlt : p.superficie);
				g.fill(f);
				g.setColor(p.borde);
				g.draw(f);
				g.dispose();
			}
		};
	}
}
