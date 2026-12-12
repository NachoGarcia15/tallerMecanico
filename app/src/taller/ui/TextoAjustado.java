package taller.ui;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

import javax.swing.JComponent;

/** Párrafo que se ajusta al ancho disponible. */
public class TextoAjustado extends JComponent {

	private String texto;
	private Supplier<Color> color;
	private float interlineado = 1.45f;

	public String texto() {
		return texto;
	}

	public TextoAjustado(String texto, Font fuente, Supplier<Color> color) {
		this.texto = texto == null ? "" : texto;
		this.color = color;
		setFont(fuente);
	}

	public void setTexto(String t) {
		this.texto = t == null ? "" : t;
		revalidate();
		repaint();
	}

	private List<String> lineas(int ancho) {
		List<String> res = new ArrayList<>();
		FontMetrics fm = getFontMetrics(getFont());
		for (String parrafo : texto.split("\n")) {
			StringBuilder linea = new StringBuilder();
			for (String palabra : parrafo.split(" ")) {
				String prueba = linea.length() == 0 ? palabra : linea + " " + palabra;
				if (fm.stringWidth(prueba) > ancho && linea.length() > 0) {
					res.add(linea.toString());
					linea = new StringBuilder(palabra);
				} else {
					linea = new StringBuilder(prueba);
				}
			}
			res.add(linea.toString());
		}
		return res;
	}

	private int anchoReferencia() {
		if (getWidth() > 0) {
			return getWidth();
		}
		if (getParent() != null && getParent().getWidth() > 0) {
			return getParent().getWidth();
		}
		return 420;
	}

	@Override
	public Dimension getPreferredSize() {
		if (isPreferredSizeSet()) {
			return super.getPreferredSize();
		}
		FontMetrics fm = getFontMetrics(getFont());
		int ancho = anchoReferencia();
		int n = lineas(ancho).size();
		int lh = Math.round(fm.getHeight() * interlineado);
		return new Dimension(Math.min(ancho, fm.stringWidth(texto)), n * lh - (lh - fm.getHeight()));
	}

	@Override
	protected void paintComponent(Graphics g0) {
		Graphics2D g = Tema.g2(g0);
		g.setFont(getFont());
		g.setColor(color.get());
		FontMetrics fm = g.getFontMetrics();
		int lh = Math.round(fm.getHeight() * interlineado);
		int y = fm.getAscent();
		for (String l : lineas(getWidth())) {
			g.drawString(l, 0, y);
			y += lh;
		}
		g.dispose();
	}
}
