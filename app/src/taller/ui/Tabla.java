package taller.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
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
import java.util.function.Consumer;
import java.util.function.Function;

import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableColumn;

/** Tabla limpia: cabecera discreta, filas con hover y celdas tipadas (texto doble, insignias, importes, barras). */
public class Tabla<T> extends JPanel {

	public enum Tipo {
		TEXTO, DOBLE, CHIP, MONEDA, NUMERO, BARRA, AVATAR, ICONO_TEXTO
	}

	/** Valor de una celda BARRA. */
	public record Barra(double fraccion, String etiqueta, Tema.Tono tono) {
	}

	/** Valor de una celda AVATAR: iniciales (o "@icono"), texto principal y secundario. */
	public record Avatar(String marca, String principal, String secundario) {
	}

	private record Col<T>(String titulo, int ancho, Tipo tipo, Function<T, Object> valor) {
	}

	private final List<Col<T>> cols = new ArrayList<>();
	private List<T> filas = new ArrayList<>();
	private Consumer<T> alClic;
	private int hover = -1;
	private final JTable tabla;
	private final Modelo modelo = new Modelo();
	private String vacioTitulo = "Sin resultados", vacioTexto = "No hay nada que mostrar.";
	private final JPanel contenedor;

	public Tabla() {
		super(new BorderLayout());
		setOpaque(false);
		tabla = new JTable(modelo) {
			@Override
			public boolean isCellEditable(int r, int c) {
				return false;
			}

			@Override
			public Color getBackground() {
				return new Color(0, 0, 0, 0);
			}
		};
		tabla.setOpaque(false);
		tabla.setShowGrid(false);
		tabla.setIntercellSpacing(new Dimension(0, 0));
		tabla.setRowSelectionAllowed(false);
		tabla.setFocusable(false);
		tabla.setFillsViewportHeight(false);
		tabla.setAutoResizeMode(JTable.AUTO_RESIZE_SUBSEQUENT_COLUMNS);
		tabla.setDefaultRenderer(Object.class, new Celda());
		JTableHeader cab = tabla.getTableHeader();
		cab.setReorderingAllowed(false);
		cab.setResizingAllowed(false);
		cab.setOpaque(false);
		cab.setDefaultRenderer(new CeldaCabecera());
		cab.setPreferredSize(new Dimension(10, 40));
		MouseAdapter ma = new MouseAdapter() {
			@Override
			public void mouseMoved(MouseEvent e) {
				int r = tabla.rowAtPoint(e.getPoint());
				if (r != hover) {
					hover = r;
					tabla.repaint();
				}
			}

			@Override
			public void mouseExited(MouseEvent e) {
				hover = -1;
				tabla.repaint();
			}

			@Override
			public void mouseClicked(MouseEvent e) {
				int r = tabla.rowAtPoint(e.getPoint());
				if (r >= 0 && alClic != null && SwingUtilities.isLeftMouseButton(e)) {
					alClic.accept(filas.get(r));
				}
			}
		};
		tabla.addMouseListener(ma);
		tabla.addMouseMotionListener(ma);
		contenedor = UI.panel(new BorderLayout());
		contenedor.add(cab, BorderLayout.NORTH);
		contenedor.add(tabla, BorderLayout.CENTER);
		add(contenedor);
	}

	public Tabla<T> col(String titulo, int ancho, Tipo tipo, Function<T, Object> valor) {
		cols.add(new Col<>(titulo, ancho, tipo, valor));
		modelo.fireTableStructureChanged();
		ajustarColumnas();
		return this;
	}

	public Tabla<T> alClic(Consumer<T> c) {
		this.alClic = c;
		tabla.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		return this;
	}

	public Tabla<T> vacio(String titulo, String texto) {
		this.vacioTitulo = titulo;
		this.vacioTexto = texto;
		return this;
	}

	public Tabla<T> datos(List<T> f) {
		this.filas = new ArrayList<>(f);
		modelo.fireTableDataChanged();
		boolean alta = cols.stream().anyMatch(c -> c.tipo == Tipo.DOBLE || c.tipo == Tipo.AVATAR);
		tabla.setRowHeight(alta ? 58 : 46);
		removeAll();
		if (filas.isEmpty()) {
			add(new EstadoVacio("buscar", vacioTitulo, vacioTexto));
		} else {
			add(contenedor);
		}
		ajustarColumnas();
		revalidate();
		repaint();
		return this;
	}

