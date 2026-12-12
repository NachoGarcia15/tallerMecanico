package taller.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JComponent;
import javax.swing.SwingUtilities;

/** Botón con estilos del sistema de diseño y transiciones suaves de hover/pulsación. */
public class Boton extends JComponent {

	public enum Tipo {
		PRIMARIO, SECUNDARIO, FANTASMA, PELIGRO, SUAVE
	}

	private String texto;

	public String texto() {
		return texto;
	}

	private String icono;
	private Tipo tipo;
	private boolean pequeno;
	private boolean soloIcono;
	private final Anim.Valor hover = new Anim.Valor(this, 0);
	private final Anim.Valor pulsado = new Anim.Valor(this, 0, 0.35);
	private final List<Runnable> acciones = new ArrayList<>();
	private boolean foco;

	public Boton(String texto, String icono, Tipo tipo) {
		this.texto = texto;
		this.icono = icono;
		this.tipo = tipo;
		this.soloIcono = texto == null || texto.isEmpty();
		setFocusable(true);
		setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		setFont(Tema.fs(13.2f));
		MouseAdapter ma = new MouseAdapter() {
			@Override
			public void mouseEntered(MouseEvent e) {
				if (isEnabled()) {
					hover.ir(1);
				}
			}

			@Override
			public void mouseExited(MouseEvent e) {
				hover.ir(0);
				pulsado.ir(0);
			}

			@Override
			public void mousePressed(MouseEvent e) {
				if (isEnabled() && SwingUtilities.isLeftMouseButton(e)) {
					pulsado.ir(1);
				}
			}

			@Override
			public void mouseReleased(MouseEvent e) {
				pulsado.ir(0);
				if (isEnabled() && SwingUtilities.isLeftMouseButton(e) && contains(e.getPoint())) {
					disparar();
				}
			}
		};
		addMouseListener(ma);
		addKeyListener(new KeyAdapter() {
			@Override
			public void keyPressed(KeyEvent e) {
				if (isEnabled() && (e.getKeyCode() == KeyEvent.VK_SPACE || e.getKeyCode() == KeyEvent.VK_ENTER)) {
					e.consume();
					disparar();
				}
			}
		});
		addFocusListener(new FocusAdapter() {
			@Override
			public void focusGained(FocusEvent e) {
				foco = e.getCause() == FocusEvent.Cause.TRAVERSAL_FORWARD
						|| e.getCause() == FocusEvent.Cause.TRAVERSAL_BACKWARD;
				repaint();
			}

			@Override
			public void focusLost(FocusEvent e) {
				foco = false;
				repaint();
			}
		});
	}

	public static Boton primario(String texto, String icono) {
		return new Boton(texto, icono, Tipo.PRIMARIO);
	}

	public static Boton secundario(String texto, String icono) {
		return new Boton(texto, icono, Tipo.SECUNDARIO);
	}

	public static Boton fantasma(String texto, String icono) {
		return new Boton(texto, icono, Tipo.FANTASMA);
	}

	public static Boton peligro(String texto, String icono) {
		return new Boton(texto, icono, Tipo.PELIGRO);
	}

	public static Boton suave(String texto, String icono) {
		return new Boton(texto, icono, Tipo.SUAVE);
	}

	public static Boton icono(String icono, String tooltip) {
		Boton b = new Boton(null, icono, Tipo.FANTASMA);
		b.setToolTipText(tooltip);
		return b;
	}

	public Boton pequeno() {
		this.pequeno = true;
		setFont(Tema.fs(12.5f));
		revalidate();
		return this;
	}

	public Boton alClic(Runnable r) {
		acciones.add(r);
		return this;
	}

	public Boton tooltip(String t) {
		setToolTipText(t);
		return this;
	}

	public void setTexto(String t) {
		this.texto = t;
		this.soloIcono = t == null || t.isEmpty();
		revalidate();
		repaint();
	}

	public void setTipo(Tipo t) {
		this.tipo = t;
		repaint();
	}

	public void disparar() {
		for (Runnable r : new ArrayList<>(acciones)) {
			r.run();
		}
	}

