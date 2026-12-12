package taller.ui;

import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Line2D;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

import javax.swing.JComponent;

/** Barra lateral de navegación con indicador de sección que se desliza y contadores. */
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
				y += k == 0 ? 26 : 40;
			}
			if (k < i) {
				y += ALTO_ITEM + 2;
			}
		}
		return y;
	}

	private int yAjustes() {
		return getHeight() - 106;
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

	@Override
	protected void paintComponent(Graphics g0) {
		Graphics2D g = Tema.g2(g0);
		Tema.Paleta p = Tema.p();
		int w = getWidth(), h = getHeight();
		g.setColor(p.lateral);
		g.fillRect(0, 0, w, h);
		g.setColor(p.borde);
		g.draw(new Line2D.Double(w - 0.5, 0, w - 0.5, h));

		Logo.pintar(g, 20, 24, 36);
		g.setFont(Tema.fs(18f));
		g.setColor(p.texto);
		g.drawString(Logo.NOMBRE, 66, 41);
		g.setFont(Tema.f(12f));
		g.setColor(p.textoTer);
		g.drawString("Gestión de taller mecánico", 66, 57);

		// indicador de selección
		double ys = ySel.get();
		if (ys >= 0) {
			g.setColor(p.oscuro ? p.superficieHover : p.superficie);
			if (!p.oscuro) {
				g.setColor(Tema.alfa(java.awt.Color.BLACK, 12));
				g.fill(new RoundRectangle2D.Double(12, ys + 1.5, w - 24, ALTO_ITEM, 11, 11));
				g.setColor(p.superficie);
			}
			g.fill(new RoundRectangle2D.Double(12, ys, w - 24, ALTO_ITEM, 11, 11));
			if (!p.oscuro) {
				g.setColor(p.borde);
				g.draw(new RoundRectangle2D.Double(12.5, ys + 0.5, w - 25, ALTO_ITEM - 1, 11, 11));
			}
			g.setColor(p.acento);
			g.fill(new RoundRectangle2D.Double(12, ys + 10, 3, ALTO_ITEM - 20, 3, 3));
		}

		String grupo = null;
		for (int i = 0; i < items.size(); i++) {
			Item it = items.get(i);
			int y = yItem(i);
			if (!it.grupo.equals(grupo)) {
				grupo = it.grupo;
				g.setFont(Tema.fs(10.8f).deriveFont(java.util.Map.of(java.awt.font.TextAttribute.TRACKING, 0.08)));
				g.setColor(p.textoTer);
				g.drawString(grupo.toUpperCase(), 24, y - 10);
			}
			pintarItem(g, it, y, i == hover);
		}
		int ya = yAjustes();
		g.setColor(p.borde);
		g.draw(new Line2D.Double(20, ya - 12, w - 20, ya - 12));
		pintarItem(g, ajustes, ya, hover == -1);

		// fila del tema
		int yt = h - 50;
		Iconos.pintar(g, Tema.oscuro() ? "luna" : "sol", 26, yt + 8, 18, p.textoSec);
		g.setFont(Tema.f(13.3f));
		g.setColor(p.textoSec);
		g.drawString("Modo oscuro", 54, yt + 22);
		g.dispose();
	}

	private void pintarItem(Graphics2D g, Item it, int y, boolean hov) {
		Tema.Paleta p = Tema.p();
		boolean sel = it.clave.equals(seleccion);
		int w = getWidth();
		if (hov && !sel) {
			g.setColor(Tema.alfa(p.texto, p.oscuro ? 14 : 9));
			g.fill(new RoundRectangle2D.Double(12, y, w - 24, ALTO_ITEM, 11, 11));
		}
		Iconos.pintar(g, it.icono, 26, y + 10, 18, sel ? p.acento : (hov ? p.texto : p.textoSec));
		g.setFont(sel ? Tema.fs(13.5f) : Tema.f(13.5f));
		g.setColor(sel || hov ? p.texto : p.textoSec);
		FontMetrics fm = g.getFontMetrics();
		g.drawString(it.texto, 54, y + (ALTO_ITEM - fm.getHeight()) / 2 + fm.getAscent());
		Insignia ins = insignias.apply(it.clave);
		if (ins != null && ins.n() > 0) {
			String s = Integer.toString(ins.n());
			g.setFont(Tema.fs(11f));
			FontMetrics f2 = g.getFontMetrics();
			int bw = Math.max(20, f2.stringWidth(s) + 12);
			double bx = w - 24 - bw;
			g.setColor(ins.tono().suave());
			g.fill(new RoundRectangle2D.Double(bx, y + 9, bw, 20, 20, 20));
			g.setColor(ins.tono().fuerte());
			g.drawString(s, (float) (bx + (bw - f2.stringWidth(s)) / 2.0),
					(float) (y + 9 + (20 - f2.getHeight()) / 2.0 + f2.getAscent()));
		}
	}
}
