package taller.ui;

import java.awt.BasicStroke;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.List;
import java.util.function.Function;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JList;
import javax.swing.JScrollPane;
import javax.swing.ListCellRenderer;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicComboPopup;
import javax.swing.plaf.basic.ComboPopup;

/** Lista desplegable con aspecto propio. Muestra cada elemento con la función de formato dada. */
public class Desplegable<T> extends JComboBox<T> {

	private final Function<T, String> fmt;
	private Function<T, String> icono;
	private final Anim.Valor hover = new Anim.Valor(this, 0);
	private String placeholder = "Selecciona…";

	public Desplegable(List<T> items, Function<T, String> fmt) {
		this.fmt = fmt;
		for (T t : items) {
			addItem(t);
		}
		setUI(new UI());
		setOpaque(false);
		setFont(Tema.f(13.5f));
		setMaximumRowCount(9);
		setFocusable(true);
		setRenderer(new Renderer());
		MouseAdapter ma = new MouseAdapter() {
			@Override
			public void mouseEntered(MouseEvent e) {
				hover.ir(1);
			}

			@Override
			public void mouseExited(MouseEvent e) {
				hover.ir(0);
			}
		};
		addMouseListener(ma);
		addFocusListener(new FocusAdapter() {
			@Override
			public void focusGained(FocusEvent e) {
				repaint();
			}

			@Override
			public void focusLost(FocusEvent e) {
				repaint();
			}
		});
	}

	public Desplegable<T> iconos(Function<T, String> icono) {
		this.icono = icono;
		return this;
	}

	/** Indica si la lista contiene un elemento nulo con texto propio («Todos», «Sin…»). */
	boolean admiteNulo() {
		for (int i = 0; i < getItemCount(); i++) {
			if (getItemAt(i) == null) {
				return true;
			}
		}
		return false;
	}

	public Desplegable<T> placeholder(String p) {
		this.placeholder = p;
		return this;
	}

	@SuppressWarnings("unchecked")
	public T sel() {
		return (T) getSelectedItem();
	}

	public void alCambiar(Runnable r) {
		addActionListener(e -> r.run());
	}

	public void setItems(List<T> items, T seleccionado) {
		removeAllItems();
		for (T t : items) {
			addItem(t);
		}
		setSelectedItem(seleccionado);
	}

	String texto(T t) {
		if (t == null) {
			try {
				return fmt.apply(null);
			} catch (RuntimeException e) {
				return null;
			}
		}
		return fmt.apply(t);
	}

	@Override
	public Dimension getPreferredSize() {
		Dimension d = super.getPreferredSize();
		return new Dimension(Math.max(140, d.width + 20), 40);
	}

	@Override
	public void updateUI() {
		if (getUI() instanceof Desplegable.UI) {
			return;
		}
		super.updateUI();
	}

	private final class Renderer extends JComponent implements ListCellRenderer<T> {
		private T valor;
		private boolean sel;

		@Override
		public Component getListCellRendererComponent(JList<? extends T> list, T value, int index, boolean isSelected,
				boolean cellHasFocus) {
			this.valor = value;
			this.sel = isSelected;
			setFont(Tema.f(13.5f));
			return this;
		}

		@Override
		public Dimension getPreferredSize() {
			FontMetrics fm = getFontMetrics(Tema.f(13.5f));
			String s = texto(valor);
			return new Dimension((s == null ? 60 : (int) Rotulo.ancho(s, fm.getFont())) + 60, 36);
		}

		@Override
		protected void paintComponent(Graphics g0) {
			Graphics2D g = Tema.g2(g0);
			Tema.Paleta p = Tema.p();
			if (sel) {
				g.setColor(p.superficieHover);
				g.fill(new RoundRectangle2D.Double(4, 1, getWidth() - 8, getHeight() - 2, 8, 8));
			}
			int x = 12;
			if (icono != null && valor != null && icono.apply(valor) != null) {
				Iconos.pintar(g, icono.apply(valor), x, (getHeight() - 16) / 2.0, 16, p.textoSec);
				x += 24;
			}
			g.setFont(getFont());
			g.setColor(p.texto);
			FontMetrics fm = g.getFontMetrics();
			String s = texto(valor);
			if (s != null) {
				Rotulo.pintar(g, s, x, (getHeight() - fm.getHeight()) / 2.0 + fm.getAscent(), getWidth() - x - 30, getFont(), p.texto);
			}
			if (valor != null && valor.equals(getSelectedItem())) {
				Iconos.pintar(g, "check", getWidth() - 28, (getHeight() - 15) / 2.0, 15, p.acento);
			}
			g.dispose();
		}
	}

