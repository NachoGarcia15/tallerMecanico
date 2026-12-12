package taller.ui;

import java.awt.BorderLayout;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Line2D;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;

import taller.modelo.Fmt;
import taller.modelo.Taller;
import taller.ui.vistas.AsistenteCita;
import taller.ui.vistas.Comun;
import taller.ui.vistas.DetalleCita;
import taller.ui.vistas.DetalleFactura;
import taller.ui.vistas.FichaCliente;
import taller.ui.vistas.FichaEmpleado;
import taller.ui.vistas.FichaRepuesto;
import taller.ui.vistas.FichaVehiculo;
import taller.ui.vistas.VistaAlmacen;
import taller.ui.vistas.VistaClientes;
import taller.ui.vistas.VistaPersonal;
import taller.ui.vistas.VistaZonas;
import tallermecanico.Cita;
import tallermecanico.Cliente;
import tallermecanico.Empleado;
import tallermecanico.Factura;
import tallermecanico.Repuesto;
import tallermecanico.Vehiculo;

/** Búsqueda global y acciones rápidas (Ctrl+K). */
public final class PaletaComandos {

	private record Resultado(String grupo, String marca, String titulo, String subtitulo, Runnable accion) {
	}

	private static Capa abierta;

	private PaletaComandos() {
	}

	public static void abrir() {
		if (abierta != null && abierta.estaAbierta()) {
			return;
		}
		PanelAnimado panel = Capa.superficie(new BorderLayout(), 18);
		Campo campo = new Campo("Busca clientes, matrículas, citas, facturas, repuestos o acciones…") {
			@Override
			public Dimension getPreferredSize() {
				return new Dimension(100, 52);
			}
		};
		campo.icono("buscar");
		campo.setFont(Tema.f(15.5f));
		Lista lista = new Lista();
		JPanel cab = UI.panel(new BorderLayout());
		cab.setBorder(new EmptyBorder(12, 12, 8, 12));
		cab.add(campo);
		panel.add(cab, BorderLayout.NORTH);
		Desplazable sp = new Desplazable(lista);
		panel.add(sp, BorderLayout.CENTER);
		JComponent pie = new JComponent() {
			@Override
			public Dimension getPreferredSize() {
				return new Dimension(100, 40);
			}

			@Override
			protected void paintComponent(Graphics g0) {
				Graphics2D g = Tema.g2(g0);
				Tema.Paleta p = Tema.p();
				g.setColor(p.borde);
				g.draw(new Line2D.Double(0, 0.5, getWidth(), 0.5));
				g.setFont(Tema.f(12f));
				FontMetrics fm = g.getFontMetrics();
				int x = 18;
				String[][] t = { { "↑↓", "navegar" }, { "Intro", "abrir" }, { "Esc", "cerrar" } };
				for (String[] k : t) {
					int kw = fm.stringWidth(k[0]) + 12;
					g.setColor(p.oscuro ? p.superficieHover : Tema.mezcla(p.fondo, p.borde, 0.4));
					g.fill(new RoundRectangle2D.Double(x, 10, kw, 20, 6, 6));
					g.setColor(p.textoSec);
					g.drawString(k[0], x + 6, 10 + (20 - fm.getHeight()) / 2 + fm.getAscent());
					x += kw + 6;
					g.setColor(p.textoTer);
					g.drawString(k[1], x, 10 + (20 - fm.getHeight()) / 2 + fm.getAscent());
					x += fm.stringWidth(k[1]) + 18;
				}
				g.dispose();
			}
		};
		panel.add(pie, BorderLayout.SOUTH);
		panel.setPreferredSize(new Dimension(640, 520));
		Capa capa = new Capa(panel, true, Capa.arriba(640, 96));
		abierta = capa;
		lista.alElegir = r -> {
			capa.cerrar();
			SwingUtilities.invokeLater(r.accion);
		};
		lista.setResultados(buscar(""));
		campo.alCambiar(() -> {
			lista.setResultados(buscar(campo.valor()));
			sp.getVerticalScrollBar().setValue(0);
		});
		campo.addKeyListener(new KeyAdapter() {
			@Override
			public void keyPressed(KeyEvent e) {
				if (e.getKeyCode() == KeyEvent.VK_DOWN) {
					lista.mover(1);
					e.consume();
				} else if (e.getKeyCode() == KeyEvent.VK_UP) {
					lista.mover(-1);
					e.consume();
				}
			}
		});
		capa.alEnter(lista::elegirActual);
		capa.abrir();
		SwingUtilities.invokeLater(campo::requestFocusInWindow);
	}

