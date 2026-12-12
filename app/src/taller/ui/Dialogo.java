package taller.ui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.Scrollable;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;

import taller.modelo.ErrorNegocio;

/** Diálogo modal dentro de la ventana, con cabecera, cuerpo, aviso de error y botonera. */
public class Dialogo {

	private final String titulo;
	private final String subtitulo;
	private String icono;
	private Tema.Tono tono = Tema.Tono.ACENTO;
	private JComponent cuerpo;
	private int ancho = 520;
	private final List<Boton> botones = new ArrayList<>();
	private Boton primario;
	private Runnable accionPrimaria;
	private boolean conPie = true;
	private Capa capa;
	private final AvisoError aviso = new AvisoError();
	private PanelAnimado tarjeta;
	private JComponent pieExtra;

	private Dialogo(String titulo, String subtitulo) {
		this.titulo = titulo;
		this.subtitulo = subtitulo;
	}

	public static Dialogo nuevo(String titulo, String subtitulo) {
		return new Dialogo(titulo, subtitulo);
	}

	public Dialogo icono(String nombre, Tema.Tono tono) {
		this.icono = nombre;
		this.tono = tono;
		return this;
	}

	public Dialogo contenido(JComponent c) {
		this.cuerpo = c;
		return this;
	}

	public Dialogo ancho(int w) {
		this.ancho = w;
		return this;
	}

	public Dialogo sinPie() {
		this.conPie = false;
		return this;
	}

	public Dialogo pieIzquierda(JComponent c) {
		this.pieExtra = c;
		return this;
	}

	/** Botón principal: ejecuta la acción; si lanza ErrorNegocio se muestra y el diálogo sigue abierto. */
	public Dialogo primario(String texto, String icono, Runnable accion) {
		primario = Boton.primario(texto, icono);
		accionPrimaria = accion;
		primario.alClic(this::ejecutarPrimaria);
		return this;
	}

	public Dialogo peligro(String texto, String icono, Runnable accion) {
		primario = Boton.peligro(texto, icono);
		accionPrimaria = accion;
		primario.alClic(this::ejecutarPrimaria);
		return this;
	}

	public Dialogo secundario(String texto) {
		Boton b = Boton.secundario(texto, null);
		b.alClic(this::cerrar);
		botones.add(b);
		return this;
	}

	public Dialogo boton(Boton b) {
		botones.add(b);
		return this;
	}

	public Boton botonPrimario() {
		return primario;
	}

	public void ejecutarPrimaria() {
		if (accionPrimaria == null || primario == null || !primario.isEnabled()) {
			return;
		}
		try {
			accionPrimaria.run();
			cerrar();
		} catch (SinCerrar e) {
			relayout();
		} catch (ErrorNegocio e) {
			error(e.getMessage());
		} catch (RuntimeException e) {
			// fallo no previsto: se informa sin cerrar el diálogo ni perder lo escrito
			inesperados++;
			e.printStackTrace();
			error("No se ha podido completar la operación: " + (e.getMessage() == null ? e.getClass().getSimpleName()
					: e.getMessage()));
		}
	}

	/** Errores no previstos capturados (para las pruebas automáticas). */
	public static int inesperados;
	private static Dialogo ultimo;

	/** Último diálogo mostrado (para las pruebas automáticas). */
	public static Dialogo ultimo() {
		return ultimo;
	}

	/** Mensaje de error visible en el diálogo, o null. */
	public String errorVisible() {
		return aviso.isVisible() ? aviso.texto.texto() : null;
	}

	public boolean abierto() {
		return capa != null && capa.getParent() != null;
	}

	public JComponent raiz() {
		return tarjeta;
	}

	/** Lanzada por una acción primaria que ha actualizado el diálogo y quiere mantenerlo abierto. */
	public static final class SinCerrar extends RuntimeException {
		public SinCerrar() {
			super(null, null, false, false);
		}
	}

	/** Recoloca el diálogo tras cambiar su contenido. */
	public void relayout() {
		if (tarjeta != null && capa != null) {
			tarjeta.revalidate();
			capa.doLayout();
			tarjeta.validate();
			capa.repaint();
		}
	}

	public void error(String mensaje) {
		aviso.mostrar(mensaje);
		if (tarjeta != null) {
			relayout();
			Anim.animar(420, t -> tarjeta.estado(1f, Math.sin(t * Math.PI * 5) * (1 - t) * 9, 0, 1), () -> tarjeta.estado(1f, 0, 0, 1));
		}
	}

	public void limpiarError() {
		aviso.ocultar();
		relayout();
	}

	public void cerrar() {
		if (capa != null) {
			capa.cerrar();
		}
	}

