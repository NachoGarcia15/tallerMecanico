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
				return new Dimension(anchoMarca(marca), 36);
			}

			@Override
			protected void paintComponent(Graphics g0) {
				Graphics2D g = Tema.g2(g0);
				double y = (getHeight() - 36) / 2.0;
				pintarMarca(g, marca, 0, y);
				g.dispose();
			}
		};
		if (marca != null) {
			add(izq, BorderLayout.WEST);
		}
		JComponent textos = new JComponent() {
			@Override
			public Dimension getPreferredSize() {
				return new Dimension(100, subtitulo == null ? 24 : 42);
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
				Rotulo.pintar(g, titulo, 0, y, getWidth(), g.getFont(), p.texto);
				if (subtitulo != null) {
					g.setFont(Tema.f(12.3f));
					g.setColor(p.textoSec);
					fm = g.getFontMetrics();
					Rotulo.pintar(g, subtitulo, 0, getHeight() / 2 + fm.getAscent() + 3, getWidth(), g.getFont(), p.textoSec);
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

	/**
	 * Marca de una fila: iniciales, "@icono", "#TONO:icono" o una fecha "=13|dom". Los vehículos salen de perfil; solo
	 * los avisos llevan color.
	 */
	static int anchoMarca(String marca) {
		if (marca == null) {
			return 0;
		}
		String ic = marca.startsWith("@") ? marca.substring(1)
				: marca.startsWith("#") ? marca.substring(marca.indexOf(':') + 1) : null;
		return ic == null ? 36 : Silueta.deIcono(ic) != null ? 50 : 24;
	}

	static void pintarMarca(Graphics2D g, String marca, double x, double y) {
		Tema.Paleta p = Tema.p();
		if (marca.startsWith("=")) {
			String[] d = marca.substring(1).split("\\|");
			g.setFont(Tema.titular(21f));
			g.setColor(p.texto);
			g.drawString(d[0], (float) x, (float) (y + 18));
			g.setFont(Tema.f(12f));
			g.setColor(p.textoTer);
			g.drawString(d[1], (float) x, (float) (y + 34));
			return;
		}
		if (marca.startsWith("@") || marca.startsWith("#")) {
			Tema.Tono t = marca.startsWith("#") ? Tema.Tono.valueOf(marca.substring(1, marca.indexOf(':'))) : Tema.Tono.NEUTRO;
			String ic = marca.substring(marca.startsWith("#") ? marca.indexOf(':') + 1 : 1);
			boolean alerta = t == Tema.Tono.AVISO || t == Tema.Tono.PELIGRO;
			if (Silueta.deIcono(ic) != null) {
				Silueta.enCaja(g, Silueta.deIcono(ic), x, y + 6, 44, 24, alerta ? t.fuerte() : p.texto);
			} else {
				Iconos.pintar(g, ic, x, y + 8, 20, alerta ? t.fuerte() : p.textoSec);
			}
			return;
		}
		Tabla.pintarAvatar(g, marca, x, y + 1, 34);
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
				return new Dimension(w + 2, secundario == null ? 24 : 42);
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
