package taller.ui;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.RenderingHints;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;

/** Identidad visual de la app: paletas clara/oscura, tipografía y utilidades de dibujo. */
public final class Tema {

	public static final class Paleta {
		public final boolean oscuro;
		public final Color fondo, lateral, superficie, superficieHover, superficieAlt, borde, bordeFuerte, texto,
				textoSec, textoTer, acento, acentoHover, acentoTexto, acentoSuave, exito, exitoSuave, aviso, avisoSuave,
				peligro, peligroSuave, info, infoSuave, neutro, neutroSuave, violeta, violetaSuave, velo, sombra;

		Paleta(boolean oscuro, int... c) {
			this.oscuro = oscuro;
			int k = 0;
			fondo = new Color(c[k++]);
			lateral = new Color(c[k++]);
			superficie = new Color(c[k++]);
			superficieHover = new Color(c[k++]);
			superficieAlt = new Color(c[k++]);
			borde = new Color(c[k++]);
			bordeFuerte = new Color(c[k++]);
			texto = new Color(c[k++]);
			textoSec = new Color(c[k++]);
			textoTer = new Color(c[k++]);
			acento = new Color(c[k++]);
			acentoHover = new Color(c[k++]);
			acentoTexto = new Color(c[k++]);
			acentoSuave = new Color(c[k++]);
			exito = new Color(c[k++]);
			exitoSuave = new Color(c[k++]);
			aviso = new Color(c[k++]);
			avisoSuave = new Color(c[k++]);
			peligro = new Color(c[k++]);
			peligroSuave = new Color(c[k++]);
			info = new Color(c[k++]);
			infoSuave = new Color(c[k++]);
			neutro = new Color(c[k++]);
			neutroSuave = new Color(c[k++]);
			violeta = new Color(c[k++]);
			violetaSuave = new Color(c[k++]);
			velo = oscuro ? new Color(2, 5, 12, 160) : new Color(15, 23, 42, 90);
			sombra = oscuro ? new Color(0, 0, 0, 90) : new Color(16, 24, 40, 20);
		}
	}

	/** Paleta clara: grises pizarra fríos y un azul índigo para lo que debe destacar. */
	public static final Paleta CLARO = new Paleta(false,
			0xF2F4F7, 0xF8F9FB, 0xFFFFFF, 0xF3F5F8, 0xF8FAFC, 0xE3E7ED, 0xCBD2DC, 0x101828, 0x475467, 0x8A94A6,
			0x3157D5, 0x2748BD, 0xFFFFFF, 0xE9EEFC,
			0x12875B, 0xE3F4EC, 0xB7790B, 0xFDF3DC, 0xD13A3A, 0xFCEAEA, 0x0E8A9E, 0xE0F3F6, 0x5D6B80, 0xEDF0F4,
			0x6E4FD8, 0xEFEBFC);

	/** Paleta oscura: azul noche profundo con acentos fríos luminosos. */
	public static final Paleta OSCURO = new Paleta(true,
			0x0B0F15, 0x0E131A, 0x131923, 0x1A212D, 0x111720, 0x212935, 0x2E3846, 0xE6EBF2, 0x9AA5B5, 0x667386,
			0x7090FF, 0x8AA4FF, 0x08102B, 0x18213F,
			0x3DCF95, 0x0D2A20, 0xF2B544, 0x2D2310, 0xFF6B6B, 0x34171A, 0x2CC6D6, 0x0C2A30, 0x94A3B8, 0x1C232D,
			0xA48BFA, 0x221B3D);

	private static Paleta actual = CLARO;
	private static final String FAMILIA;
	private static final String FAMILIA_SEMI;
	private static final Map<String, Font> cache = new HashMap<>();

	static {
		List<String> fam = Arrays.asList(GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames());
		String base = "SansSerif";
		for (String f : new String[] { "Segoe UI", "Inter", "Helvetica Neue", "Arial" }) {
			if (fam.contains(f)) {
				base = f;
				break;
			}
		}
		FAMILIA = base;
		FAMILIA_SEMI = fam.contains(base + " Semibold") ? base + " Semibold" : null;
	}

