package taller.ui;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.geom.RoundRectangle2D;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.plaf.basic.BasicScrollBarUI;

/** JScrollPane sin bordes, con barra fina y redondeada. */
public class Desplazable extends JScrollPane {

	public Desplazable(Component vista) {
		super(vista);
		setBorder(BorderFactory.createEmptyBorder());
		setViewportBorder(null);
		setOpaque(false);
		getViewport().setOpaque(false);
		setHorizontalScrollBarPolicy(HORIZONTAL_SCROLLBAR_NEVER);
		getVerticalScrollBar().setUI(new BarraUI());
		getVerticalScrollBar().setOpaque(false);
		getVerticalScrollBar().setPreferredSize(new Dimension(10, 10));
		getVerticalScrollBar().setUnitIncrement(28);
		getHorizontalScrollBar().setUI(new BarraUI());
		getHorizontalScrollBar().setOpaque(false);
		getHorizontalScrollBar().setPreferredSize(new Dimension(10, 10));
		getHorizontalScrollBar().setUnitIncrement(28);
		setWheelScrollingEnabled(true);
	}

	public static final class BarraUI extends BasicScrollBarUI {
		@Override
		protected void configureScrollBarColors() {
		}

		@Override
		protected JButton createDecreaseButton(int orientation) {
			return cero();
		}

		@Override
		protected JButton createIncreaseButton(int orientation) {
			return cero();
		}

		private static JButton cero() {
			JButton b = new JButton();
			b.setPreferredSize(new Dimension(0, 0));
			b.setMinimumSize(new Dimension(0, 0));
			b.setMaximumSize(new Dimension(0, 0));
			return b;
		}

		@Override
		protected void paintTrack(Graphics g, JComponent c, Rectangle r) {
		}

		@Override
		protected void paintThumb(Graphics g0, JComponent c, Rectangle r) {
			if (r.isEmpty() || !scrollbar.isEnabled()) {
				return;
			}
			Graphics2D g = Tema.g2(g0);
			Tema.Paleta p = Tema.p();
			Color col = isThumbRollover() || isDragging ? p.textoTer : Tema.alfa(p.textoTer, 110);
			g.setColor(col);
			boolean vertical = scrollbar.getOrientation() == JScrollBar.VERTICAL;
			if (vertical) {
				g.fill(new RoundRectangle2D.Double(r.x + 2.5, r.y + 2, r.width - 5, r.height - 4, 5, 5));
			} else {
				g.fill(new RoundRectangle2D.Double(r.x + 2, r.y + 2.5, r.width - 4, r.height - 5, 5, 5));
			}
			g.dispose();
		}
	}
}