	private static List<Resultado> buscar(String q) {
		Taller t = Ctx.taller;
		List<Resultado> r = new ArrayList<>();
		List<Resultado> acciones = new ArrayList<>();
		acciones.add(new Resultado("Acciones", "#ACENTO:calendarioMas", "Nueva cita", "Asistente de citas",
				() -> AsistenteCita.abrir(null, null, null)));
		acciones.add(new Resultado("Acciones", "#ACENTO:personaMas", "Nuevo cliente", "Alta con su primer vehículo",
				VistaClientes::dialogoAlta));
		acciones.add(new Resultado("Acciones", "#ACENTO:personal", "Nuevo mecánico", "Alta de personal",
				() -> VistaPersonal.dialogoMecanico()));
		acciones.add(new Resultado("Acciones", "#ACENTO:escudo", "Nuevo jefe de taller", "Alta de personal",
				() -> VistaPersonal.dialogoJefe()));
		acciones.add(new Resultado("Acciones", "#ACENTO:caja", "Nuevo repuesto", "Alta en el almacén",
				VistaAlmacen::dialogoAlta));
		acciones.add(new Resultado("Acciones", "#ACENTO:zonas", "Nueva zona de trabajo", "Alta de zona",
				VistaZonas::dialogoAlta));
		acciones.add(new Resultado("Acciones", "#INFO:reloj", "Avanzar el reloj un día", "Reloj del taller",
				() -> Ctx.hacer(() -> Ctx.servicio.avanzarReloj(1), null)));
		acciones.add(new Resultado("Acciones", "#VIOLETA:luna", "Cambiar tema claro / oscuro", "Apariencia",
				() -> Ctx.ventana.alternarTema()));
		acciones.add(new Resultado("Acciones", "#INFO:mas", "Aumentar el tamaño (zoom)",
				"Ahora " + Zoom.texto(Zoom.actual()) + " · Ctrl +", () -> Zoom.paso(1)));
		acciones.add(new Resultado("Acciones", "#INFO:menos", "Reducir el tamaño (zoom)",
				"Ahora " + Zoom.texto(Zoom.actual()) + " · Ctrl −", () -> Zoom.paso(-1)));
		String[][] secciones = { { "inicio", "Inicio", "inicio" }, { "agenda", "Agenda", "agenda" },
				{ "citas", "Citas", "citas" }, { "clientes", "Clientes", "clientes" },
				{ "personal", "Personal", "personal" }, { "zonas", "Zonas de trabajo", "zonas" },
				{ "almacen", "Almacén", "almacen" }, { "facturacion", "Facturación", "facturas" },
				{ "informes", "Informes", "informes" }, { "actividad", "Actividad", "actividad" },
				{ "ajustes", "Ajustes", "ajustes" } };
		for (String[] s : secciones) {
			acciones.add(new Resultado("Ir a", "@" + s[2], s[1], "Sección", () -> Ctx.nav.seccion(s[0])));
		}
		for (Resultado a : acciones) {
			if (Comun.coincide(q, a.titulo, a.subtitulo, a.grupo)) {
				r.add(a);
			}
		}
		if (q.isBlank()) {
			return r;
		}
		int n = 0;
		for (Cliente c : t.clientes()) {
			StringBuilder mats = new StringBuilder();
			for (Vehiculo v : t.vehiculosDe(c)) {
				mats.append(v.getMatricula()).append(' ');
			}
			if (Comun.coincide(q, Taller.nombre(c), c.getDni(), c.getTelefono(), c.getCorreoElectronico(),
					mats.toString()) && n++ < 6) {
				r.add(new Resultado("Clientes", Taller.iniciales(c), Taller.nombre(c),
						c.getDni() + " · " + c.getTelefono() + (c.isMoroso() ? " · moroso" : ""),
						() -> Ctx.nav.abrir(new FichaCliente(c.getDni()))));
			}
		}
		n = 0;
		for (Vehiculo v : t.vehiculos()) {
			if (Comun.coincide(q, v.getMatricula(), Taller.modelo(v), Taller.nombreTipo(v.getTipo()))
					&& n++ < 6) {
				r.add(new Resultado("Vehículos", "@" + Iconos.deTipo(v.getTipo()), v.getMatricula(),
						Taller.modelo(v) + " · " + Taller.nombre(v.getPropietario()),
						() -> Ctx.nav.abrir(new FichaVehiculo(v.getMatricula()))));
			}
		}
		n = 0;
		for (Cita c : t.citas()) {
			if (Comun.coincide(q, t.id(c), c.getMotivo(), c.getVehiculo().getMatricula(),
					Taller.nombre(c.getVehiculo().getPropietario()), Taller.estado(c), c.getZona().getCodigo())
					&& n++ < 6) {
				r.add(new Resultado("Citas", "#" + Comun.tono(c).name() + ":citas",
						t.id(c) + " · " + (c.getMotivo() == null || c.getMotivo().isEmpty() ? "Sin motivo" : c.getMotivo()),
						Taller.estado(c) + " · " + Comun.rango(c) + " · " + c.getVehiculo().getMatricula(),
						() -> Ctx.nav.abrir(new DetalleCita(t.id(c)))));
			}
		}
		n = 0;
		for (Factura f : t.facturas()) {
			if (Comun.coincide(q, f.getNumero(), Taller.nombre(f.getCita().getVehiculo().getPropietario()),
					t.id(f.getCita())) && n++ < 6) {
				r.add(new Resultado("Facturas", "#" + Comun.tono(f).name() + ":facturas", f.getNumero(),
						Fmt.eur(f.getImporteTotal()) + " · " + Taller.nombre(f.getEstadoPago()) + " · "
								+ Taller.nombre(f.getCita().getVehiculo().getPropietario()),
						() -> Ctx.nav.abrir(new DetalleFactura(f.getNumero()))));
			}
		}
		n = 0;
		for (Repuesto p : t.repuestos()) {
			if (Comun.coincide(q, p.getCodigoReferencia(), p.getNombre(), Taller.nombreTipo(p.getTipo()))
					&& n++ < 6) {
				r.add(new Resultado("Repuestos", p.isBajoMinimos() ? "#AVISO:caja" : "@caja", p.getNombre(),
						p.getCodigoReferencia() + " · " + p.getStock() + " en stock",
						() -> Ctx.nav.abrir(new FichaRepuesto(p.getCodigoReferencia()))));
			}
		}
		n = 0;
		for (Empleado e : t.empleados()) {
			if (Comun.coincide(q, Taller.nombre(e), e.getDni(), Taller.rol(e)) && n++ < 6) {
				r.add(new Resultado("Personal", Taller.iniciales(e), Taller.nombre(e), Taller.rol(e) + " · " + e.getDni(),
						() -> Ctx.nav.abrir(new FichaEmpleado(e.getDni()))));
			}
		}
		return r;
	}

