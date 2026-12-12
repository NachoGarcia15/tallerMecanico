package taller.ui;

import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntConsumer;

import javax.swing.JComponent;

/** Control segmentado con una píldora que se desliza hasta la opción elegida. */
public class Segmentado extends JComponent {

	private String[] opciones;
	private String[] iconos;
	private int seleccion;
	private int hoverIdx = -1;
	private final Anim.Valor x = new Anim.Valor(this, 0, 0.25);
	private final Anim.Valor ancho = new Anim.Valor(this, 0, 0.25);
	private final List<IntConsumer> oyentes = new ArrayList<>();
	private boolean iniciado;

	public Segmentado(String... opciones) {
		this.opciones = opciones;
		setFont(Tema.fs(12.8f));
		setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		MouseAdapter ma = new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent e) {
				int i = indiceEn(e.getX());
				if (i >= 0 && isEnabled()) {
					seleccionar(i, true);
				}
			}

			@Override
			public void mouseMoved(MouseEvent e) {
				int i = indiceEn(e.getX());
				if (i != hoverIdx) {
					hoverIdx = i;
					repaint();
				}
			}

			@Override
			public void mouseExited(MouseEvent e) {
				hoverIdx = -1;
				repaint();
			}
		};
		addMouseListener(ma);
		addMouseMotionListener(ma);
	}

	public Segmentado iconos(String... iconos) {
		this.iconos = iconos;
		revalidate();
		return this;
	}

	public void setOpciones(String... op) {
		this.opciones = op;
		if (iniciado) {
			double[] pos = posicion(seleccion);
			x.fijar(pos[0]);
			ancho.fijar(pos[1]);
		}
		revalidate();
		repaint();
	}

	public int sel() {
		return seleccion;
	}

	public String texto() {
		return opciones[seleccion];
	}

	public Segmentado alCambiar(IntConsumer c) {
		oyentes.add(c);
		return this;
	}

	public void seleccionar(int i, boolean notificar) {
		if (i < 0 || i >= opciones.length) {
			return;
		}
		boolean cambio = i != seleccion;
		seleccion = i;
		double[] pos = posicion(i);
		if (iniciado) {
			x.ir(pos[0]);
			ancho.ir(pos[1]);
		}
		repaint();
		if (notificar && cambio) {
			for (IntConsumer c : oyentes) {
				c.accept(i);
			}
		}
	}

	private int anchoOpcion(int i) {
		FontMetrics fm = getFontMetrics(getFont());
		int w = (int) Math.ceil(Rotulo.ancho(opciones[i], fm.getFont())) + 28;
		if (iconos != null && i < iconos.length && iconos[i] != null) {
			w += 22;
		}
		return w;
	}

	private double[] posicion(int i) {
		double total = 0;
		for (int k = 0; k < opciones.length; k++) {
			total += anchoOpcion(k);
		}
		double factor = getWidth() > 0 ? (getWidth() - 8) / total : 1;
		double px = 4;
		for (int k = 0; k < i; k++) {
			px += anchoOpcion(k) * factor;
		}
		return new double[] { px, anchoOpcion(i) * factor };
	}

	private int indiceEn(int mx) {
		for (int i = 0; i < opciones.length; i++) {
			double[] p = posicion(i);
			if (mx >= p[0] && mx < p[0] + p[1]) {
				return i;
			}
		}
		return -1;
	}

	@Override
	public Dimension getPreferredSize() {
		int w = 8;
		for (int i = 0; i < opciones.length; i++) {
			w += anchoOpcion(i);
		}
		return new Dimension(w, 38);
	}

	@Override
	public void setBounds(int x0, int y0, int w, int h) {
		boolean cambioAncho = w != getWidth();
		super.setBounds(x0, y0, w, h);
		double[] pos = posicion(seleccion);
		if (!iniciado || cambioAncho) {
			x.fijar(pos[0]);
			ancho.fijar(pos[1]);
			iniciado = true;
		}
	}

	@Override
	protected void paintComponent(Graphics g0) {
		Graphics2D g = Tema.g2(g0);
		Tema.Paleta p = Tema.p();
		double w = getWidth(), h = getHeight();
		g.setColor(Tema.alfa(p.texto, p.oscuro ? 18 : 14));
		g.fill(new RoundRectangle2D.Double(0, 0, w, h, 12, 12));
		for (int i = 0; i < opciones.length; i++) {
			if (i == hoverIdx && i != seleccion) {
				double[] pos = posicion(i);
				g.setColor(Tema.alfa(p.texto, 10));
				g.fill(new RoundRectangle2D.Double(pos[0], 4, pos[1], h - 8, 9, 9));
			}
		}
		if (!p.oscuro) {
			g.setColor(Tema.alfa(java.awt.Color.BLACK, 14));
			g.fill(new RoundRectangle2D.Double(x.get(), 5, ancho.get(), h - 8, 9, 9));
		}
		g.setColor(p.oscuro ? Tema.mezcla(p.superficieHover, p.bordeFuerte, 0.5) : p.superficie);
		g.fill(new RoundRectangle2D.Double(x.get(), 4, ancho.get(), h - 8, 9, 9));
		g.setFont(getFont());
		FontMetrics fm = g.getFontMetrics();
		for (int i = 0; i < opciones.length; i++) {
			double[] pos = posicion(i);
			boolean s = i == seleccion;
			java.awt.Color c = s ? p.texto : (i == hoverIdx ? p.texto : p.textoSec);
			double tw = Rotulo.ancho(opciones[i], getFont());
			boolean conIcono = iconos != null && i < iconos.length && iconos[i] != null;
			double total = tw + (conIcono ? 22 : 0);
			double tx = pos[0] + (pos[1] - total) / 2;
			if (conIcono) {
				Iconos.pintar(g, iconos[i], tx, (h - 16) / 2, 16, s ? p.acento : c);
				tx += 22;
			}
			Rotulo.pintar(g, opciones[i], tx, (h - fm.getHeight()) / 2 + fm.getAscent(), 1000, getFont(), c);
		}
		g.dispose();
	}
}
