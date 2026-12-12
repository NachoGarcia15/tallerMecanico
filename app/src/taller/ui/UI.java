package taller.ui;

import java.awt.Component;
import java.awt.Dimension;
import java.awt.LayoutManager;

import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

/** Fábricas de contenedores transparentes y utilidades de composición. */
public final class UI {

	private UI() {
	}

	public static JPanel panel(LayoutManager lm) {
		JPanel p = new JPanel(lm);
		p.setOpaque(false);
		return p;
	}

	public static JPanel pila(int gap, Component... cs) {
		JPanel p = panel(new Disposicion.Pila(gap));
		for (Component c : cs) {
			if (c != null) {
				p.add(c);
			}
		}
		return p;
	}

	public static JPanel fila(int gap, Component... cs) {
		JPanel p = panel(new Disposicion.Fila(gap));
		for (Component c : cs) {
			if (c != null) {
				p.add(c);
			}
		}
		return p;
	}

	public static JPanel rejilla(int cols, int gap, Component... cs) {
		JPanel p = panel(new Disposicion.Rejilla(cols, gap, gap));
		for (Component c : cs) {
			if (c != null) {
				p.add(c);
			}
		}
		return p;
	}

	public static <T extends JComponent> T expandir(T c) {
		c.putClientProperty(Disposicion.EXPANDIR, Boolean.TRUE);
		return c;
	}

	public static <T extends JComponent> T estirar(T c) {
		c.putClientProperty(Disposicion.ESTIRAR, Boolean.TRUE);
		return c;
	}

	public static <T extends JComponent> T span(T c, int n) {
		c.putClientProperty(Disposicion.SPAN, n);
		return c;
	}

	public static <T extends JComponent> T margen(T c, int t, int l, int b, int r) {
		c.setBorder(new EmptyBorder(t, l, b, r));
		return c;
	}

	/** Hueco flexible que empuja a los demás en una Fila. */
	public static JComponent hueco() {
		JPanel p = panel(null);
		p.setPreferredSize(new Dimension(0, 0));
		return expandir(p);
	}

	public static JComponent espacio(int w, int h) {
		JPanel p = panel(null);
		p.setPreferredSize(new Dimension(w, h));
		return p;
	}

	public static JComponent anchoFijo(JComponent c, int w) {
		JPanel p = panel(new java.awt.BorderLayout());
		p.add(c);
		p.setPreferredSize(new Dimension(w, c.getPreferredSize().height));
		return p;
	}
}
