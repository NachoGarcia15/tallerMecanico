package taller.ui;

import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.Ellipse2D;

import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

/** Mensaje amable cuando una lista está vacía. */
public class EstadoVacio extends JPanel {

	public EstadoVacio(String icono, String titulo, String texto) {
		this(icono, titulo, texto, null);
	}

	public EstadoVacio(String icono, String titulo, String texto, Boton accion) {
		super(new Disposicion.Pila(6));
		setOpaque(false);
		setBorder(new EmptyBorder(34, 24, 34, 24));
		JComponent ic = new JComponent() {
			@Override
			public Dimension getPreferredSize() {
				return new Dimension(56, 56);
			}

			@Override
			protected void paintComponent(Graphics g0) {
				Graphics2D g = Tema.g2(g0);
				Tema.Paleta p = Tema.p();
				double x = (getWidth() - 52) / 2.0;
				g.setColor(p.oscuro ? p.superficieHover : Tema.mezcla(p.fondo, p.borde, 0.25));
				g.fill(new Ellipse2D.Double(x, 2, 52, 52));
				Iconos.pintar(g, icono, x + 15, 17, 22, p.textoTer);
				g.dispose();
			}
		};
		add(ic);
		Etiqueta t = Etiqueta.de(titulo, Etiqueta.Estilo.SUBTITULO);
		t.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
		add(UI.espacio(1, 4));
		add(t);
		Etiqueta s = Etiqueta.de(texto, Etiqueta.Estilo.SEC);
		s.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
		add(s);
		if (accion != null) {
			add(UI.espacio(1, 6));
			JPanel f = UI.fila(0, UI.hueco(), accion, UI.hueco());
			add(f);
		}
	}
}
