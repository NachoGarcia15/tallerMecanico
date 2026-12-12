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
		PAGINA(26f, true), TITULO(17f, true), SUBTITULO(14.5f, true), CUERPO(13.5f, false), DESTACADO(13.5f, true),
		SEC(13f, false), PEQUENA(12f, false), MAYUS(11f, true), NUMERO(28f, true), GRANDE(20f, true);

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
		super(estilo == Estilo.MAYUS && texto != null ? texto.toUpperCase() : texto);
		this.estilo = estilo;
		setFont(estilo.semi ? Tema.fs(estilo.size) : Tema.f(estilo.size));
		if (estilo == Estilo.MAYUS) {
			setFont(getFont().deriveFont(java.util.Map.of(java.awt.font.TextAttribute.TRACKING, 0.06)));
		}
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
		super.paintComponent(g);
	}
}
