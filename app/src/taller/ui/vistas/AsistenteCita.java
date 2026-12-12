package taller.ui.vistas;

import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JComponent;
import javax.swing.JPanel;

import taller.modelo.Comando;
import taller.modelo.ErrorNegocio;
import taller.modelo.Fechas;
import taller.modelo.Fmt;
import taller.modelo.Reglas;
import taller.modelo.Servicio;
import taller.modelo.Taller;
import taller.ui.Anim;
import taller.ui.Boton;
import taller.ui.Campo;
import taller.ui.Ctx;
import taller.ui.Desplegable;
import taller.ui.Dialogo;
import taller.ui.Etiqueta;
import taller.ui.Form;
import taller.ui.Iconos;
import taller.ui.SelectorDias;
import taller.ui.Tarjeta;
import taller.ui.Tema;
import taller.ui.Toasts;
import taller.ui.UI;
import tallermecanico.Mecanico;
import tallermecanico.Vehiculo;
import tallermecanico.ZonaTrabajo;

/** RF25 · Asistente de nueva cita en tres pasos (con RF30: disponibilidad y huecos). */
public final class AsistenteCita {

	private final Taller t = Comun.t();
	private int paso;
	private final Pasos indicador = new Pasos();
	private final JPanel cartas = new JPanel(new CardLayout()) {
		@Override
		public java.awt.Dimension getPreferredSize() {
			for (java.awt.Component c : getComponents()) {
				if (c.isVisible()) {
					return c.getPreferredSize();
				}
			}
			return super.getPreferredSize();
		}
	};
	private Dialogo dialogo;
	private final Boton atras = Boton.secundario("Atrás", "atras");

	// paso 1
	private final Desplegable<Vehiculo> vehiculo;
	private final Desplegable<ZonaTrabajo> zona = new Desplegable<>(List.of(),
			z -> z.getCodigo() + " · " + z.getMaxVehiculos() + " plaza" + (z.getMaxVehiculos() == 1 ? "" : "s"));
	private final Etiqueta notaZona = Etiqueta.de(" ", Etiqueta.Estilo.PEQUENA);
	private final Campo motivo = new Campo("Ej.: revisión de los 60.000 km, ruido al frenar…");
	// paso 2
	private final Campo duracion = new Campo("Días", "1").sufijo("días");
	private final SelectorDias selector;
	private final Etiqueta estadoFecha = Etiqueta.de(" ", Etiqueta.Estilo.DESTACADO);
	private final Etiqueta detalleFecha = Etiqueta.de(" ", Etiqueta.Estilo.SEC);
	// paso 3
	private final FormIntervencion form = new FormIntervencion();
	private final Desplegable<Mecanico> mecanico = new Desplegable<>(List.of(),
			m -> m == null ? "Asignar más tarde" : Taller.nombre(m) + " · " + Fmt.horas(Comun.t().horasDe(m)) + " trabajadas");
	private final Campo horas = new Campo("0", "0").sufijo("h");
	private final Campo tarifa = new Campo("35", "35").sufijo("€/h");
	private final Campo tarea = new Campo("Tarea a realizar (opcional)");

	{
		cartas.setOpaque(false);
	}

	public static void abrir(String matricula, String zona, Integer dia) {
		abrirCon(matricula, zona, dia == null ? -1 : dia, 1);
	}

	public static void abrirCon(String matricula, String zona, int dia, int dur) {
		Taller t = Comun.t();
		if (t.vehiculos().isEmpty()) {
			Dialogo.nuevo("Primero, un cliente", "Para crear una cita necesitas al menos un cliente con un vehículo.")
					.icono("clientes", Tema.Tono.INFO).secundario("Cancelar")
					.primario("Dar de alta un cliente", "personaMas", () -> javax.swing.SwingUtilities
							.invokeLater(VistaClientes::dialogoAlta))
					.ancho(460).mostrar();
			return;
		}
		if (t.zonas().isEmpty()) {
			Dialogo.nuevo("Primero, una zona", "Para crear una cita necesitas al menos una zona de trabajo.")
					.icono("zonas", Tema.Tono.INFO).secundario("Cancelar")
					.primario("Crear una zona", "mas", () -> javax.swing.SwingUtilities.invokeLater(VistaZonas::dialogoAlta))
					.ancho(460).mostrar();
			return;
		}
		new AsistenteCita(matricula, zona, dia, dur).mostrar();
	}