	private final class UI extends BasicComboBoxUI {
		@Override
		protected JButton createArrowButton() {
			JButton b = new JButton();
			b.setOpaque(false);
			b.setContentAreaFilled(false);
			b.setBorderPainted(false);
			b.setFocusable(false);
			b.setBorder(BorderFactory.createEmptyBorder());
			return b;
		}

		@Override
		protected ComboPopup createPopup() {
			BasicComboPopup popup = new BasicComboPopup(comboBox) {
				@Override
				protected void configurePopup() {
					super.configurePopup();
					setBorder(BorderFactory.createCompoundBorder(
							BorderFactory.createLineBorder(Tema.p().borde),
							BorderFactory.createEmptyBorder(4, 0, 4, 0)));
				}

				@Override
				public void show() {
					setBorder(BorderFactory.createCompoundBorder(
							BorderFactory.createLineBorder(Tema.p().borde),
							BorderFactory.createEmptyBorder(4, 0, 4, 0)));
					setBackground(Tema.p().superficie);
					list.setBackground(Tema.p().superficie);
					super.show();
				}

				@Override
				protected JScrollPane createScroller() {
					JScrollPane sp = super.createScroller();
					sp.setBorder(BorderFactory.createEmptyBorder());
					sp.getVerticalScrollBar().setUI(new Desplazable.BarraUI());
					sp.getVerticalScrollBar().setPreferredSize(new Dimension(10, 10));
					return sp;
				}
			};
			return popup;
		}

		@Override
		@SuppressWarnings("unchecked")
		public void paint(Graphics g0, JComponent c) {
			Graphics2D g = Tema.g2(g0);
			Tema.Paleta p = Tema.p();
			double w = c.getWidth(), h = c.getHeight();
			RoundRectangle2D.Double forma = new RoundRectangle2D.Double(0.5, 0.5, w - 1, h - 1, 12, 12);
			g.setColor(Tema.mezcla(p.oscuro ? Tema.mezcla(p.superficie, p.fondo, 0.45) : p.superficie, p.superficieHover,
					hover.get() * 0.7));
			g.fill(forma);
			boolean foco = comboBox.hasFocus() || isPopupVisible(comboBox);
			if (foco) {
				g.setColor(Tema.alfa(p.acento, 45));
				g.setStroke(new BasicStroke(3.5f));
				g.draw(forma);
			}
			g.setStroke(new BasicStroke(1f));
			g.setColor(foco ? p.acento : p.bordeFuerte);
			g.draw(forma);
			@SuppressWarnings("unchecked")
			T val = (T) comboBox.getSelectedItem();
			int x = 12;
			if (icono != null && val != null && icono.apply(val) != null) {
				Iconos.pintar(g, icono.apply(val), x, (h - 16) / 2, 16, p.textoSec);
				x += 24;
			}
			g.setFont(comboBox.getFont());
			FontMetrics fm = g.getFontMetrics();
			String s = val == null && !((Desplegable<T>) comboBox).admiteNulo() ? placeholder : texto(val);
			if (s == null) {
				s = placeholder;
			}
			g.setColor(s.equals(placeholder) || !comboBox.isEnabled() ? p.textoTer : p.texto);
			Rectangle clip = new Rectangle(0, 0, (int) w - 34, (int) h);
			Graphics2D gt = (Graphics2D) g.create();
			gt.clip(clip);
			Rotulo.pintar(gt, s, x, (h - fm.getHeight()) / 2 + fm.getAscent(), w - x - 36, comboBox.getFont(), g.getColor());
			gt.dispose();
			Iconos.pintar(g, isPopupVisible(comboBox) ? "chevronArriba" : "chevronAbajo", w - 28, (h - 15) / 2, 15,
					p.textoSec);
			g.dispose();
		}

		@Override
		public void paintCurrentValueBackground(Graphics g, Rectangle bounds, boolean hasFocus) {
		}
	}
}
