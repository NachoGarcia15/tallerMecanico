package taller.ui;

import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Insets;
import java.awt.LayoutManager;

import javax.swing.JComponent;

/** Gestores de disposición sencillos y predecibles: Pila (vertical), Fila (horizontal) y Rejilla. */
public final class Disposicion {

	public static final String EXPANDIR = "taller.expandir";
	public static final String SPAN = "taller.span";
	public static final String ESTIRAR = "taller.estirar";

	private Disposicion() {
	}

	/** Hijos uno debajo de otro, cada uno con todo el ancho y su altura preferida. */
	public static final class Pila implements LayoutManager {
		private final int gap;
		private final int anchoMax;

		public Pila(int gap) {
			this(gap, 0);
		}

		public Pila(int gap, int anchoMax) {
			this.gap = gap;
			this.anchoMax = anchoMax;
		}

		@Override
		public void addLayoutComponent(String name, Component comp) {
		}

		@Override
		public void removeLayoutComponent(Component comp) {
		}

		@Override
		public Dimension preferredLayoutSize(Container p) {
			Insets in = p.getInsets();
			int w = 0, h = 0, n = 0;
			int anchoDisp = p.getWidth() > 0 ? p.getWidth() - in.left - in.right : 0;
			if (anchoMax > 0 && anchoDisp > anchoMax) {
				anchoDisp = anchoMax;
			}
			for (Component c : p.getComponents()) {
				if (!c.isVisible()) {
					continue;
				}
				Dimension d = alturaPara(c, anchoDisp);
				w = Math.max(w, d.width);
				h += d.height;
				n++;
			}
			h += Math.max(0, n - 1) * gap;
			return new Dimension(w + in.left + in.right, h + in.top + in.bottom);
		}

		private static Dimension alturaPara(Component c, int ancho) {
			if (ancho > 0 && c instanceof JComponent jc && c.getWidth() != ancho) {
				// fuerza el cálculo con el ancho real (para textos que se ajustan)
				Dimension d = jc.getPreferredSize();
				return d;
			}
			return c.getPreferredSize();
		}

		@Override
		public Dimension minimumLayoutSize(Container p) {
			return preferredLayoutSize(p);
		}

		@Override
		public void layoutContainer(Container p) {
			Insets in = p.getInsets();
			int ancho = p.getWidth() - in.left - in.right;
			int x = in.left;
			if (anchoMax > 0 && ancho > anchoMax) {
				x += (ancho - anchoMax) / 2;
				ancho = anchoMax;
			}
			int y = in.top;
			for (Component c : p.getComponents()) {
				if (!c.isVisible()) {
					continue;
				}
				c.setSize(ancho, c.getHeight() > 0 ? c.getHeight() : 10);
				int h = c.getPreferredSize().height;
				c.setBounds(x, y, ancho, h);
				y += h + gap;
			}
		}
	}

	/** Hijos en horizontal, centrados en vertical; los marcados con EXPANDIR reparten el sobrante. */
	public static final class Fila implements LayoutManager {
		private final int gap;

		public Fila(int gap) {
			this.gap = gap;
		}

		@Override
		public void addLayoutComponent(String name, Component comp) {
		}

		@Override
		public void removeLayoutComponent(Component comp) {
		}

		@Override
		public Dimension preferredLayoutSize(Container p) {
			Insets in = p.getInsets();
			int w = 0, h = 0, n = 0;
			for (Component c : p.getComponents()) {
				if (!c.isVisible()) {
					continue;
				}
				Dimension d = c.getPreferredSize();
				w += d.width;
				h = Math.max(h, d.height);
				n++;
			}
			w += Math.max(0, n - 1) * gap;
			return new Dimension(w + in.left + in.right, h + in.top + in.bottom);
		}

		@Override
		public Dimension minimumLayoutSize(Container p) {
			return preferredLayoutSize(p);
		}