	private AsistenteCita(String matricula, String zonaIni, int dia, int dur) {
		vehiculo = new Desplegable<>(new ArrayList<>(t.vehiculos()),
				v -> v.getMatricula() + " · " + Taller.modelo(v) + " · " + Taller.nombre(v.getPropietario()));
		vehiculo.iconos(v -> Iconos.deTipo(v.getTipo()));
		zona.iconos(z -> Iconos.deTipo(z.getTipoAdmitido()));
		selector = new SelectorDias(t, t.hoy());
		duracion.setText(Integer.toString(Math.max(1, dur)));
		if (matricula != null && t.vehiculo(matricula) != null) {
			vehiculo.setSelectedItem(t.vehiculo(matricula));
		} else if (zonaIni != null && t.zona(zonaIni) != null) {
			for (Vehiculo v : t.vehiculos()) {
				if (v.getTipo() == t.zona(zonaIni).getTipoAdmitido()) {
					vehiculo.setSelectedItem(v);
					break;
				}
			}
		}
		filtrarZonas(zonaIni);
		vehiculo.alCambiar(() -> filtrarZonas(zona.sel() == null ? null : zona.sel().getCodigo()));
		zona.alCambiar(this::actualizarSelector);
		duracion.alCambiar(this::actualizarSelector);
		selector.alElegir(d -> actualizarEstado());
		if (dia >= t.hoy()) {
			selector.seleccionar(dia, false);
		} else {
			selector.seleccionar(t.hoy(), false);
		}
		actualizarSelector();

		// paso 1
		JPanel p1 = UI.pila(16, Form.campo("Vehículo", vehiculo),
				UI.pila(6, Form.campo("Zona de trabajo", zona), notaZona), Form.campo("Motivo de la cita", motivo));
		// paso 2
		Boton sugerir = Boton.suave("Sugerir primer hueco", "buscar").pequeno();
		sugerir.alClic(this::sugerir);
		Tarjeta est = new Tarjeta(new taller.ui.Disposicion.Pila(3));
		est.padding(12, 16, 12, 16).fondo(() -> Tema.p().oscuro ? Tema.p().superficieHover : Tema.p().fondo);
		est.add(estadoFecha);
		est.add(detalleFecha);
		JPanel p2 = UI.pila(14,
				UI.fila(14, UI.anchoFijo(Form.campo("Duración estimada", duracion), 160), UI.hueco(),
						UI.pila(0, UI.espacio(1, 18), sugerir)),
				Form.campo("Día de inicio", selector), leyenda(), est);
		// paso 3
		JPanel p3 = UI.pila(14, form.panel(), Form.seccion("Mecánico (opcional)"),
				Form.campo("Mecánico", mecanico),
				UI.rejilla(3, 14, Form.campo("Horas estimadas", horas), Form.campo("Tarifa", tarifa),
						Form.campo("Tarea", tarea)));
		cartas.add(p1, "0");
		cartas.add(p2, "1");
		cartas.add(p3, "2");
	}

	private static JComponent leyenda() {
		JPanel f = UI.fila(16);
		Object[][] it = { { "Libre", Tema.Tono.EXITO }, { "Con otras citas", Tema.Tono.AVISO },
				{ "No disponible", Tema.Tono.PELIGRO } };
		for (Object[] o : it) {
			Tema.Tono tono = (Tema.Tono) o[1];
			JComponent punto = new JComponent() {
				@Override
				public Dimension getPreferredSize() {
					return new Dimension(8, 8);
				}

				@Override
				protected void paintComponent(Graphics g0) {
					Graphics2D g = Tema.g2(g0);
					g.setColor(tono.fuerte());
					g.fill(new Ellipse2D.Double(0, 0, 8, 8));
					g.dispose();
				}
			};
			f.add(UI.fila(6, punto, Etiqueta.de((String) o[0], Etiqueta.Estilo.PEQUENA)));
		}
		return f;
	}

