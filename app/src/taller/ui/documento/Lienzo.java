package taller.ui.documento;

import java.awt.Color;
import java.awt.Font;
import java.awt.font.FontRenderContext;
import java.awt.geom.AffineTransform;

/**
 * Superficie de dibujo de documentos en puntos tipográficos (A4 = 595 × 842, origen arriba a la izquierda).
 * La implementan la pantalla/impresora (Graphics2D) y el generador de PDF, así el documento es idéntico.
 */
public interface Lienzo {

	double ANCHO = 595.28, ALTO = 841.89;

	void nuevaPagina();

	/** Texto con la línea base en y. */
	void texto(String s, double x, double y, double tam, boolean negrita, Color c);

	void rect(double x, double y, double w, double h, Color relleno);

	void rectRedondeado(double x, double y, double w, double h, double r, Color relleno);

	void linea(double x1, double y1, double x2, double y2, double grosor, Color c);

	/** Forma arbitraria rellena (por ejemplo, el logotipo). */
	void forma(java.awt.Shape s, Color relleno);

	/** Lienzo que no dibuja nada: sirve para contar las páginas antes de maquetar. */
	final class Nulo implements Lienzo {
		@Override
		public void nuevaPagina() {
		}

		@Override
		public void texto(String s, double x, double y, double tam, boolean negrita, Color c) {
		}

		@Override
		public void rect(double x, double y, double w, double h, Color relleno) {
		}

		@Override
		public void rectRedondeado(double x, double y, double w, double h, double r, Color relleno) {
		}

		@Override
		public void linea(double x1, double y1, double x2, double y2, double grosor, Color c) {
		}

		@Override
		public void forma(java.awt.Shape s, Color relleno) {
		}
	}

	/** Ancho del texto: Arial es métricamente compatible con la Helvetica del PDF. */
	static double ancho(String s, double tam, boolean negrita) {
		Font f = new Font("Arial", negrita ? Font.BOLD : Font.PLAIN, 1000);
		FontRenderContext frc = new FontRenderContext(new AffineTransform(), true, true);
		return f.getStringBounds(s, frc).getWidth() * tam / 1000.0;
	}

	static String recortar(String s, double tam, boolean negrita, double max) {
		if (s == null) {
			return "";
		}
		if (ancho(s, tam, negrita) <= max) {
			return s;
		}
		String e = "…";
		int n = s.length();
		while (n > 0 && ancho(s.substring(0, n) + e, tam, negrita) > max) {
			n--;
		}
		return s.substring(0, n) + e;
	}
}