	public List<T> filas() {
		return filas;
	}

	private void ajustarColumnas() {
		for (int i = 0; i < cols.size() && i < tabla.getColumnModel().getColumnCount(); i++) {
			TableColumn tc = tabla.getColumnModel().getColumn(i);
			int w = cols.get(i).ancho;
			if (w > 0) {
				tc.setMinWidth(w);
				tc.setPreferredWidth(w);
				tc.setMaxWidth(w);
			} else {
				tc.setMinWidth(90);
				tc.setPreferredWidth(220);
				tc.setMaxWidth(Integer.MAX_VALUE);
			}
		}
	}

	private boolean alineaDerecha(int c) {
		Tipo t = cols.get(c).tipo;
		return t == Tipo.MONEDA || t == Tipo.NUMERO;
	}

	private final class Modelo extends AbstractTableModel {
		@Override
		public int getRowCount() {
			return filas.size();
		}

		@Override
		public int getColumnCount() {
			return cols.size();
		}

		@Override
		public String getColumnName(int c) {
			return cols.get(c).titulo;
		}

		@Override
		public Object getValueAt(int r, int c) {
			return cols.get(c).valor.apply(filas.get(r));
		}
	}

	private final class CeldaCabecera extends JComponent implements TableCellRenderer {
		private int col;

		@Override
		public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
			this.col = c;
			return this;
		}

		@Override
		protected void paintComponent(Graphics g0) {
			Graphics2D g = Tema.g2(g0);
			Tema.Paleta p = Tema.p();
			g.setColor(p.borde);
			g.draw(new Line2D.Double(0, getHeight() - 0.5, getWidth(), getHeight() - 0.5));
			g.setFont(Tema.fs(11f));
			g.setColor(p.textoTer);
			FontMetrics fm = g.getFontMetrics();
			String s = cols.get(col).titulo.toUpperCase();
			int pad = col == 0 ? 22 : 12;
			int x = alineaDerecha(col) ? getWidth() - fm.stringWidth(s) - (col == cols.size() - 1 ? 22 : 12) : pad;
			g.drawString(s, x, (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
			g.dispose();
		}
	}

	private final class Celda extends JComponent implements TableCellRenderer {
		private Object valor;
		private int fila, col;

		@Override
		public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
			this.valor = v;
			this.fila = r;
			this.col = c;
			return this;
		}

		@Override
		protected void paintComponent(Graphics g0) {
			Graphics2D g = Tema.g2(g0);
			Tema.Paleta p = Tema.p();
			int w = getWidth(), h = getHeight();
			if (fila == hover && alClic != null) {
				g.setColor(p.superficieHover);
				g.fillRect(0, 0, w, h);
			}
			if (fila < filas.size() - 1) {
				g.setColor(Tema.alfa(p.borde, 170));
				g.draw(new Line2D.Double(col == 0 ? 20 : 0, h - 0.5, col == cols.size() - 1 ? w - 20 : w, h - 0.5));
			}
			int padL = col == 0 ? 22 : 12;
			int padR = col == cols.size() - 1 ? 22 : 12;
			double cy = h / 2.0;
			Tipo tipo = cols.get(col).tipo;
			g.clipRect(0, 0, w - 4, h);
			switch (tipo) {
				case CHIP -> {
					if (valor instanceof Chip.Spec s) {
						Chip.pintar(g, s, padL, cy, true);
					}
				}
				case DOBLE -> {
					String[] v = valor instanceof String[] a ? a : new String[] { String.valueOf(valor), "" };
					texto(g, v[0], Tema.fs(13.5f), p.texto, padL, cy - 9, w - padL - padR);
					texto(g, v.length > 1 ? v[1] : "", Tema.f(12.3f), p.textoSec, padL, cy + 10, w - padL - padR);
				}
				case AVATAR -> {
					Avatar a = (Avatar) valor;
					pintarAvatar(g, a.marca(), padL, cy - 17, 34);
					int x = padL + 46;
					texto(g, a.principal(), Tema.fs(13.5f), p.texto, x, cy - 9, w - x - padR);
					texto(g, a.secundario(), Tema.f(12.3f), p.textoSec, x, cy + 10, w - x - padR);
				}
				case MONEDA, NUMERO -> {
					String s = valor == null ? "—" : valor instanceof Double d ? taller.modelo.Fmt.eur(d) : valor.toString();
					g.setFont(tipo == Tipo.MONEDA ? Tema.fs(13.5f) : Tema.f(13.5f));
					FontMetrics fm = g.getFontMetrics();
					g.setColor(p.texto);
					g.drawString(s, w - padR - fm.stringWidth(s), (float) (cy - fm.getHeight() / 2.0 + fm.getAscent()));
				}
				case BARRA -> {
					if (valor instanceof Barra b) {
						double bw = Math.min(110, w - padL - padR - 50);
						g.setColor(p.oscuro ? p.superficieHover : Tema.mezcla(p.fondo, p.borde, 0.6));
						g.fill(new RoundRectangle2D.Double(padL, cy - 3, bw, 6, 6, 6));
						g.setColor(b.tono().fuerte());
						g.fill(new RoundRectangle2D.Double(padL, cy - 3, Math.max(6, bw * Math.min(1, b.fraccion())), 6, 6, 6));
						texto(g, b.etiqueta(), Tema.fs(12.8f), p.texto, (int) (padL + bw + 10), cy, w);
					}
				}
				case ICONO_TEXTO -> {
					String[] v = (String[]) valor;
					Iconos.pintar(g, v[0], padL, cy - 9, 18, p.textoSec);
					texto(g, v[1], Tema.f(13.5f), p.texto, padL + 26, cy, w - padL - padR - 26);
				}
				default -> texto(g, valor == null ? "—" : valor.toString(), Tema.f(13.5f), p.texto, padL, cy,
						w - padL - padR);
			}
			g.dispose();
		}

		private void texto(Graphics2D g, String s, java.awt.Font f, Color c, int x, double cy, int max) {
			if (s == null) {
				return;
			}
			g.setFont(f);
			g.setColor(c);
			FontMetrics fm = g.getFontMetrics();
			String t = recortar(s, fm, max);
			g.drawString(t, x, (float) (cy - fm.getHeight() / 2.0 + fm.getAscent()));
		}
	}

