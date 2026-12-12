package taller.ui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.Line2D;

import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

import taller.modelo.ErrorNegocio;
import taller.modelo.Fmt;

/** Ayudas para construir formularios y leer sus valores con mensajes claros. */
public final class Form {

	private Form() {
	}

	/** Etiqueta encima del control. */
	public static JPanel campo(String etiqueta, JComponent control) {
		JPanel p = UI.pila(7);
		p.add(Etiqueta.de(etiqueta, Etiqueta.Estilo.DESTACADO).fuente(Tema.fs(12.6f)));
		p.add(control);
		return p;
	}

	public static JPanel campo(String etiqueta, JComponent control, String ayuda) {
		JPanel p = campo(etiqueta, control);
		p.add(Etiqueta.de(ayuda, Etiqueta.Estilo.PEQUENA));
		return p;
	}

	public static JPanel filas(int cols, JComponent... cs) {
		return UI.rejilla(cols, 14, cs);
	}

	/** Título de sección con una línea fina. */
	public static JComponent seccion(String titulo) {
		JPanel p = UI.panel(new BorderLayout());
		p.setBorder(new EmptyBorder(8, 0, 0, 0));
		Etiqueta e = Etiqueta.de(titulo, Etiqueta.Estilo.MAYUS).fuente(Tema.titular(15f)).color(() -> Tema.p().texto);
		p.add(e, BorderLayout.WEST);
		JComponent linea = new JComponent() {
			@Override
			public Dimension getPreferredSize() {
				return new Dimension(10, 14);
			}

			@Override
			protected void paintComponent(Graphics g0) {
				Graphics2D g = Tema.g2(g0);
				g.setColor(Tema.p().borde);
				g.draw(new Line2D.Double(10, getHeight() / 2.0, getWidth(), getHeight() / 2.0));
				g.dispose();
			}
		};
		p.add(linea, BorderLayout.CENTER);
		return p;
	}

	public static int entero(Campo c, String nombre) {
		try {
			return Integer.parseInt(c.valor().replace(".", "").replace(" ", ""));
		} catch (NumberFormatException e) {
			c.setError(true);
			throw new ErrorNegocio("«" + nombre + "» debe ser un número entero.");
		}
	}

	public static double decimal(Campo c, String nombre) {
		try {
			return Fmt.parseDecimal(c.valor());
		} catch (NumberFormatException e) {
			c.setError(true);
			throw new ErrorNegocio("«" + nombre + "» debe ser un número (por ejemplo 12,50).");
		}
	}

	public static String texto(Campo c, String nombre, boolean obligatorio) {
		String v = c.valor();
		if (obligatorio && v.isEmpty()) {
			c.setError(true);
			throw new ErrorNegocio("Rellena «" + nombre + "».");
		}
		return v;
	}

	public static <T> T eleccion(Desplegable<T> d, String nombre) {
		T v = d.sel();
		if (v == null) {
			throw new ErrorNegocio("Elige " + nombre + ".");
		}
		return v;
	}

	/** Texto explicativo pequeño que se ajusta al ancho. */
	public static JComponent nota(String texto) {
		return new TextoAjustado(texto, Tema.f(12.6f), () -> Tema.p().textoSec);
	}
}