	private static final class Lista extends JComponent {
		private List<Resultado> res = new ArrayList<>();
		private int sel;
		private java.util.function.Consumer<Resultado> alElegir;
		private static final int ALTO = 48, GRUPO = 30;

		Lista() {
			setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
			MouseAdapter ma = new MouseAdapter() {
				@Override
				public void mouseMoved(MouseEvent e) {
					int i = indice(e.getY());
					if (i >= 0 && i != sel) {
						sel = i;
						repaint();
					}
				}

				@Override
				public void mouseClicked(MouseEvent e) {
					int i = indice(e.getY());
					if (i >= 0) {
						sel = i;
						elegirActual();
					}
				}
			};
			addMouseListener(ma);
			addMouseMotionListener(ma);
		}

		void setResultados(List<Resultado> r) {
			this.res = r;
			this.sel = 0;
			revalidate();
			repaint();
		}

		void elegirActual() {
			if (sel >= 0 && sel < res.size()) {
				alElegir.accept(res.get(sel));
			}
		}

		void mover(int d) {
			if (res.isEmpty()) {
				return;
			}
			sel = (sel + d + res.size()) % res.size();
			int y = yDe(sel);
			scrollRectToVisible(new Rectangle(0, y - (sel == 0 ? GRUPO : 4), 10, ALTO + 8));
			repaint();
		}

