package taller.ui;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.util.function.Supplier;

import javax.swing.Icon;
import javax.swing.JLabel;

/** Texto con estilos tipográficos del sistema de diseño; los colores siguen al tema. */
public class Etiqueta extends JLabel {

	public enum Estilo {
		PAGINA(30f, true), TITULO(18f, true), SUBTITULO(14.5f, true), CUERPO(13.5f, false), DESTACADO(13.5f, true),
		SEC(13f, false), PEQUENA(12f, false), MAYUS(12.4f, false), NUMERO(34f, true), GRANDE(20f, true);

		final float size;
		final boolean semi;

		Estilo(float size, boolean semi) {
			this.size = size;
			this.semi = semi;
		}
	}

	private Estilo estilo;
	private Supplier<Color> color;

	public Etiqueta(String texto, Estilo estilo) {
		super(texto);
		this.estilo = estilo;
		boolean rotulo = estilo == Estilo.PAGINA || estilo == Estilo.TITULO || estilo == Estilo.NUMERO
				|| estilo == Estilo.GRANDE;
		setFont(rotulo ? Tema.titular(estilo.size) : estilo.semi ? Tema.fs(estilo.size) : Tema.f(estilo.size));
	}

	public static Etiqueta de(String texto, Estilo estilo) {
		return new Etiqueta(texto, estilo);
	}

	public Etiqueta color(Supplier<Color> c) {
		this.color = c;
		repaint();
		return this;
	}

	public Etiqueta fuente(Font f) {
		setFont(f);
		return this;
	}

	public Etiqueta icono(String nombre, int size, Supplier<Color> c) {
		Icon ic = Iconos.icono(nombre, size, c);
		setIcon(ic);
		setIconTextGap(7);
		return this;
	}

	@Override
	public java.awt.Dimension getPreferredSize() {
		java.awt.Dimension d = super.getPreferredSize();
		if (isPreferredSizeSet()) {
			return d;
		}
		if (getIcon() == null && Rotulo.compuesto(getText())) {
			return new java.awt.Dimension((int) Math.ceil(Rotulo.ancho(getText(), getFont())) + 3,
					Math.max(d.height, (int) Math.ceil(getFont().getSize2D() * 1.75)));
		}
		return new java.awt.Dimension(d.width + 3, d.height);
	}

	@Override
	public Color getForeground() {
		if (color != null) {
			return color.get();
		}
		if (estilo == null) {
			return super.getForeground();
		}
		Tema.Paleta p = Tema.p();
		return switch (estilo) {
			case SEC -> p.textoSec;
			case PEQUENA, MAYUS -> p.textoTer;
			default -> p.texto;
		};
	}

	@Override
	protected void paintComponent(Graphics g) {
		Tema.hints((java.awt.Graphics2D) g);
		if (getIcon() == null && Rotulo.compuesto(getText())) {
			java.awt.Graphics2D g2 = Tema.g2(g);
			java.awt.FontMetrics fm = g2.getFontMetrics(getFont());
			Rotulo.pintar(g2, getText(), 0, (getHeight() - fm.getHeight()) / 2.0 + fm.getAscent(), getWidth(), getFont(),
					getForeground());
			g2.dispose();
			return;
		}
		super.paintComponent(g);
	}
}
