package taller.ui;

import java.awt.BorderLayout;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

import taller.modelo.AlertaStock;
import taller.modelo.Ajustes;
import taller.modelo.ErrorNegocio;
import taller.modelo.Fechas;
import taller.modelo.Fmt;
import taller.ui.vistas.FichaRepuesto;

/** Barra superior: migas de pan, buscador, reloj del taller y avisos. */
public class BarraSuperior extends JPanel {

	private final Boton atras = Boton.icono("atras", "Volver (Alt+←)");
	private final JPanel migas = UI.fila(8);
	private final Reloj reloj = new Reloj();
	private final Campana campana = new Campana();

	public BarraSuperior() {
		super(new BorderLayout());
		setOpaque(false);
		setBorder(new EmptyBorder(12, 22, 12, 24));
		atras.alClic(() -> Ctx.nav.atras());
		JPanel izq = UI.fila(10, atras, migas);
		add(izq, BorderLayout.WEST);
		JPanel der = UI.fila(12, new Buscador(), reloj, campana);
		add(der, BorderLayout.EAST);
	}

	@Override
	public Dimension getPreferredSize() {
		return new Dimension(600, 64);
	}

	@Override
	protected void paintComponent(Graphics g0) {
		Graphics2D g = Tema.g2(g0);
		g.setColor(Tema.p().borde);
		g.draw(new Line2D.Double(0, getHeight() - 0.5, getWidth(), getHeight() - 0.5));
		g.dispose();
	}

	public void actualizar() {
		atras.setVisible(Ctx.nav.puedeVolver());
		migas.removeAll();
		List<Vista> todas = Ctx.nav.migas();
		List<Object> vs = new ArrayList<>();
		if (todas.size() > 3) {
			vs.add(todas.get(0));
			vs.add("…");
			vs.addAll(todas.subList(todas.size() - 2, todas.size()));
		} else {
			vs.addAll(todas);
		}
		for (int i = 0; i < vs.size(); i++) {
			boolean ultima = i == vs.size() - 1;
			if (i > 0) {
				migas.add(new JComponent() {
					@Override
					public Dimension getPreferredSize() {
						return new Dimension(14, 14);
					}

					@Override
					protected void paintComponent(Graphics g0) {
						Graphics2D g = Tema.g2(g0);
						Iconos.pintar(g, "chevronDer", 0, 0, 14, Tema.p().textoTer);
						g.dispose();
					}
				});
			}
			Object o = vs.get(i);
			String texto = o instanceof Vista v ? v.titulo() : o.toString();
			Etiqueta e = Etiqueta.de(texto, ultima ? Etiqueta.Estilo.DESTACADO : Etiqueta.Estilo.SEC);
			e.setFont(ultima ? Tema.fs(14f) : Tema.f(14f));
			Dimension d = e.getPreferredSize();
			int max = ultima ? 260 : 150;
			if (d.width > max) {
				e.setPreferredSize(new Dimension(max, d.height));
			}
			migas.add(e);
		}
		migas.revalidate();
		migas.repaint();
		reloj.actualizar();
		campana.repaint();
		revalidate();
	}

	// ------------------------------------------------------------- buscador

	private static final class Buscador extends JComponent {
		private final Anim.Valor hover = new Anim.Valor(this, 0);

		Buscador() {
			setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
			setToolTipText("Buscar clientes, vehículos, citas, facturas… (Ctrl+K)");
			addMouseListener(new MouseAdapter() {
				@Override
				public void mouseEntered(MouseEvent e) {
					hover.ir(1);
				}

				@Override
				public void mouseExited(MouseEvent e) {
					hover.ir(0);
				}

				@Override
				public void mouseClicked(MouseEvent e) {
					PaletaComandos.abrir();
				}
			});
		}

		@Override
		public Dimension getPreferredSize() {
			return new Dimension(270, 38);
		}

		@Override
		protected void paintComponent(Graphics g0) {
			Graphics2D g = Tema.g2(g0);
			Tema.Paleta p = Tema.p();
			double w = getWidth(), h = getHeight();
			RoundRectangle2D.Double f = new RoundRectangle2D.Double(0.5, 0.5, w - 1, h - 1, 11, 11);
			g.setColor(Tema.mezcla(p.superficie, p.superficieHover, hover.get()));
			g.fill(f);
			g.setColor(Tema.mezcla(p.borde, p.bordeFuerte, hover.get()));
			g.draw(f);
			Iconos.pintar(g, "buscar", 12, (h - 17) / 2, 17, p.textoTer);
			g.setFont(Tema.f(13.3f));
			g.setColor(p.textoTer);
			FontMetrics fm = g.getFontMetrics();
			g.drawString("Buscar…", 38, (float) ((h - fm.getHeight()) / 2 + fm.getAscent()));
			g.setFont(Tema.fs(11f));
			fm = g.getFontMetrics();
			String k = "Ctrl K";
			int kw = fm.stringWidth(k) + 12;
			double kx = w - kw - 8;
			g.setColor(p.oscuro ? p.superficieHover : Tema.mezcla(p.fondo, p.borde, 0.4));
			g.fill(new RoundRectangle2D.Double(kx, (h - 22) / 2, kw, 22, 7, 7));
			g.setColor(p.textoSec);
			g.drawString(k, (float) (kx + 6), (float) ((h - fm.getHeight()) / 2 + fm.getAscent()));
			g.dispose();
		}
	}

