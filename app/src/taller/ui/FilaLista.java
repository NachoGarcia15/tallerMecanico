package taller.ui;

import java.awt.BorderLayout;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;

import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;

/** Fila de lista con icono/avatar, dos líneas de texto y un elemento a la derecha. */
public class FilaLista extends JPanel {

	private final Anim.Valor hover = new Anim.Valor(this, 0);
	private Runnable alClic;

	/**
	 * @param marca  iniciales, "@icono" para un icono neutro o "#tono:icono" para un icono de color
	 */
	public FilaLista(String marca, String titulo, String subtitulo, JComponent derecha) {
		super(new BorderLayout(12, 0));
		setOpaque(false);
		setBorder(new EmptyBorder(8, 10, 8, 10));
		JComponent izq = new JComponent() {
			@Override
			public Dimension getPreferredSize() {
				return new Dimension(36, 36);
			}

			@Override
			protected void paintComponent(Graphics g0) {
				Graphics2D g = Tema.g2(g0);
				double y = (getHeight() - 36) / 2.0;
				if (marca != null && marca.startsWith("#")) {
					String[] partes = marca.substring(1).split(":");
					Tema.Tono t = Tema.Tono.valueOf(partes[0]);
					g.setColor(t.suave());
					g.fill(new RoundRectangle2D.Double(0, y, 36, 36, 12, 12));
					Iconos.pintar(g, partes[1], 9, y + 9, 18, t.fuerte());
				} else {
					Tabla.pintarAvatar(g, marca, 0, y, 36);
				}
				g.dispose();
			}
		};
		if (marca != null) {
			add(izq, BorderLayout.WEST);
		}
		JComponent textos = new JComponent() {
			@Override
			public Dimension getPreferredSize() {
				return new Dimension(100, subtitulo == null ? 22 : 38);
			}

			@Override
			protected void paintComponent(Graphics g0) {
				Graphics2D g = Tema.g2(g0);
				Tema.Paleta p = Tema.p();
				g.setFont(Tema.fs(13.4f));
				g.setColor(p.texto);
				FontMetrics fm = g.getFontMetrics();
				int y = subtitulo == null ? (getHeight() - fm.getHeight()) / 2 + fm.getAscent()
						: getHeight() / 2 - 3;
				g.drawString(Tabla.recortar(titulo, fm, getWidth()), 0, y);
				if (subtitulo != null) {
					g.setFont(Tema.f(12.3f));
					g.setColor(p.textoSec);
					fm = g.getFontMetrics();
					g.drawString(Tabla.recortar(subtitulo, fm, getWidth()), 0, getHeight() / 2 + fm.getAscent() + 1);
				}
				g.dispose();
			}
		};
		add(textos, BorderLayout.CENTER);
		if (derecha != null) {
			JPanel d = UI.panel(new java.awt.GridBagLayout());
			d.add(derecha);
			add(d, BorderLayout.EAST);
		}
	}

	public FilaLista alClic(Runnable r) {
		this.alClic = r;
		setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		addMouseListener(new MouseAdapter() {
			@Override
			public void mouseEntered(MouseEvent e) {
				hover.ir(1);
			}

			@Override
			public void mouseExited(MouseEvent e) {
				if (!contains(SwingUtilities.convertPoint(e.getComponent(), e.getPoint(), FilaLista.this))) {
					hover.ir(0);
				}
			}

			@Override
			public void mouseClicked(MouseEvent e) {
				if (SwingUtilities.isLeftMouseButton(e)) {
					alClic.run();
				}
			}
		});
		return this;
	}

	@Override
	protected void paintComponent(Graphics g0) {
		double h = hover.get();
		if (h > 0.01) {
			Graphics2D g = Tema.g2(g0);
			g.setColor(Tema.alfa(Tema.p().superficieHover, (int) (255 * h)));
			g.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 12, 12));
			g.dispose();
		}
	}

	/** Texto alineado a la derecha para usar como elemento final. */
	public static JComponent valor(String principal, String secundario) {
		return new JComponent() {
			@Override
			public Dimension getPreferredSize() {
				FontMetrics a = getFontMetrics(Tema.fs(13.4f));
				FontMetrics b = getFontMetrics(Tema.f(12f));
				int w = Math.max(a.stringWidth(principal), secundario == null ? 0 : b.stringWidth(secundario));
				return new Dimension(w + 2, secundario == null ? 22 : 38);
			}

			@Override
			protected void paintComponent(Graphics g0) {
				Graphics2D g = Tema.g2(g0);
				Tema.Paleta p = Tema.p();
				g.setFont(Tema.fs(13.4f));
				g.setColor(p.texto);
				FontMetrics fm = g.getFontMetrics();
				int y = secundario == null ? (getHeight() - fm.getHeight()) / 2 + fm.getAscent() : getHeight() / 2 - 3;
				g.drawString(principal, getWidth() - fm.stringWidth(principal), y);
				if (secundario != null) {
					g.setFont(Tema.f(12f));
					g.setColor(p.textoTer);
					fm = g.getFontMetrics();
					g.drawString(secundario, getWidth() - fm.stringWidth(secundario), getHeight() / 2 + fm.getAscent() + 1);
				}
				g.dispose();
			}
		};
	}
}
