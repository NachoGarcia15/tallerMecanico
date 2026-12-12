package taller.ui;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.LinearGradientPaint;
import java.awt.Shape;
import java.awt.geom.AffineTransform;
import java.awt.geom.Area;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

/**
 * Logotipo de Rodaje: la silueta de un coupé en marcha sobre una baldosa verde de competición. Toda la geometría se define
 * una vez (en un cuadrado de 100 unidades) y se usa en la ventana, el icono, la animación de entrada y la factura.
 */
public final class Logo {

	public static final String NOMBRE = "Rodaje";
	public static final String LEMA = "Gestión de taller";

	public static final Color NOCHE = new Color(0x0F2A21);
	public static final Color MARINO = new Color(0x245B47);
	public static final Color BALDOSA = new Color(0x17573F);
	public static final Color HIELO = new Color(0xF4F6F4);
	public static final Color ACERO = new Color(0xC2CBC6);
	public static final Color CRISTAL = new Color(0x33473F);
	public static final Color INDIGO = new Color(0x4E8A70);
	public static final Color CIAN = new Color(0xCFE6DA);
	public static final Color NEUMATICO = new Color(0x111815);

	private Logo() {
	}

	/** Piezas del logotipo ya colocadas en pantalla. */
	public record Piezas(Shape baldosa, Shape cuerpo, Shape ventanas, Shape franja, Shape faro, Shape[] ruedas,
			Shape[] llantas, Shape[] bujes, Shape carretera, Shape[] estelas, double[][] centrosRuedas, double escala) {
	}

	/** Forma de color plano (para el PDF). */
	public record Figura(Shape forma, Color color) {
	}

	// ------------------------------------------------------------------ geometría (unidades de 0 a 100)

	static Path2D cuerpoBase() {
		Path2D p = new Path2D.Double();
		p.moveTo(10, 62);
		p.lineTo(9.5, 57.5);
		p.curveTo(9.5, 54.5, 11, 52.5, 14.5, 51.8);
		p.lineTo(24, 50.2);
		p.curveTo(31, 43, 39, 38.2, 50, 37.2);
		p.curveTo(58, 36.6, 64, 38, 69, 41.6);
		p.curveTo(72, 43.6, 74.5, 45.4, 77.5, 46.6);
		p.lineTo(86.5, 49);
		p.curveTo(89.8, 49.8, 91, 52, 91, 55);
		p.lineTo(91, 58.5);
		p.curveTo(91, 60.8, 89.6, 62, 87, 62);
		p.lineTo(81.2, 62);
		arco(p, 71.5, 62, 9.7);
		p.lineTo(37.7, 62);
		arco(p, 28, 62, 9.7);
		p.lineTo(10, 62);
		p.closePath();
		return p;
	}

	/** Paso de rueda: semicírculo por arriba, de derecha a izquierda. */
	private static void arco(Path2D p, double cx, double cy, double r) {
		double k = 0.5523 * r;
		p.curveTo(cx + r, cy - k, cx + k, cy - r, cx, cy - r);
		p.curveTo(cx - k, cy - r, cx - r, cy - k, cx - r, cy);
	}

	static Area ventanasBase() {
		Path2D v = new Path2D.Double();
		v.moveTo(28, 50);
		v.curveTo(33.5, 44.2, 40.5, 40.5, 49, 39.8);
		v.curveTo(56, 39.3, 61.5, 40.2, 66, 43.2);
		v.curveTo(68, 44.5, 69.5, 45.6, 70.8, 46.8);
		v.closePath();
		Area a = new Area(v);
		a.subtract(new Area(new Rectangle2D.Double(50.6, 30, 2.0, 25)));
		return a;
	}

	static Area franjaBase() {
		Path2D f = new Path2D.Double();
		f.moveTo(12, 55.4);
		f.lineTo(89, 52.2);
		f.lineTo(89, 53.2);
		f.lineTo(12, 56.4);
		f.closePath();
		Area a = new Area(f);
		a.intersect(new Area(cuerpoBase()));
		return a;
	}

	/** Coloca el coche dentro de la baldosa: algo más pequeño y centrado. */
	private static AffineTransform ajusteCoche() {
		AffineTransform a = new AffineTransform();
		a.translate(50, 49);
		a.scale(0.94, 0.94);
		a.translate(-50.3, -53.6);
		return a;
	}