	// ------------------------------------------------------------- reloj

	private static final class Reloj extends JComponent {
		private final Anim.Valor hover = new Anim.Valor(this, 0);
		private int dia = -1;
		private String anterior, actual, sub;
		private double transicion = 1;

		Reloj() {
			setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
			setToolTipText("Reloj del taller: avanzar días");
			addMouseListener(new MouseAdapter() {
				@Override
				public void mouseEntered(MouseEvent e) {
					hover.ir(1);
				}

				@Override
				public void mouseExited(MouseEvent e) {
					hover.ir(0);
				}

				@Override
				public void mouseClicked(MouseEvent e) {
					abrirPopover(Reloj.this);
				}
			});
		}

		void actualizar() {
			int hoy = Ctx.taller.hoy();
			String nuevo = Fechas.reales() ? Fmt.capitalizar(Fechas.corta(hoy)) : "Día " + hoy;
			sub = Fechas.reales() ? "Día " + hoy + " del taller" : "Reloj del taller";
			if (dia >= 0 && hoy != dia) {
				anterior = actual;
				actual = nuevo;
				Anim.animar(460, t -> {
					transicion = t;
					repaint();
				}, null);
			} else {
				actual = nuevo;
				transicion = 1;
			}
			dia = hoy;
			revalidate();
			repaint();
		}

		@Override
		public Dimension getPreferredSize() {
			FontMetrics fm = getFontMetrics(Tema.fs(13.4f));
			int w = Math.max(fm.stringWidth(actual == null ? "sáb 12 dic" : actual), 96);
			return new Dimension(w + 74, 42);
		}

		@Override
		protected void paintComponent(Graphics g0) {
			Graphics2D g = Tema.g2(g0);
			Tema.Paleta p = Tema.p();
			double w = getWidth(), h = getHeight();
			g.setColor(Tema.alfa(p.texto, (int) (hover.get() * (p.oscuro ? 16 : 10))));
			g.fill(new RoundRectangle2D.Double(0, 0, w, h, 12, 12));
			g.setColor(p.acentoSuave);
			g.fill(new RoundRectangle2D.Double(4, 4, 34, 34, 10, 10));
			Iconos.pintar(g, "agenda", 12, 12, 18, p.acento);
			g.setClip(44, 0, (int) w - 60, (int) h);
			g.setFont(Tema.fs(13.4f));
			FontMetrics fm = g.getFontMetrics();
			int base = 19;
			if (transicion < 1 && anterior != null) {
				g.setColor(Tema.alfa(p.texto, (int) (255 * (1 - transicion))));
				g.drawString(anterior, 46, (float) (base - 14 * transicion));
				g.setColor(Tema.alfa(p.texto, (int) (255 * transicion)));
				g.drawString(actual, 46, (float) (base + 14 * (1 - transicion)));
			} else {
				g.setColor(p.texto);
				g.drawString(actual == null ? "" : actual, 46, base);
			}
			g.setFont(Tema.f(11.5f));
			g.setColor(p.textoTer);
			g.drawString(sub == null ? "" : sub, 46, 34);
			g.setClip(null);
			Iconos.pintar(g, "chevronAbajo", w - 20, (h - 13) / 2, 13, p.textoTer);
			g.dispose();
			if (fm == null) {
				return;
			}
		}
	}

	private static void abrirPopover(JComponent ancla) {
		PanelAnimado panel = Capa.superficie(new Disposicion.Pila(12), 16);
		panel.setBorder(new EmptyBorder(18, 20, 20, 20));
		int hoy = Ctx.taller.hoy();
		panel.add(Etiqueta.de("Reloj del taller", Etiqueta.Estilo.MAYUS));
		panel.add(Etiqueta.de(Fmt.capitalizar(Fechas.larga(hoy)), Etiqueta.Estilo.TITULO));
		panel.add(Form.nota("El taller trabaja por días. El reloj solo avanza: con él se ven las citas de hoy, "
				+ "se emiten facturas y se calcula la morosidad (más de 30 días sin pagar)."));
		Capa[] capa = new Capa[1];
		Runnable[] cerrar = { () -> capa[0].cerrar() };
		Boton uno = Boton.primario("Avanzar 1 día", "chevronDer");
		uno.alClic(() -> {
			if (Ctx.hacer(() -> Ctx.servicio.avanzarReloj(1), null)) {
				cerrar[0].run();
			}
		});
		Boton siete = Boton.secundario("+7 días", null);
		siete.alClic(() -> {
			if (Ctx.hacer(() -> Ctx.servicio.avanzarReloj(7), null)) {
				cerrar[0].run();
			}
		});
		panel.add(UI.fila(8, UI.expandir(uno), siete));
		Campo n = new Campo("Nº de días").sufijo("días");
		Boton ir = Boton.secundario("Avanzar", null);
		Runnable avanzarN = () -> {
			try {
				int d = Form.entero(n, "Días");
				Ctx.servicio.avanzarReloj(d);
				cerrar[0].run();
			} catch (ErrorNegocio e) {
				Toasts.error("No se ha podido avanzar", e.getMessage());
			}
		};
		ir.alClic(avanzarN);
		panel.add(UI.fila(8, UI.expandir(n), ir));
		capa[0] = new Capa(panel, false, Capa.bajo(ancla, 330)).radioSombra(16);
		capa[0].alEnter(avanzarN);
		capa[0].abrir();
	}