	private void filtrarZonas(String preferida) {
		Vehiculo v = vehiculo.sel();
		List<ZonaTrabajo> zs = new ArrayList<>();
		ZonaTrabajo pref = null;
		for (ZonaTrabajo z : t.zonas()) {
			if (v == null || z.getTipoAdmitido() == v.getTipo()) {
				zs.add(z);
				if (z.getCodigo().equals(preferida)) {
					pref = z;
				}
			}
		}
		zona.setItems(zs, pref != null ? pref : zs.isEmpty() ? null : zs.get(0));
		if (v != null && zs.isEmpty()) {
			notaZona.setText("No hay zonas para " + Taller.nombreTipo(v.getTipo()).toLowerCase()
					+ ". Crea una en «Zonas de trabajo».");
			notaZona.color(() -> Tema.p().peligro);
		} else if (v != null) {
			notaZona.setText("Solo se muestran las zonas que admiten " + Taller.nombreTipo(v.getTipo()).toLowerCase()
					+ " (regla 12 del modelo).");
			notaZona.color(() -> Tema.p().textoTer);
		}
		List<Mecanico> ms = new ArrayList<>();
		ms.add(null);
		for (Mecanico m : t.mecanicos()) {
			if (v != null && m.getEspecialidad() == v.getTipo()) {
				ms.add(m);
			}
		}
		mecanico.setItems(ms, null);
		actualizarSelector();
	}

	private int dur() {
		try {
			return Math.max(1, Math.min(365, Integer.parseInt(duracion.valor())));
		} catch (NumberFormatException e) {
			return 1;
		}
	}

	private void actualizarSelector() {
		if (selector == null) {
			return;
		}
		selector.configurar(vehiculo.sel(), zona.sel(), dur());
		actualizarEstado();
	}

	private void actualizarEstado() {
		int d = selector.seleccion();
		if (d < 0 || zona.sel() == null) {
			estadoFecha.setText("Elige un día");
			detalleFecha.setText(" ");
			return;
		}
		List<String> conf = Reglas.conflictosCita(t, vehiculo.sel(), zona.sel(), d, d + dur(), null);
		if (conf.isEmpty()) {
			estadoFecha.setText("Disponible · " + Fechas.rango(d, d + dur()));
			estadoFecha.color(() -> Tema.p().exito);
			int otras = 0;
			for (int k = d; k < d + dur(); k++) {
				otras = Math.max(otras, t.activasEnZona(zona.sel(), k));
			}
			detalleFecha.setText(otras == 0 ? "La zona está libre esos días."
					: "La zona tiene " + Fmt.plural(otras, "cita", "citas") + " a la vez de "
							+ zona.sel().getMaxVehiculos() + " plazas; cabe una más.");
		} else {
			estadoFecha.setText("No disponible");
			estadoFecha.color(() -> Tema.p().peligro);
			detalleFecha.setText(conf.get(0));
		}
		if (dialogo != null) {
			dialogo.relayout();
		}
	}

	private void sugerir() {
		if (zona.sel() == null) {
			return;
		}
		int h = Reglas.primerHueco(t, vehiculo.sel(), zona.sel(), t.hoy(), dur());
		if (h < 0) {
			Toasts.info("Sin huecos", "No hay ningún hueco en los próximos dos años.");
			return;
		}
		selector.seleccionar(h, true);
	}

	private void mostrar() {
		JPanel cont = UI.pila(18, indicador, cartas);
		dialogo = Dialogo.nuevo("Nueva cita", "Programa la visita de un vehículo al taller.").icono("calendarioMas",
				Tema.Tono.ACENTO).contenido(cont).ancho(680);
		atras.alClic(() -> ir(paso - 1));
		atras.setVisible(false);
		dialogo.pieIzquierda(atras);
		dialogo.secundario("Cancelar");
		dialogo.primario("Continuar", "chevronDer", this::avanzar);
		form.alCambiarTipo(dialogo::relayout);
		dialogo.mostrar();
	}

	private void ir(int p) {
		int antes = paso;
		paso = Math.max(0, Math.min(2, p));
		((CardLayout) cartas.getLayout()).show(cartas, Integer.toString(paso));
		atras.setVisible(paso > 0);
		dialogo.botonPrimario().setTexto(paso == 2 ? "Crear cita" : "Continuar");
		indicador.ir(paso, antes);
		dialogo.limpiarError();
		dialogo.relayout();
	}