	/** Piezas del logotipo colocadas en x, y con lado size. */
	public static Piezas piezas(double x, double y, double size) {
		AffineTransform t = new AffineTransform();
		t.translate(x, y);
		t.scale(size / 100.0, size / 100.0);
		t.concatenate(ajusteCoche());
		double e = size / 100.0 * 0.94;
		Shape baldosa = new RoundRectangle2D.Double(x, y, size, size, size * 0.46, size * 0.46);
		Shape cuerpo = t.createTransformedShape(cuerpoBase());
		Shape ventanas = t.createTransformedShape(ventanasBase());
		Shape franja = t.createTransformedShape(franjaBase());
		Shape faro = t.createTransformedShape(new RoundRectangle2D.Double(85.4, 50.4, 4.4, 2.0, 2.0, 2.0));
		double[][] centros = { { 28, 62 }, { 71.5, 62 } };
		Shape[] ruedas = new Shape[2], llantas = new Shape[2], bujes = new Shape[2];
		double[][] cs = new double[2][];
		for (int i = 0; i < 2; i++) {
			double cx = centros[i][0], cy = centros[i][1];
			ruedas[i] = t.createTransformedShape(new Ellipse2D.Double(cx - 8, cy - 8, 16, 16));
			llantas[i] = t.createTransformedShape(new Ellipse2D.Double(cx - 5.2, cy - 5.2, 10.4, 10.4));
			bujes[i] = t.createTransformedShape(new Ellipse2D.Double(cx - 1.8, cy - 1.8, 3.6, 3.6));
			double[] p = { cx, cy };
			t.transform(p, 0, p, 0, 1);
			cs[i] = p;
		}
		Shape carretera = t.createTransformedShape(new RoundRectangle2D.Double(4, 70.3, 92, 1.4, 1.4, 1.4));
		Shape[] estelas = {
				t.createTransformedShape(new RoundRectangle2D.Double(1, 46.2, 6.5, 1.3, 1.3, 1.3)),
				t.createTransformedShape(new RoundRectangle2D.Double(-2, 52.2, 9, 1.3, 1.3, 1.3)),
				t.createTransformedShape(new RoundRectangle2D.Double(2, 58.2, 5, 1.3, 1.3, 1.3)) };
		return new Piezas(baldosa, cuerpo, ventanas, franja, faro, ruedas, llantas, bujes, carretera, estelas, cs, e);
	}

	// ------------------------------------------------------------------ pintado

	/** Logotipo completo (baldosa y coche) en x, y con lado size. */
	public static void pintar(Graphics2D g0, double x, double y, double size) {
		Graphics2D g = (Graphics2D) g0.create();
		Tema.hints(g);
		Piezas p = piezas(x, y, size);
		baldosa(g, p, x, y, size);
		coche(g, p, size >= 40, -Math.PI / 2, 1f, size >= 20);
		g.dispose();
	}

	/** Baldosa verde con un brillo diagonal y un filo de luz. */
	public static void baldosa(Graphics2D g0, Piezas p, double x, double y, double size) {
		Graphics2D g = (Graphics2D) g0.create();
		g.setPaint(new GradientPaint((float) x, (float) y, MARINO, (float) (x + size), (float) (y + size), NOCHE));
		g.fill(p.baldosa());
		g.clip(p.baldosa());
		g.setPaint(new GradientPaint((float) x, (float) y, new Color(255, 255, 255, 34), (float) (x + size * 0.55),
				(float) (y + size * 0.55), new Color(255, 255, 255, 0)));
		g.fill(p.baldosa());
		// halo frío detrás del coche
		Rectangle2D cb = p.cuerpo().getBounds2D();
		float rad = (float) (size * 0.48);
		g.setPaint(new java.awt.RadialGradientPaint((float) cb.getCenterX(), (float) (cb.getCenterY() + size * 0.04), rad,
				new float[] { 0f, 1f }, new Color[] { new Color(190, 225, 208, 46), new Color(190, 225, 208, 0) }));
		g.fill(p.baldosa());
		if (size >= 24) {
			g.setColor(new Color(255, 255, 255, 30));
			g.setStroke(new BasicStroke((float) Math.max(0.8, size / 64)));
			double i = size / 128;
			g.draw(new RoundRectangle2D.Double(x + i, y + i, size - 2 * i, size - 2 * i, size * 0.44, size * 0.44));
		}
		g.dispose();
	}