	@Override
	public void setEnabled(boolean b) {
		super.setEnabled(b);
		setCursor(Cursor.getPredefinedCursor(b ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
		if (!b) {
			hover.fijar(0);
		}
		repaint();
	}

	private int alto() {
		return pequeno ? 30 : 36;
	}

	@Override
	public Dimension getPreferredSize() {
		if (isPreferredSizeSet()) {
			return super.getPreferredSize();
		}
		int h = alto();
		if (soloIcono) {
			return new Dimension(h, h);
		}
		FontMetrics fm = getFontMetrics(getFont());
		int w = fm.stringWidth(texto) + (pequeno ? 24 : 30);
		if (icono != null) {
			w += (pequeno ? 15 : 16) + 7;
		}
		return new Dimension(w, h);
	}

	@Override
	public Dimension getMaximumSize() {
		return getPreferredSize();
	}

	@Override
	protected void paintComponent(Graphics g0) {
		Graphics2D g = Tema.g2(g0);
		Tema.Paleta p = Tema.p();
		double h = hover.get();
		double pr = pulsado.get();
		Color fondo, texto, borde = null;
		switch (tipo) {
			case PRIMARIO -> {
				fondo = Tema.mezcla(p.acento, p.acentoHover, h);
				texto = p.acentoTexto;
			}
			case SECUNDARIO -> {
				fondo = Tema.mezcla(p.superficie, p.superficieHover, h);
				texto = p.texto;
				borde = Tema.mezcla(p.borde, p.bordeFuerte, h);
			}
			case PELIGRO -> {
				fondo = Tema.mezcla(p.peligroSuave, Tema.mezcla(p.peligroSuave, p.peligro, 0.18), h);
				texto = p.peligro;
			}
			case SUAVE -> {
				fondo = Tema.mezcla(p.acentoSuave, Tema.mezcla(p.acentoSuave, p.acento, 0.15), h);
				texto = p.acento;
			}
			default -> {
				fondo = Tema.alfa(p.texto, (int) (h * (p.oscuro ? 22 : 14)));
				texto = soloIcono ? Tema.mezcla(p.textoSec, p.texto, h) : p.texto;
			}
		}
		if (!isEnabled()) {
			fondo = tipo == Tipo.FANTASMA ? new Color(0, 0, 0, 0) : Tema.mezcla(fondo, p.fondo, 0.55);
			texto = Tema.mezcla(texto, p.fondo, 0.55);
		}
		double w = getWidth(), alto = getHeight();
		double esc = 1 - pr * 0.03;
		g.translate(w / 2, alto / 2);
		g.scale(esc, esc);
		g.translate(-w / 2, -alto / 2);
		double r = soloIcono ? alto : 10;
		RoundRectangle2D.Double forma = new RoundRectangle2D.Double(0.5, 0.5, w - 1, alto - 1, r, r);
		if (tipo == Tipo.PRIMARIO && isEnabled() && !p.oscuro) {
			g.setColor(Tema.alfa(p.acento, (int) (40 + 30 * h)));
			g.fill(new RoundRectangle2D.Double(1, 2.5, w - 2, alto - 1.5, r, r));
		}
		g.setColor(fondo);
		g.fill(forma);
		if (borde != null) {
			g.setColor(borde);
			g.setStroke(new BasicStroke(1f));
			g.draw(forma);
		}
		if (foco) {
			g.setColor(Tema.alfa(p.acento, 110));
			g.setStroke(new BasicStroke(2f));
			g.draw(new RoundRectangle2D.Double(-1.5, -1.5, w + 2, alto + 2, r + 4, r + 4));
		}
		int isz = pequeno ? 15 : 16;
		if (soloIcono) {
			Iconos.pintar(g, icono, (w - 18) / 2, (alto - 18) / 2, 18, texto);
		} else {
			g.setFont(getFont());
			FontMetrics fm = g.getFontMetrics();
			int tw = fm.stringWidth(this.texto);
			double total = tw + (icono != null ? isz + 7 : 0);
			double x = (w - total) / 2;
			if (icono != null) {
				Iconos.pintar(g, icono, x, (alto - isz) / 2, isz, texto);
				x += isz + 7;
			}
			g.setColor(texto);
			g.drawString(this.texto, (float) x, (float) ((alto - fm.getHeight()) / 2 + fm.getAscent()));
		}
		g.dispose();
	}
}