	private void avanzar() {
		if (paso == 0) {
			if (vehiculo.sel() == null) {
				throw new ErrorNegocio("Elige el vehículo.");
			}
			if (zona.sel() == null) {
				throw new ErrorNegocio("No hay ninguna zona compatible con este vehículo.");
			}
			actualizarSelector();
			int dsel = selector.seleccion();
			if (dsel < t.hoy() || !Reglas.conflictosCita(t, vehiculo.sel(), zona.sel(), dsel, dsel + dur(), null)
					.isEmpty()) {
				// el día propuesto no está libre: se salta al primer hueco disponible
				int h = Reglas.primerHueco(t, vehiculo.sel(), zona.sel(), t.hoy(), dur());
				if (h >= 0) {
					selector.seleccionar(h, true);
				}
			}
			ir(1);
			throw new Dialogo.SinCerrar();
		}
		if (paso == 1) {
			int n = Form.entero(duracion, "Duración");
			if (n < 1 || n > 365) {
				throw new ErrorNegocio("La duración debe estar entre 1 y 365 días.");
			}
			int d = selector.seleccion();
			if (d < t.hoy()) {
				throw new ErrorNegocio("Elige un día de inicio a partir de hoy.");
			}
			List<String> conf = Reglas.conflictosCita(t, vehiculo.sel(), zona.sel(), d, d + n, null);
			if (!conf.isEmpty()) {
				throw new ErrorNegocio(conf.get(0));
			}
			ir(2);
			throw new Dialogo.SinCerrar();
		}
		// crear
		String id = t.siguienteIdCita();
		String intId = t.siguienteIdIntervencion(0);
		int d = selector.seleccion();
		int n = dur();
		List<Comando> cmds = new ArrayList<>();
		cmds.add(Servicio.cmdCita(vehiculo.sel().getMatricula(), zona.sel().getCodigo(), d, d + n, motivo.valor()));
		cmds.add(form.comando(id));
		Mecanico m = mecanico.sel();
		if (m != null) {
			double h = Form.decimal(horas, "Horas");
			double tf = Form.decimal(tarifa, "Tarifa");
			cmds.add(Servicio.cmdAsignar(intId, m.getDni(), h, tf, tarea.valor()));
		}
		String creada = Ctx.servicio.crearCita("Cita " + id + " creada para " + vehiculo.sel().getMatricula(),
				cmds.toArray(new Comando[0]));
		String abrir = creada != null && t.cita(creada) != null ? creada : id;
		Toasts.exito("Cita " + abrir + " creada", Fechas.rango(d, d + n) + " en " + zona.sel().getCodigo());
		javax.swing.SwingUtilities.invokeLater(() -> {
			if (t.cita(abrir) != null) {
				Ctx.nav.abrir(new DetalleCita(abrir));
			}
		});
	}

	/** Indicador de pasos con barra de progreso animada. */
	private static final class Pasos extends JComponent {
		private final String[] nombres = { "Vehículo y zona", "Fecha", "Primera intervención" };
		private double pos;
		private int actual;

		void ir(int p, int antes) {
			actual = p;
			double desde = pos;
			Anim.animar(320, t -> {
				pos = desde + (p - desde) * t;
				repaint();
			}, null);
		}

		@Override
		public Dimension getPreferredSize() {
			return new Dimension(500, 52);
		}

		@Override
		protected void paintComponent(Graphics g0) {
			Graphics2D g = Tema.g2(g0);
			Tema.Paleta p = Tema.p();
			int w = getWidth();
			double seg = w / 3.0;
			g.setStroke(new java.awt.BasicStroke(3f, java.awt.BasicStroke.CAP_ROUND, java.awt.BasicStroke.JOIN_ROUND));
			g.setColor(p.oscuro ? p.superficieHover : Tema.mezcla(p.fondo, p.borde, 0.6));
			g.draw(new Line2D.Double(4, 46, w - 4, 46));
			g.setColor(p.acento);
			g.draw(new Line2D.Double(4, 46, Math.max(4, seg * (pos + 1) - 4), 46));
			for (int i = 0; i < 3; i++) {
				double x = seg * i;
				boolean hecho = i < actual, act = i == actual;
				g.setColor(hecho || act ? p.acento : (p.oscuro ? p.superficieHover : Tema.mezcla(p.fondo, p.borde, 0.6)));
				g.fill(new Ellipse2D.Double(x, 4, 26, 26));
				if (hecho) {
					Iconos.pintar(g, "check", x + 6, 10, 14, p.acentoTexto);
				} else {
					g.setFont(Tema.fs(12.5f));
					FontMetrics fm = g.getFontMetrics();
					String s = Integer.toString(i + 1);
					g.setColor(act ? p.acentoTexto : p.textoSec);
					g.drawString(s, (float) (x + 13 - fm.stringWidth(s) / 2.0), 4 + (26 - fm.getHeight()) / 2f + fm.getAscent());
				}
				g.setFont(act ? Tema.fs(13f) : Tema.f(13f));
				g.setColor(act ? p.texto : p.textoSec);
				FontMetrics fm = g.getFontMetrics();
				g.drawString(nombres[i], (float) (x + 34), 4 + (26 - fm.getHeight()) / 2f + fm.getAscent());
			}
			g.dispose();
		}
	}
}
