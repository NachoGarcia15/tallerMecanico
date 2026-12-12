package taller.ui;

import java.awt.BasicStroke;
import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;

import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;

/** Superficie lisa, sin borde ni sombra; opcionalmente clicable. */
public class Tarjeta extends JPanel {

	private Runnable alClic;
	private final Anim.Valor hover = new Anim.Valor(this, 0);
	private int radio = 16;
	private boolean resaltada, plana;
	private java.util.function.Supplier<java.awt.Color> fondo;

	public Tarjeta(LayoutManager lm) {
		super(lm);
		setOpaque(false);
		setBorder(new EmptyBorder(20, 22, 20, 22));
	}

	public Tarjeta() {
		this(new Disposicion.Pila(12));
	}

	public static Tarjeta con(int pad, java.awt.Component... cs) {
		Tarjeta t = new Tarjeta(new Disposicion.Pila(12));
		t.setBorder(new EmptyBorder(pad, pad + 2, pad, pad + 2));
		for (java.awt.Component c : cs) {
			t.add(c);
		}
		return t;
	}

	public Tarjeta padding(int t, int l, int b, int r) {
		setBorder(new EmptyBorder(t, l, b, r));
		return this;
	}

	public Tarjeta radio(int r) {
		this.radio = r;
		return this;
	}

	public Tarjeta resaltada(boolean r) {
		this.resaltada = r;
		repaint();
		return this;
	}

	public Tarjeta fondo(java.util.function.Supplier<java.awt.Color> f) {
		this.fondo = f;
		return this;
	}

	public Tarjeta clicable(Runnable r) {
		this.alClic = r;
		setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		MouseAdapter ma = new MouseAdapter() {
			@Override
			public void mouseEntered(MouseEvent e) {
				hover.ir(1);
			}

			@Override
			public void mouseExited(MouseEvent e) {
				if (!contains(SwingUtilities.convertPoint(e.getComponent(), e.getPoint(), Tarjeta.this))) {
					hover.ir(0);
				}
			}

			@Override
			public void mouseClicked(MouseEvent e) {
				if (SwingUtilities.isLeftMouseButton(e) && alClic != null) {
					alClic.run();
				}
			}
		};
		addMouseListener(ma);
		return this;
	}

	/** Sin relleno propio: solo se marca al pasar el ratón (para agrupar varias dentro de otra). */
	public Tarjeta plana() {
		this.plana = true;
		return this;
	}

	@Override
	protected void paintComponent(Graphics g0) {
		Graphics2D g = Tema.g2(g0);
		Tema.Paleta p = Tema.p();
		double h = hover.get();
		RoundRectangle2D.Double forma = new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), radio, radio);
		if (plana) {
			g.setColor(Tema.alfa(p.superficieHover, (int) (255 * h)));
		} else {
			g.setColor(Tema.mezcla(fondo != null ? fondo.get() : p.superficie, p.superficieHover, h * 0.8));
		}
		g.fill(forma);
		if (resaltada) {
			g.setStroke(new BasicStroke(1.6f));
			g.setColor(p.acento);
			g.draw(new RoundRectangle2D.Double(0.8, 0.8, getWidth() - 1.6, getHeight() - 1.6, radio, radio));
		}
		g.dispose();
	}
}
