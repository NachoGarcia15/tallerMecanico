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

/** Superficie redondeada con borde fino; opcionalmente clicable con elevación al pasar el ratón. */
public class Tarjeta extends JPanel {

	private Runnable alClic;
	private final Anim.Valor hover = new Anim.Valor(this, 0);
	private int radio = 16;
	private boolean resaltada;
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

	@Override
	protected void paintComponent(Graphics g0) {
		Graphics2D g = Tema.g2(g0);
		Tema.Paleta p = Tema.p();
		double h = hover.get();
		double w = getWidth(), alto = getHeight();
		double lift = h * 2;
		if (!p.oscuro) {
			for (int i = 3; i >= 1; i--) {
				g.setColor(Tema.alfa(java.awt.Color.BLACK, (int) ((5 + 7 * h) / i)));
				g.fill(new RoundRectangle2D.Double(0.5, 0.5 + i + lift * 0.5 - lift, w - 1, alto - 1 - i, radio, radio));
			}
		}
		RoundRectangle2D.Double forma = new RoundRectangle2D.Double(0.5, 0.5 - lift, w - 1, alto - 1.5, radio, radio);
		g.setColor(fondo != null ? fondo.get() : p.superficie);
		g.fill(forma);
		g.setStroke(new BasicStroke(1f));
		g.setColor(resaltada ? Tema.alfa(p.acento, 150) : Tema.mezcla(p.borde, p.bordeFuerte, h));
		g.draw(forma);
		g.dispose();
	}

	@Override
	protected void paintChildren(Graphics g) {
		double lift = hover.get() * 2;
		if (lift > 0.01) {
			Graphics2D g2 = (Graphics2D) g.create();
			g2.translate(0, -lift);
			super.paintChildren(g2);
			g2.dispose();
		} else {
			super.paintChildren(g);
		}
	}
}