	public static String recortar(String s, FontMetrics fm, int max) {
		if (fm.stringWidth(s) <= max) {
			return s;
		}
		String e = "…";
		int n = s.length();
		while (n > 0 && fm.stringWidth(s.substring(0, n) + e) > max) {
			n--;
		}
		return s.substring(0, n) + e;
	}

	/** Colores fríos para las iniciales de los avatares. */
	private static final Color[][] AVATARES = {
			{ new Color(0xE3EAFD), new Color(0x2F4FB8) }, { new Color(0xDDF1F7), new Color(0x0B6F8A) },
			{ new Color(0xE0F3EC), new Color(0x13704F) }, { new Color(0xECE8FC), new Color(0x5B3FC4) },
			{ new Color(0xE5EBF3), new Color(0x3E4C63) }, { new Color(0xDCEFFD), new Color(0x075F9E) },
			{ new Color(0xE6E9FB), new Color(0x3A3F9E) } };

	/** Círculo con iniciales (o un icono si marca empieza por '@'). */
	public static void pintarAvatar(Graphics2D g, String marca, double x, double y, double d) {
		if (marca == null) {
			marca = "?";
		}
		Tema.Paleta p = Tema.p();
		if (marca.startsWith("@")) {
			g.setColor(p.oscuro ? p.superficieHover : Tema.mezcla(p.fondo, p.borde, 0.3));
			g.fill(new RoundRectangle2D.Double(x, y, d, d, d * 0.36, d * 0.36));
			Iconos.pintar(g, marca.substring(1), x + d * 0.22, y + d * 0.22, d * 0.56, p.textoSec);
			return;
		}
		Color[] c = AVATARES[Math.abs(marca.hashCode()) % AVATARES.length];
		Color bg = p.oscuro ? Tema.mezcla(c[1], p.superficie, 0.72) : c[0];
		Color fg = p.oscuro ? Tema.mezcla(c[0], Color.WHITE, 0.2) : c[1];
		g.setColor(bg);
		g.fill(new Ellipse2D.Double(x, y, d, d));
		g.setColor(fg);
		g.setFont(Tema.fs((float) (d * 0.38)));
		FontMetrics fm = g.getFontMetrics();
		g.drawString(marca, (float) (x + (d - fm.stringWidth(marca)) / 2),
				(float) (y + (d - fm.getHeight()) / 2 + fm.getAscent()));
	}
}