	private Tema() {
	}

	public static Paleta p() {
		return actual;
	}

	public static boolean oscuro() {
		return actual.oscuro;
	}

	public static void setOscuro(boolean oscuro) {
		actual = oscuro ? OSCURO : CLARO;
		aplicarUIManager();
	}

	public static void aplicarUIManager() {
		Paleta p = actual;
		UIManager.put("ToolTip.background", p.oscuro ? new Color(0x263040) : new Color(0x101828));
		UIManager.put("ToolTip.foreground", new Color(0xF2F4F7));
		UIManager.put("ToolTip.border", new EmptyBorder(6, 9, 6, 9));
		UIManager.put("ToolTip.font", f(12f));
		UIManager.put("Panel.background", p.fondo);
		UIManager.put("Viewport.background", p.fondo);
		UIManager.put("ScrollPane.background", p.fondo);
		UIManager.put("PopupMenu.border", new EmptyBorder(0, 0, 0, 0));
		UIManager.put("ComboBox.selectionBackground", p.superficieHover);
		UIManager.put("ComboBox.selectionForeground", p.texto);
		UIManager.put("List.selectionBackground", p.superficieHover);
		UIManager.put("List.selectionForeground", p.texto);
		UIManager.put("OptionPane.background", p.superficie);
	}

	// ------------------------------------------------------------------ fuentes

	public static Font f(float size) {
		return fuente(FAMILIA, Font.PLAIN, size);
	}

	public static Font fs(float size) {
		return FAMILIA_SEMI != null ? fuente(FAMILIA_SEMI, Font.PLAIN, size) : fuente(FAMILIA, Font.BOLD, size);
	}

	public static Font fb(float size) {
		return fuente(FAMILIA, Font.BOLD, size);
	}

	public static Font mono(float size) {
		return fuente("Consolas", Font.PLAIN, size);
	}

	private static Font fuente(String familia, int estilo, float size) {
		String k = familia + estilo + size;
		return cache.computeIfAbsent(k, x -> new Font(familia, estilo, 1).deriveFont(size));
	}

	// ------------------------------------------------------------------ dibujo

	public static Graphics2D g2(Graphics g) {
		Graphics2D g2 = (Graphics2D) g.create();
		hints(g2);
		return g2;
	}

	public static void hints(Graphics2D g2) {
		g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
		g2.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
		g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
		g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
		g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
	}

	public static Color mezcla(Color a, Color b, double t) {
		t = Math.max(0, Math.min(1, t));
		return new Color((int) Math.round(a.getRed() + (b.getRed() - a.getRed()) * t),
				(int) Math.round(a.getGreen() + (b.getGreen() - a.getGreen()) * t),
				(int) Math.round(a.getBlue() + (b.getBlue() - a.getBlue()) * t),
				(int) Math.round(a.getAlpha() + (b.getAlpha() - a.getAlpha()) * t));
	}

	public static Color alfa(Color c, int a) {
		return new Color(c.getRed(), c.getGreen(), c.getBlue(), Math.max(0, Math.min(255, a)));
	}

	/** Tonos semánticos que se resuelven con la paleta activa al pintar. */
	public enum Tono {
		ACENTO, EXITO, AVISO, PELIGRO, INFO, NEUTRO, VIOLETA;

		public Color fuerte() {
			Paleta p = actual;
			return switch (this) {
				case ACENTO -> p.acento;
				case EXITO -> p.exito;
				case AVISO -> p.aviso;
				case PELIGRO -> p.peligro;
				case INFO -> p.info;
				case NEUTRO -> p.neutro;
				case VIOLETA -> p.violeta;
			};
		}

		public Color suave() {
			Paleta p = actual;
			return switch (this) {
				case ACENTO -> p.acentoSuave;
				case EXITO -> p.exitoSuave;
				case AVISO -> p.avisoSuave;
				case PELIGRO -> p.peligroSuave;
				case INFO -> p.infoSuave;
				case NEUTRO -> p.neutroSuave;
				case VIOLETA -> p.violetaSuave;
			};
		}
	}
}
