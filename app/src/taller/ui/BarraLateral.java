package taller.ui;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

import javax.swing.JComponent;

/** Barra lateral de navegación sobre el verde del logotipo, con indicador que se desliza y contadores. */
public class BarraLateral extends JComponent {

	public record Item(String clave, String texto, String icono, String grupo) {
	}

	public record Insignia(int n, Tema.Tono tono) {
	}

	private static final int ANCHO = 236, ALTO_ITEM = 38, CABECERA = 84;

	private final List<Item> items = new ArrayList<>();
	private final Item ajustes = new Item("ajustes", "Ajustes", "ajustes", null);
	private String seleccion = "inicio";
	private int hover = -2;
	private final Anim.Valor ySel = new Anim.Valor(this, -1, 0.24);
	private Function<String, Insignia> insignias = k -> null;
	private final Interruptor tema;
	private final java.util.function.Consumer<String> alElegir;

	public BarraLateral(java.util.function.Consumer<String> alElegir, java.util.function.Consumer<Boolean> alTema) {
		this.alElegir = alElegir;
		items.add(new Item("inicio", "Inicio", "inicio", "General"));
		items.add(new Item("agenda", "Agenda", "agenda", "General"));
		items.add(new Item("citas", "Citas", "citas", "General"));
		items.add(new Item("clientes", "Clientes", "clientes", "Taller"));
		items.add(new Item("personal", "Personal", "personal", "Taller"));
		items.add(new Item("zonas", "Zonas de trabajo", "zonas", "Taller"));
		items.add(new Item("almacen", "Almacén", "almacen", "Taller"));
		items.add(new Item("facturacion", "Facturación", "facturas", "Gestión"));
		items.add(new Item("informes", "Informes", "informes", "Gestión"));
		items.add(new Item("actividad", "Actividad", "actividad", "Gestión"));
		setLayout(null);
		tema = new Interruptor(Tema.oscuro());
		tema.alCambiar(alTema);
		add(tema);
		MouseAdapter ma = new MouseAdapter() {
			@Override
			public void mouseMoved(MouseEvent e) {
				int i = indiceEn(e.getY());
				if (i != hover) {
					hover = i;
					setCursor(Cursor.getPredefinedCursor(i != -2 ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
					repaint();
				}
			}

			@Override
			public void mouseExited(MouseEvent e) {
				hover = -2;
				repaint();
			}

			@Override
			public void mouseClicked(MouseEvent e) {
				int i = indiceEn(e.getY());
				if (i == -1) {
					alElegir.accept(ajustes.clave);
				} else if (i >= 0) {
					alElegir.accept(items.get(i).clave);
				}
			}
		};
		addMouseListener(ma);
		addMouseMotionListener(ma);
	}

	public void setInsignias(Function<String, Insignia> f) {
		this.insignias = f;
		repaint();
	}

	public void setTema(boolean oscuro) {
		tema.setActivo(oscuro, false);
	}

	public void seleccionar(String clave) {
		this.seleccion = clave;
		double y = yDe(clave);
		if (ySel.get() < 0) {
			ySel.fijar(y);
		} else {
			ySel.ir(y);
		}
		repaint();
	}

	private double yDe(String clave) {
		if (ajustes.clave.equals(clave)) {
			return yAjustes();
		}
		for (int i = 0; i < items.size(); i++) {
			if (items.get(i).clave.equals(clave)) {
				return yItem(i);
			}
		}
		return -100;
	}

	private int yItem(int i) {
		int y = CABECERA;
		String grupo = null;
		for (int k = 0; k <= i; k++) {
			Item it = items.get(k);
			if (!it.grupo.equals(grupo)) {
				grupo = it.grupo;
				y += k == 0 ? 10 : 20;
			}
			if (k < i) {
				y += ALTO_ITEM + 2;
			}
		}
		return y;
	}

	private int yAjustes() {
		return getHeight() - 94;
	}

	private int indiceEn(int my) {
		for (int i = 0; i < items.size(); i++) {
			int y = yItem(i);
			if (my >= y && my < y + ALTO_ITEM) {
				return i;
			}
		}
		int ya = yAjustes();
		if (my >= ya && my < ya + ALTO_ITEM) {
			return -1;
		}
		return -2;
	}

	@Override
	public Dimension getPreferredSize() {
		return new Dimension(ANCHO, 600);
	}

	@Override
	public void doLayout() {
		Dimension d = tema.getPreferredSize();
		tema.setBounds(ANCHO - 24 - d.width, getHeight() - 50 + (34 - d.height) / 2, d.width, d.height);
		if (seleccion != null) {
			ySel.fijar(yDe(seleccion));
		}
	}

	private static final Color CLARO = Logo.HIELO, MEDIO = new Color(0xB5C4BD);

	@Override
	protected void paintComponent(Graphics g0) {
		Graphics2D g = Tema.g2(g0);
		int w = getWidth(), h = getHeight();
		g.setColor(Tema.p().lateral);
		g.fillRect(0, 0, w, h);
		// el logotipo aterriza aquí al final de la animación de entrada
		Logo.pintar(g, 20, 24, 36);
		g.setFont(Tema.titular(22f));
		g.setColor(CLARO);
		g.drawString(Logo.NOMBRE, 67, 50);
		double ys = ySel.get();
		if (ys >= 0) {
			g.setColor(new Color(255, 255, 255, 26));
			g.fill(new RoundRectangle2D.Double(12, ys, w - 24, ALTO_ITEM, 12, 12));
		}
		for (int i = 0; i < items.size(); i++) {
			pintarItem(g, items.get(i), yItem(i), i == hover);
		}
		pintarItem(g, ajustes, yAjustes(), hover == -1);
		int yt = h - 50;
		Iconos.pintar(g, Tema.oscuro() ? "luna" : "sol", 26, yt + 8, 18, MEDIO);
		g.setFont(Tema.f(13.8f));
		g.setColor(MEDIO);
		g.drawString("Modo oscuro", 56, yt + 22);
		g.dispose();
	}

	private void pintarItem(Graphics2D g, Item it, int y, boolean hov) {
		boolean sel = it.clave.equals(seleccion);
		int w = getWidth();
		if (hov && !sel) {
			g.setColor(new Color(255, 255, 255, 13));
			g.fill(new RoundRectangle2D.Double(12, y, w - 24, ALTO_ITEM, 12, 12));
		}
		Iconos.pintar(g, it.icono, 26, y + 10, 18, sel || hov ? CLARO : MEDIO);
		g.setFont(sel ? Tema.fs(13.8f) : Tema.f(13.8f));
		g.setColor(sel || hov ? CLARO : MEDIO);
		FontMetrics fm = g.getFontMetrics();
		g.drawString(it.texto, 56, y + (ALTO_ITEM - fm.getHeight()) / 2 + fm.getAscent());
		Insignia ins = insignias.apply(it.clave);
		if (ins != null && ins.n() > 0) {
			String s = Integer.toString(ins.n());
			g.setFont(Tema.titular(14f));
			fm = g.getFontMetrics();
			g.setColor(switch (ins.tono()) {
				case PELIGRO -> Tema.OSCURO.peligro;
				case AVISO -> Tema.OSCURO.aviso;
				default -> CLARO;
			});
			g.drawString(s, w - 28 - fm.stringWidth(s), y + (ALTO_ITEM - fm.getHeight()) / 2 + fm.getAscent() + 2);
		}
	}
}