	/**
	 * Dibuja el coche. giro: ángulo de los radios de las llantas; alfa: opacidad; estelas: carretera y líneas de
	 * velocidad.
	 */
	public static void coche(Graphics2D g0, Piezas p, boolean radios, double giro, float alfa, boolean estelas) {
		Graphics2D g = (Graphics2D) g0.create();
		Tema.hints(g);
		g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Math.max(0f, Math.min(1f, alfa))));
		if (estelas) {
			carretera(g, p, 1);
		}
		Rectangle2D b = p.cuerpo().getBounds2D();
		g.setPaint(new GradientPaint(0, (float) b.getMinY(), HIELO, 0, (float) b.getMaxY(), ACERO));
		g.fill(p.cuerpo());
		Rectangle2D v = p.ventanas().getBounds2D();
		g.setPaint(new GradientPaint((float) v.getMinX(), (float) v.getMinY(), new Color(0x5C7C6F), (float) v.getMaxX(),
				(float) v.getMaxY(), new Color(0x1B2A24)));
		g.fill(p.ventanas());
		Graphics2D gv = (Graphics2D) g.create();
		gv.clip(p.ventanas());
		gv.setColor(new Color(255, 255, 255, 50));
		Path2D reflejo = new Path2D.Double();
		reflejo.moveTo(v.getMinX() + v.getWidth() * 0.26, v.getMaxY());
		reflejo.lineTo(v.getMinX() + v.getWidth() * 0.50, v.getMinY());
		reflejo.lineTo(v.getMinX() + v.getWidth() * 0.60, v.getMinY());
		reflejo.lineTo(v.getMinX() + v.getWidth() * 0.36, v.getMaxY());
		reflejo.closePath();
		gv.fill(reflejo);
		gv.dispose();
		g.setPaint(new GradientPaint((float) b.getMinX(), 0, alfa(INDIGO, 90), (float) b.getMaxX(), 0, INDIGO));
		g.fill(p.franja());
		g.setColor(CIAN);
		g.fill(p.faro());
		ruedas(g, p, radios, giro);
		g.dispose();
	}

	/** Carretera y líneas de velocidad; avance (0–1) recorre la carretera de izquierda a derecha. */
	public static void carretera(Graphics2D g0, Piezas p, double avance) {
		if (avance <= 0) {
			return;
		}
		Graphics2D g = (Graphics2D) g0.create();
		Rectangle2D rc = p.carretera().getBounds2D();
		g.clip(new Rectangle2D.Double(rc.getMinX() - 50 * p.escala(), rc.getMinY() - 60 * p.escala(),
				rc.getWidth() * avance + 50 * p.escala(), 80 * p.escala()));
		g.setPaint(new LinearGradientPaint((float) rc.getMinX(), 0f, (float) rc.getMaxX(), 0.0001f,
				new float[] { 0f, 0.55f, 1f }, new Color[] { alfa(CIAN, 0), alfa(CIAN, 210), alfa(INDIGO, 110) }));
		g.fill(p.carretera());
		for (Shape s : p.estelas()) {
			Rectangle2D r = s.getBounds2D();
			g.setPaint(new GradientPaint((float) r.getMinX(), 0, alfa(CIAN, 0), (float) r.getMaxX(), 0, alfa(CIAN, 180)));
			g.fill(s);
		}
		g.dispose();
	}

	/** Neumáticos, llantas (con radios si caben) y bujes. */
	public static void ruedas(Graphics2D g, Piezas p, boolean radios, double giro) {
		for (int i = 0; i < 2; i++) {
			g.setColor(NEUMATICO);
			g.fill(p.ruedas()[i]);
			Rectangle2D lb = p.llantas()[i].getBounds2D();
			g.setPaint(new GradientPaint(0, (float) lb.getMinY(), HIELO, 0, (float) lb.getMaxY(), ACERO));
			g.fill(p.llantas()[i]);
			if (radios) {
				double cx = p.centrosRuedas()[i][0], cy = p.centrosRuedas()[i][1];
				double e = p.escala();
				g.setColor(NEUMATICO);
				g.setStroke(new BasicStroke((float) Math.max(0.5, 0.75 * e), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
				for (int k = 0; k < 5; k++) {
					double a = giro + k * Math.PI * 2 / 5;
					g.draw(new Line2D.Double(cx + Math.cos(a) * 1.6 * e, cy + Math.sin(a) * 1.6 * e,
							cx + Math.cos(a) * 4.9 * e, cy + Math.sin(a) * 4.9 * e));
				}
			}
			g.setColor(NEUMATICO);
			g.fill(p.bujes()[i]);
		}
	}

	private static Color alfa(Color c, int a) {
		return new Color(c.getRed(), c.getGreen(), c.getBlue(), Math.max(0, Math.min(255, a)));
	}

	/** Versión de colores planos (documentos PDF). */
	public static List<Figura> figuras(double x, double y, double size) {
		Piezas p = piezas(x, y, size);
		List<Figura> r = new ArrayList<>();
		r.add(new Figura(p.baldosa(), BALDOSA));
		r.add(new Figura(p.carretera(), new Color(0x8DB3A1)));
		for (Shape s : p.estelas()) {
			r.add(new Figura(s, new Color(0x6E9785)));
		}
		r.add(new Figura(p.cuerpo(), HIELO));
		r.add(new Figura(p.ventanas(), CRISTAL));
		r.add(new Figura(p.franja(), INDIGO));
		r.add(new Figura(p.faro(), CIAN));
		for (int i = 0; i < 2; i++) {
			r.add(new Figura(p.ruedas()[i], NEUMATICO));
			r.add(new Figura(p.llantas()[i], ACERO));
			r.add(new Figura(p.bujes()[i], NEUMATICO));
		}
		return r;
	}

	public static BufferedImage imagen(int size) {
		BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = img.createGraphics();
		pintar(g, 0, 0, size);
		g.dispose();
		return img;
	}
}
