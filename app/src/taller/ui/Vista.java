package taller.ui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Rectangle;

import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.Scrollable;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;

/** Pantalla de la aplicación: cabecera + contenido desplazable que se reconstruye al cambiar el modelo. */
public abstract class Vista extends PanelAnimado {

	protected final JPanel cuerpo;
	protected final Desplazable scroll;
	protected boolean primeraVez = true;

	protected Vista() {
		super(new BorderLayout());
		cuerpo = new Pagina();
		scroll = new Desplazable(cuerpo);
		add(scroll, BorderLayout.CENTER);
	}

	/** Título corto (migas de pan). */
	public abstract String titulo();

	/** Clave de la sección de la barra lateral a la que pertenece. */
	public abstract String seccion();

	protected abstract void construir();

	/** Las fichas de detalle devuelven false si su objeto ya no existe (p. ej. tras restablecer). */
	public boolean sigueValida() {
		return true;
	}

	public final void refrescar() {
		int y = scroll.getVerticalScrollBar().getValue();
		cuerpo.removeAll();
		construir();
		primeraVez = false;
		cuerpo.revalidate();
		cuerpo.repaint();
		SwingUtilities.invokeLater(() -> scroll.getVerticalScrollBar().setValue(y));
	}

	/** Cabecera estándar: título grande, subtítulo y acciones a la derecha. */
	protected JComponent cabecera(String titulo, String subtitulo, JComponent... acciones) {
		JPanel textos = UI.pila(4);
		textos.add(Etiqueta.de(titulo, Etiqueta.Estilo.PAGINA));
		if (subtitulo != null) {
			textos.add(Etiqueta.de(subtitulo, Etiqueta.Estilo.SEC).fuente(Tema.f(14f)));
		}
		JPanel f = UI.fila(10);
		f.add(UI.expandir(textos));
		for (JComponent a : acciones) {
			if (a != null) {
				f.add(a);
			}
		}
		f.setBorder(new EmptyBorder(0, 0, 6, 0));
		return f;
	}

	/** Título de bloque con acciones opcionales. */
	protected static JComponent titulo(String texto, JComponent... acciones) {
		JPanel f = UI.fila(8);
		f.add(UI.expandir(Etiqueta.de(texto, Etiqueta.Estilo.TITULO)));
		for (JComponent a : acciones) {
			if (a != null) {
				f.add(a);
			}
		}
		return f;
	}

	protected static Tarjeta enTarjeta(JComponent c) {
		Tarjeta t = new Tarjeta(new BorderLayout());
		t.padding(4, 0, 6, 0);
		t.add(c);
		return t;
	}

	/** Contenedor de página: ancho máximo centrado y márgenes generosos. */
	static final class Pagina extends JPanel implements Scrollable {
		Pagina() {
			super(new Disposicion.Pila(24, 1360));
			setOpaque(false);
			setBorder(new EmptyBorder(22, 36, 44, 36));
		}

		@Override
		public Dimension getPreferredScrollableViewportSize() {
			return getPreferredSize();
		}

		@Override
		public int getScrollableUnitIncrement(Rectangle r, int o, int d) {
			return 28;
		}

		@Override
		public int getScrollableBlockIncrement(Rectangle r, int o, int d) {
			return Math.max(100, r.height - 80);
		}

		@Override
		public boolean getScrollableTracksViewportWidth() {
			return true;
		}

		@Override
		public boolean getScrollableTracksViewportHeight() {
			return getParent() != null && getPreferredSize().height < getParent().getHeight();
		}
	}
}