		@Override
		public void layoutContainer(Container p) {
			Insets in = p.getInsets();
			int ancho = p.getWidth() - in.left - in.right;
			int alto = p.getHeight() - in.top - in.bottom;
			int fijo = 0, nExp = 0, n = 0;
			for (Component c : p.getComponents()) {
				if (!c.isVisible()) {
					continue;
				}
				n++;
				if (expande(c)) {
					nExp++;
				} else {
					fijo += c.getPreferredSize().width;
				}
			}
			int sobra = Math.max(0, ancho - fijo - Math.max(0, n - 1) * gap);
			int x = in.left;
			for (Component c : p.getComponents()) {
				if (!c.isVisible()) {
					continue;
				}
				Dimension d = c.getPreferredSize();
				int w = expande(c) ? sobra / Math.max(1, nExp) : d.width;
				if (!expande(c) && nExp == 0 && x + w > in.left + ancho) {
					w = Math.max(0, in.left + ancho - x);
				}
				boolean estira = c instanceof JComponent jc && Boolean.TRUE.equals(jc.getClientProperty(ESTIRAR));
				int h = estira ? alto : Math.min(alto, d.height);
				c.setBounds(x, in.top + (alto - h) / 2, w, h);
				x += w + gap;
			}
		}

		private static boolean expande(Component c) {
			return c instanceof JComponent jc && Boolean.TRUE.equals(jc.getClientProperty(EXPANDIR));
		}
	}

	/** Rejilla de columnas iguales; un hijo con SPAN=n ocupa n columnas. */
	public static final class Rejilla implements LayoutManager {
		private final int cols, gapX, gapY;

		public Rejilla(int cols, int gapX, int gapY) {
			this.cols = cols;
			this.gapX = gapX;
			this.gapY = gapY;
		}

		private static int span(Component c) {
			if (c instanceof JComponent jc && jc.getClientProperty(SPAN) instanceof Integer i) {
				return i;
			}
			return 1;
		}

		@Override
		public void addLayoutComponent(String name, Component comp) {
		}

		@Override
		public void removeLayoutComponent(Component comp) {
		}

		@Override
		public Dimension preferredLayoutSize(Container p) {
			Insets in = p.getInsets();
			int col = 0, filaH = 0, h = 0, filas = 0, maxW = 0;
			for (Component c : p.getComponents()) {
				if (!c.isVisible()) {
					continue;
				}
				int s = Math.min(cols, span(c));
				if (col + s > cols) {
					h += filaH;
					filas++;
					col = 0;
					filaH = 0;
				}
				Dimension d = c.getPreferredSize();
				filaH = Math.max(filaH, d.height);
				maxW = Math.max(maxW, d.width / s);
				col += s;
			}
			if (col > 0) {
				h += filaH;
				filas++;
			}
			h += Math.max(0, filas - 1) * gapY;
			return new Dimension(maxW * cols + (cols - 1) * gapX + in.left + in.right, h + in.top + in.bottom);
		}

		@Override
		public Dimension minimumLayoutSize(Container p) {
			return preferredLayoutSize(p);
		}

		@Override
		public void layoutContainer(Container p) {
			Insets in = p.getInsets();
			int ancho = p.getWidth() - in.left - in.right;
			double celda = (ancho - (cols - 1) * gapX) / (double) cols;
			java.util.List<Component> fila = new java.util.ArrayList<>();
			int col = 0;
			int y = in.top;
			Component[] comps = p.getComponents();
			for (int i = 0; i <= comps.length; i++) {
				Component c = i < comps.length ? comps[i] : null;
				if (c != null && !c.isVisible()) {
					continue;
				}
				int s = c == null ? 0 : Math.min(cols, span(c));
				if (c == null || col + s > cols) {
					int filaH = 0;
					for (Component f : fila) {
						filaH = Math.max(filaH, f.getPreferredSize().height);
					}
					int cc = 0;
					for (Component f : fila) {
						int fs = Math.min(cols, span(f));
						int x = (int) Math.round(in.left + cc * (celda + gapX));
						int w = (int) Math.round(fs * celda + (fs - 1) * gapX);
						f.setBounds(x, y, w, filaH);
						cc += fs;
					}
					y += filaH + gapY;
					fila.clear();
					col = 0;
				}
				if (c != null) {
					fila.add(c);
					col += s;
				}
			}
		}
	}
}
