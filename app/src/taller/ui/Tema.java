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
				peligro, peligroSuave, info, infoSuave, neutro, neutroSuave, violeta, violetaSuave, senal, senalHover, senalSuave, senalTexto, velo, sombra;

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
			senal = acento;
			senalHover = oscuro ? acentoHover : new Color(0x1F6B4E);
			senalSuave = acentoSuave;
			senalTexto = acentoTexto;
			velo = oscuro ? new Color(4, 7, 6, 175) : new Color(23, 32, 29, 110);
			sombra = oscuro ? new Color(0, 0, 0, 90) : new Color(23, 32, 29, 20);
		}
	}

	/** Paleta clara: verde de competición sobre grises de hormigón y aluminio. El color solo señala lo importante. */
	public static final Paleta CLARO = new Paleta(false,
			0xEEF0EE, 0x14342A, 0xFFFFFF, 0xF1F3F1, 0xF6F7F6, 0xE0E4E1, 0xB7C0BB, 0x17201D, 0x4A5651, 0x67736D,
			0x17573F, 0x0F4230, 0xFFFFFF, 0xE1ECE6,
			0x17573F, 0xE1ECE6, 0x8F5410, 0xF6EBDB, 0xAE2F2A, 0xF8E6E4, 0x4A5651, 0xE9ECEA, 0x67736D, 0xE9ECEA,
			0x4A5651, 0xE9ECEA);

	/** Paleta oscura: grafito con un punto de verde. */
	public static final Paleta OSCURO = new Paleta(true,
			0x0F1412, 0x0B100E, 0x1A211E, 0x252E2A, 0x161D1A, 0x2B3531, 0x46534D, 0xEEF2EF, 0xB2BDB7, 0x8A9790,
			0x9CCDB5, 0xB5DEC9, 0x10231B, 0x22392F,
			0x9CCDB5, 0x22392F, 0xE0AE6A, 0x35291A, 0xF08C84, 0x3A211F, 0xB2BDB7, 0x2B3531, 0x8A9790, 0x2B3531,
			0xB2BDB7, 0x2B3531);

	/** Colores de las escenas del taller (nave, carretera y ficha del vehículo). */
	public static Color escena() {
		return actual.oscuro ? new Color(0x1A211E) : new Color(0xDDE2DF);
	}

	public static Color puerta() {
		return actual.oscuro ? new Color(0x232C28) : new Color(0xE9ECEA);
	}

	public static Color lama() {
		return actual.oscuro ? new Color(0x1C2420) : new Color(0xDBE0DD);
	}

	public static Color suelo() {
		return actual.oscuro ? new Color(0x2E3934) : new Color(0xC6CDC9);
	}

	private static Paleta actual = CLARO;
	private static final String FAMILIA;
	private static final String FAMILIA_SEMI;
	/** Bahnschrift es la DIN 1451 de las señales de tráfico; viene con Windows 10 y 11. */
	private static final String FAMILIA_TITULAR;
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
		FAMILIA_TITULAR = fam.contains("Bahnschrift") ? "Bahnschrift" : null;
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
		UIManager.put("ToolTip.background", p.oscuro ? new Color(0x35413B) : new Color(0x17201D));
		UIManager.put("ToolTip.foreground", new Color(0xF4F6F4));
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

	/** Rótulos, cifras y matrículas. */
	public static Font titular(float size) {
		return FAMILIA_TITULAR != null ? fuente(FAMILIA_TITULAR, Font.PLAIN, size) : fs(size);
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
		ACENTO, EXITO, AVISO, PELIGRO, INFO, NEUTRO, VIOLETA, SENAL;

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
				case SENAL -> p.senal;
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
				case SENAL -> p.senalSuave;
			};
		}
	}
}
