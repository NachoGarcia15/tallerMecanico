package taller.ui;


import java.awt.AlphaComposite;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.KeyboardFocusManager;
import java.awt.Toolkit;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.util.List;

import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import taller.modelo.Ajustes;
import taller.modelo.Fechas;
import taller.ui.vistas.FichaRepuesto;
import taller.ui.vistas.VistaActividad;
import taller.ui.vistas.VistaAgenda;
import taller.ui.vistas.VistaAjustes;
import taller.ui.vistas.VistaAlmacen;
import taller.ui.vistas.VistaCitas;
import taller.ui.vistas.VistaClientes;
import taller.ui.vistas.VistaFacturas;
import taller.ui.vistas.VistaInformes;
import taller.ui.vistas.VistaInicio;
import taller.ui.vistas.VistaPersonal;
import taller.ui.vistas.VistaZonas;
import tallermecanico.Cita;

/** Ventana principal de la aplicación. */
public class Ventana extends JFrame {

	private final BarraLateral lateral;
	private final BarraSuperior superior;
	private BufferedImage instantanea;
	private float alfaInstantanea;

	public Ventana() {
		super(Logo.NOMBRE + " · Gestión de taller mecánico");
		Ctx.ventana = this;
		setDefaultCloseOperation(EXIT_ON_CLOSE);
		setIconImages(List.of(Logo.imagen(16), Logo.imagen(32), Logo.imagen(48), Logo.imagen(64), Logo.imagen(256)));
		Dimension pantalla = Toolkit.getDefaultToolkit().getScreenSize();
		setMinimumSize(new Dimension(Math.min(1180, pantalla.width - 40), Math.min(700, pantalla.height - 60)));
		setSize(Math.min(1400, pantalla.width - 60), Math.min(880, pantalla.height - 60));
		setLocationRelativeTo(null);

		Navegador nav = new Navegador();
		Ctx.nav = nav;
		nav.registrar("inicio", VistaInicio::new);
		nav.registrar("agenda", VistaAgenda::new);
		nav.registrar("citas", VistaCitas::new);
		nav.registrar("clientes", VistaClientes::new);
		nav.registrar("personal", VistaPersonal::new);
		nav.registrar("zonas", VistaZonas::new);
		nav.registrar("almacen", VistaAlmacen::new);
		nav.registrar("facturacion", VistaFacturas::new);
		nav.registrar("informes", VistaInformes::new);
		nav.registrar("actividad", VistaActividad::new);
		nav.registrar("ajustes", VistaAjustes::new);

		JPanel raiz = new JPanel(new BorderLayout()) {
			@Override
			protected void paintComponent(Graphics g) {
				g.setColor(Tema.p().fondo);
				g.fillRect(0, 0, getWidth(), getHeight());
			}
		};
		lateral = new BarraLateral(nav::seccion, this::cambiarTema);
		lateral.setInsignias(this::insignia);
		raiz.add(lateral, BorderLayout.WEST);
		JPanel centro = UI.panel(new BorderLayout());
		superior = new BarraSuperior();
		centro.add(superior, BorderLayout.NORTH);
		centro.add(nav.host(), BorderLayout.CENTER);
		raiz.add(centro, BorderLayout.CENTER);
		setContentPane(raiz);

		JComponent cristal = new JComponent() {
			@Override
			protected void paintComponent(Graphics g0) {
				if (instantanea != null && alfaInstantanea > 0) {
					Graphics2D g = (Graphics2D) g0.create();
					g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alfaInstantanea));
					double sx = g.getTransform().getScaleX(), sy = g.getTransform().getScaleY();
					g.scale(1 / sx, 1 / sy);
					g.drawImage(instantanea, 0, 0, null);
					g.dispose();
				}
			}
		};
		setGlassPane(cristal);
		Capa.instalar(getLayeredPane());
		Toasts.instalar(getLayeredPane());

		nav.alCambiar(() -> {
			lateral.seleccionar(nav.seccionActual());
			superior.actualizar();
			lateral.repaint();
		});
		Ctx.servicio.alCambiar(() -> {
			nav.refrescar();
			superior.actualizar();
			lateral.repaint();
		});
		Ctx.servicio.alAlertaStock(a -> Toasts.aviso("Stock bajo mínimos",
				a.nombre() + " ha bajado a " + a.stock() + " ud. (mínimo " + a.minimo()
						+ "). Se ha avisado a los jefes suscritos.",
				"Ver repuesto", () -> {
					if (Ctx.taller.repuesto(a.codigo()) != null) {
						Ctx.nav.abrir(new FichaRepuesto(a.codigo()));
					}
				}));
		instalarTeclado();
		nav.seccion("inicio");
	}

	private BarraLateral.Insignia insignia(String clave) {
		var t = Ctx.taller;
		return switch (clave) {
			case "citas" -> {
				long n = t.citas().stream().filter(Cita::estaEnCurso).count();
				yield new BarraLateral.Insignia((int) n, Tema.Tono.ACENTO);
			}
			case "almacen" -> {
				long n = t.repuestos().stream().filter(r -> r.isBajoMinimos()).count();
				yield new BarraLateral.Insignia((int) n, Tema.Tono.AVISO);
			}
			case "facturacion" -> {
				int n = t.morosos().size();
				yield new BarraLateral.Insignia(n, Tema.Tono.PELIGRO);
			}
			default -> null;
		};
	}

	private void instalarTeclado() {
		KeyboardFocusManager.getCurrentKeyboardFocusManager().addKeyEventDispatcher(e -> {
			if (e.getID() != KeyEvent.KEY_PRESSED || !isActive()) {
				return false;
			}
			int k = e.getKeyCode();
			boolean ctrl = (e.getModifiersEx() & (InputEvent.CTRL_DOWN_MASK | InputEvent.META_DOWN_MASK)) != 0;
			if (ctrl && k == KeyEvent.VK_K) {
				PaletaComandos.abrir();
				return true;
			}
			if (ctrl && !Capa.hayAbiertas() && (k == KeyEvent.VK_PLUS || k == KeyEvent.VK_ADD || k == KeyEvent.VK_EQUALS)) {
				Zoom.paso(1);
				return true;
			}
			if (ctrl && !Capa.hayAbiertas() && (k == KeyEvent.VK_MINUS || k == KeyEvent.VK_SUBTRACT)) {
				Zoom.paso(-1);
				return true;
			}
			if (ctrl && !Capa.hayAbiertas() && (k == KeyEvent.VK_0 || k == KeyEvent.VK_NUMPAD0)) {
				Zoom.paso(0);
				return true;
			}
			if (k == KeyEvent.VK_ESCAPE) {
				if (desplegableAbierto(e)) {
					return false;
				}
				if (Capa.cerrarSuperior()) {
					return true;
				}
				return false;
			}
			if (k == KeyEvent.VK_ENTER && Capa.hayAbiertas()) {
				if (desplegableAbierto(e) || e.getComponent() instanceof Boton) {
					return false;
				}
				return Capa.enterSuperior();
			}
			if (k == KeyEvent.VK_LEFT && (e.getModifiersEx() & InputEvent.ALT_DOWN_MASK) != 0 && !Capa.hayAbiertas()) {
				Ctx.nav.atras();
				return true;
			}
			return false;
		});
	}

	private static boolean desplegableAbierto(KeyEvent e) {
		java.awt.Component c = e.getComponent();
		while (c != null) {
			if (c instanceof JComboBox<?> cb && cb.isPopupVisible()) {
				return true;
			}
			c = c.getParent();
		}
		return false;
	}

	public void alternarTema() {
		cambiarTema(!Tema.oscuro());
	}

	/** Cambia el tema con un fundido cruzado sobre una instantánea de la ventana. */
	private void cambiarTema(boolean oscuro) {
		if (oscuro == Tema.oscuro()) {
			return;
		}
		JComponent rp = getRootPane();
		double escala = getGraphicsConfiguration().getDefaultTransform().getScaleX();
		int w = (int) Math.ceil(rp.getWidth() * escala), h = (int) Math.ceil(rp.getHeight() * escala);
		if (w > 0 && h > 0 && Anim.activas) {
			instantanea = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
			Graphics2D g = instantanea.createGraphics();
			g.scale(escala, escala);
			rp.paint(g);
			g.dispose();
			alfaInstantanea = 1f;
			getGlassPane().setVisible(true);
		}
		Tema.setOscuro(oscuro);
		Tema.aplicarUIManager();
		Ajustes.setTemaOscuro(oscuro);
		lateral.setTema(oscuro);
		SwingUtilities.updateComponentTreeUI(this);
		Ctx.nav.refrescar();
		superior.actualizar();
		repaint();
		if (instantanea != null) {
			Anim.animar(420, t -> {
				alfaInstantanea = (float) (1 - t);
				getGlassPane().repaint();
			}, () -> {
				instantanea = null;
				getGlassPane().setVisible(false);
			});
		}
	}

	/** Al cambiar preferencias de fecha se repinta todo. */
	public void preferenciasCambiadas() {
		Fechas.reales();
		Ctx.nav.refrescar();
		superior.actualizar();
		repaint();
	}

}