	public void mostrar() {
		ultimo = this;
		tarjeta = Capa.superficie(new BorderLayout(), 18);
		tarjeta.add(cabecera(), BorderLayout.NORTH);
		JPanel centro = new CuerpoScroll();
		centro.setBorder(new EmptyBorder(2, 24, 6, 24));
		if (cuerpo != null) {
			centro.add(cuerpo);
		}
		Desplazable sp = new Desplazable(centro);
		JPanel envoltorio = UI.panel(new BorderLayout()) ;
		envoltorio.add(sp, BorderLayout.CENTER);
		tarjeta.add(envoltorio, BorderLayout.CENTER);
		JPanel sur = UI.pila(0);
		JPanel avisoMargen = UI.panel(new BorderLayout());
		avisoMargen.setBorder(new EmptyBorder(4, 24, 0, 24));
		avisoMargen.add(aviso);
		sur.add(avisoMargen);
		if (conPie) {
			JPanel pie = UI.fila(10);
			pie.setBorder(new EmptyBorder(14, 24, 20, 24));
			if (pieExtra != null) {
				pie.add(pieExtra);
			}
			pie.add(UI.hueco());
			for (Boton b : botones) {
				pie.add(b);
			}
			if (primario != null) {
				pie.add(primario);
			}
			sur.add(pie);
		} else {
			sur.add(UI.espacio(1, 18));
		}
		tarjeta.add(sur, BorderLayout.SOUTH);
		tarjeta.setPreferredSize(null);
		capa = new Capa(tarjeta, true, (c, pref) -> {
			int w = Math.min(ancho, c.getWidth() - 48);
			tarjeta.setSize(w, 10);
			centro.setSize(w, 10);
			int prefH = tarjeta.getPreferredSize().height + 4;
			int h = Math.min(prefH, c.getHeight() - 64);
			return new Rectangle((c.getWidth() - w) / 2, Math.max(32, (c.getHeight() - h) / 2 - 10), w, h);
		});
		capa.alEnter(this::ejecutarPrimaria);
		capa.abrir();
		SwingUtilities.invokeLater(() -> {
			JComponent primero = buscarEditable(tarjeta);
			if (primero != null) {
				primero.requestFocusInWindow();
			}
		});
	}

	private static JComponent buscarEditable(java.awt.Container c) {
		for (java.awt.Component k : c.getComponents()) {
			if (k instanceof Campo campo && campo.isEditable() && campo.isEnabled()) {
				return campo;
			}
			if (k instanceof java.awt.Container cc) {
				JComponent r = buscarEditable(cc);
				if (r != null) {
					return r;
				}
			}
		}
		return null;
	}

	private JComponent cabecera() {
		JPanel cab = UI.panel(new BorderLayout(14, 0));
		cab.setBorder(new EmptyBorder(22, 24, 16, 18));
		if (icono != null) {
			JComponent ic = new JComponent() {
				@Override
				public Dimension getPreferredSize() {
					return new Dimension(42, 42);
				}

				@Override
				protected void paintComponent(Graphics g0) {
					Graphics2D g = Tema.g2(g0);
					g.setColor(tono.suave());
					g.fill(new RoundRectangle2D.Double(0, 0, 42, 42, 14, 14));
					Iconos.pintar(g, icono, 11, 11, 20, tono.fuerte());
					g.dispose();
				}
			};
			JPanel w = UI.panel(new BorderLayout());
			w.add(ic, BorderLayout.NORTH);
			cab.add(w, BorderLayout.WEST);
		}
		JPanel textos = UI.pila(3);
		textos.add(Etiqueta.de(titulo, Etiqueta.Estilo.TITULO));
		if (subtitulo != null) {
			textos.add(new TextoAjustado(subtitulo, Tema.f(13f), () -> Tema.p().textoSec));
		}
		cab.add(textos, BorderLayout.CENTER);
		Boton cerrar = Boton.icono("cerrar", "Cerrar (Esc)");
		cerrar.alClic(this::cerrar);
		JPanel w = UI.panel(new BorderLayout());
		w.add(cerrar, BorderLayout.NORTH);
		cab.add(w, BorderLayout.EAST);
		return cab;
	}

	/** Contenedor del cuerpo que se ajusta al ancho del visor. */
	private static final class CuerpoScroll extends JPanel implements Scrollable {
		CuerpoScroll() {
			super(new Disposicion.Pila(0));
			setOpaque(false);
		}

		@Override
		public Dimension getPreferredScrollableViewportSize() {
			return getPreferredSize();
		}

		@Override
		public int getScrollableUnitIncrement(Rectangle r, int o, int d) {
			return 24;
		}

		@Override
		public int getScrollableBlockIncrement(Rectangle r, int o, int d) {
			return 120;
		}

		@Override
		public boolean getScrollableTracksViewportWidth() {
			return true;
		}

		@Override
		public boolean getScrollableTracksViewportHeight() {
			return false;
		}
	}

	/** Banda roja con el motivo del error. */
	static final class AvisoError extends JPanel {
		private final TextoAjustado texto = new TextoAjustado("", Tema.f(13f), () -> Tema.oscuro() ? Tema.p().peligro
				: Tema.mezcla(Tema.p().peligro, java.awt.Color.BLACK, 0.25));

		AvisoError() {
			super(new BorderLayout());
			setOpaque(false);
			setBorder(new EmptyBorder(11, 40, 11, 14));
			add(texto);
			setVisible(false);
		}

		void mostrar(String m) {
			texto.setTexto(m);
			setVisible(true);
			revalidate();
		}

		void ocultar() {
			setVisible(false);
			revalidate();
		}

		@Override
		protected void paintComponent(Graphics g0) {
			Graphics2D g = Tema.g2(g0);
			Tema.Paleta p = Tema.p();
			g.setColor(p.peligroSuave);
			g.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 12, 12));
			Iconos.pintar(g, "alerta", 13, 11, 18, p.peligro);
			g.dispose();
		}
	}

	// ------------------------------------------------------------ atajos

	public static void confirmar(String titulo, String mensaje, String textoAccion, boolean peligroso,
			Runnable accion) {
		Dialogo d = nuevo(titulo, mensaje).icono(peligroso ? "alerta" : "info",
				peligroso ? Tema.Tono.PELIGRO : Tema.Tono.INFO).ancho(460).secundario("Cancelar");
		if (peligroso) {
			d.peligro(textoAccion, null, accion);
		} else {
			d.primario(textoAccion, null, accion);
		}
		d.mostrar();
	}

	static void dibujarPunto(Graphics2D g, double x, double y, double r) {
		g.fill(new Ellipse2D.Double(x - r, y - r, r * 2, r * 2));
	}
}