		private int yDe(int i) {
			int y = 6;
			String g = null;
			for (int k = 0; k <= i && k < res.size(); k++) {
				if (!res.get(k).grupo.equals(g)) {
					g = res.get(k).grupo;
					y += GRUPO;
				}
				if (k < i) {
					y += ALTO;
				}
			}
			return y;
		}

		private int indice(int my) {
			for (int i = 0; i < res.size(); i++) {
				int y = yDe(i);
				if (my >= y && my < y + ALTO) {
					return i;
				}
			}
			return -1;
		}

		@Override
		public Dimension getPreferredSize() {
			if (res.isEmpty()) {
				return new Dimension(100, 160);
			}
			return new Dimension(100, yDe(res.size() - 1) + ALTO + 8);
		}

		@Override
		protected void paintComponent(Graphics g0) {
			Graphics2D g = Tema.g2(g0);
			Tema.Paleta p = Tema.p();
			int w = getWidth();
			if (res.isEmpty()) {
				g.setFont(Tema.f(14f));
				g.setColor(p.textoSec);
				String s = "Sin resultados. Prueba con un nombre, DNI, matrícula o número.";
				FontMetrics fm = g.getFontMetrics();
				g.drawString(s, (w - fm.stringWidth(s)) / 2, 80);
				g.dispose();
				return;
			}
			String grupo = null;
			for (int i = 0; i < res.size(); i++) {
				Resultado r = res.get(i);
				int y = yDe(i);
				if (!r.grupo.equals(grupo)) {
					grupo = r.grupo;
					g.setFont(Tema.fs(11f));
					g.setColor(p.textoTer);
					g.drawString(grupo.toUpperCase(), 22, y - 9);
				}
				if (i == sel) {
					g.setColor(p.oscuro ? p.superficieHover : Tema.mezcla(p.fondo, p.borde, 0.35));
					g.fill(new RoundRectangle2D.Double(10, y, w - 20, ALTO, 12, 12));
				}
				String m = r.marca;
				if (m.startsWith("#")) {
					String[] partes = m.substring(1).split(":");
					Tema.Tono tono = Tema.Tono.valueOf(partes[0]);
					g.setColor(tono.suave());
					g.fill(new RoundRectangle2D.Double(20, y + 8, 32, 32, 10, 10));
					Iconos.pintar(g, partes[1], 27, y + 15, 18, tono.fuerte());
				} else {
					Tabla.pintarAvatar(g, m, 20, y + 8, 32);
				}
				g.setFont(Tema.fs(13.6f));
				g.setColor(p.texto);
				FontMetrics fm = g.getFontMetrics();
				g.drawString(Tabla.recortar(r.titulo, fm, w - 110), 64, y + 21);
				g.setFont(Tema.f(12.2f));
				g.setColor(p.textoSec);
				fm = g.getFontMetrics();
				g.drawString(Tabla.recortar(r.subtitulo, fm, w - 110), 64, y + 38);
				if (i == sel) {
					Iconos.pintar(g, "flecha", w - 42, y + 15, 18, p.textoTer);
				}
			}
			g.dispose();
		}
	}
}