	// ------------------------------------------------------------- campana

	private static final class Campana extends JComponent {
		private final Anim.Valor hover = new Anim.Valor(this, 0);

		Campana() {
			setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
			setToolTipText("Alertas de stock");
			addMouseListener(new MouseAdapter() {
				@Override
				public void mouseEntered(MouseEvent e) {
					hover.ir(1);
				}

				@Override
				public void mouseExited(MouseEvent e) {
					hover.ir(0);
				}

				@Override
				public void mouseClicked(MouseEvent e) {
					abrirAlertas(Campana.this);
				}
			});
		}

		int sinLeer() {
			return Math.max(0, Ctx.taller.alertas().size() - Ajustes.alertasVistas());
		}

		@Override
		public Dimension getPreferredSize() {
			return new Dimension(40, 40);
		}

		@Override
		protected void paintComponent(Graphics g0) {
			Graphics2D g = Tema.g2(g0);
			Tema.Paleta p = Tema.p();
			g.setColor(Tema.alfa(p.texto, (int) (hover.get() * (p.oscuro ? 16 : 10))));
			g.fill(new Ellipse2D.Double(0, 0, 40, 40));
			Iconos.pintar(g, "campana", 10, 10, 20, p.textoSec);
			int n = sinLeer();
			if (n > 0) {
				String s = n > 9 ? "9+" : Integer.toString(n);
				g.setColor(p.peligro);
				g.fill(new RoundRectangle2D.Double(21, 5, s.length() > 1 ? 20 : 16, 16, 16, 16));
				g.setFont(Tema.fs(10f));
				g.setColor(java.awt.Color.WHITE);
				FontMetrics fm = g.getFontMetrics();
				g.drawString(s, 21 + ((s.length() > 1 ? 20 : 16) - fm.stringWidth(s)) / 2f,
						5 + (16 - fm.getHeight()) / 2f + fm.getAscent());
			}
			g.dispose();
		}
	}

	private static void abrirAlertas(Campana campana) {
		PanelAnimado panel = Capa.superficie(new Disposicion.Pila(6), 16);
		panel.setBorder(new EmptyBorder(16, 12, 14, 12));
		JPanel cab = UI.fila(8, UI.expandir(Etiqueta.de("Alertas de stock", Etiqueta.Estilo.SUBTITULO)));
		cab.setBorder(new EmptyBorder(0, 8, 4, 8));
		panel.add(cab);
		List<AlertaStock> al = new ArrayList<>(Ctx.taller.alertas());
		java.util.Collections.reverse(al);
		Capa[] capa = new Capa[1];
		if (al.isEmpty()) {
			panel.add(new EstadoVacio("campana", "Todo en orden", "No hay repuestos bajo mínimos."));
		} else {
			int k = 0;
			for (AlertaStock a : al) {
				if (k++ >= 7) {
					break;
				}
				FilaLista f = new FilaLista("#AVISO:almacen", a.nombre(),
						"Bajó a " + a.stock() + " ud. (mínimo " + a.minimo() + ") · " + Fechas.corta(a.dia()), null);
				f.alClic(() -> {
					capa[0].cerrar();
					if (Ctx.taller.repuesto(a.codigo()) != null) {
						Ctx.nav.abrir(new FichaRepuesto(a.codigo()));
					}
				});
				panel.add(f);
			}
			Boton ver = Boton.fantasma("Ver almacén", "flecha").pequeno();
			ver.alClic(() -> {
				capa[0].cerrar();
				Ctx.nav.seccion("almacen");
			});
			JPanel pie = UI.fila(0, UI.hueco(), ver);
			pie.setBorder(new EmptyBorder(4, 0, 0, 4));
			panel.add(pie);
		}
		Ajustes.setAlertasVistas(Ctx.taller.alertas().size());
		campana.repaint();
		capa[0] = new Capa(panel, false, Capa.bajo(campana, 380)).radioSombra(16);
		capa[0].abrir();
	}
}
