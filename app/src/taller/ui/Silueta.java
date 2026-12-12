package taller.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.Shape;
import java.awt.geom.AffineTransform;
import java.awt.geom.Area;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;
import java.util.EnumMap;
import java.util.Map;

import tallermecanico.TipoVehiculo;

/**
 * Vehículos de perfil, de la misma familia que el coupé del logotipo. Se pintan macizos (en el taller), solo en
 * contorno (se les espera) o planos, como pictograma, sobre el fondo de la aplicación.
 */
public final class Silueta {

	/** Geometría en unidades del logotipo: el suelo está en y = 70 y el morro mira a la derecha. */
	private record Forma(Area cuerpo, Area ventanas, double[][] ruedas, double x0, double x1) {
		double largo() {
			return x1 - x0;
		}
	}

	private static final double SUELO = 70;
	private static final Map<TipoVehiculo, Forma> FORMAS = new EnumMap<>(TipoVehiculo.class);

	static {
		FORMAS.put(TipoVehiculo.coche, new Forma(new Area(Logo.cuerpoBase()), Logo.ventanasBase(),
				new double[][] { { 28, 62, 8 }, { 71.5, 62, 8 } }, 9.5, 91));
		FORMAS.put(TipoVehiculo.furgoneta, furgoneta());
		FORMAS.put(TipoVehiculo.camion, camion());
		FORMAS.put(TipoVehiculo.moto, moto());
		FORMAS.put(TipoVehiculo.avion, avion());
	}

	private Silueta() {
	}

	public static TipoVehiculo deIcono(String icono) {
		return switch (icono) {
			case "coche" -> TipoVehiculo.coche;
			case "moto" -> TipoVehiculo.moto;
			case "furgoneta" -> TipoVehiculo.furgoneta;
			case "camion" -> TipoVehiculo.camion;
			case "avion" -> TipoVehiculo.avion;
			default -> null;
		};
	}

	/** Largo del vehículo respecto al coche (1 = un coche). */
	public static double proporcion(TipoVehiculo t) {
		return FORMAS.get(t).largo() / 81.5;
	}

	private static Area restarPasos(Area a, double[][] ruedas, double holgura) {
		for (double[] r : ruedas) {
			double k = r[2] + holgura;
			a.subtract(new Area(new Ellipse2D.Double(r[0] - k, r[1] - k, 2 * k, 2 * k)));
		}
		return a;
	}

	private static Forma furgoneta() {
		double[][] ruedas = { { 24, 62, 8 }, { 78, 62, 8 } };
		Path2D p = new Path2D.Double();
		p.moveTo(5, 62);
		p.lineTo(5, 29);
		p.curveTo(5, 25.8, 6.8, 24, 10, 24);
		p.lineTo(62, 24);
		p.curveTo(67, 24, 70, 25.4, 72.6, 28.8);
		p.lineTo(82.5, 42);
		p.lineTo(92, 45.4);
		p.curveTo(96, 47, 97.5, 49.6, 97.5, 53.5);
		p.lineTo(97.5, 59);
		p.curveTo(97.5, 61, 96.4, 62, 94.5, 62);
		p.closePath();
		Path2D v = new Path2D.Double();
		v.moveTo(61, 29.5);
		v.lineTo(65.5, 29.5);
		v.curveTo(67.6, 29.5, 68.9, 30.2, 70.2, 32);
		v.lineTo(77.6, 42);
		v.lineTo(61, 42);
		v.closePath();
		Area ventanas = new Area(v);
		// junta de la puerta corredera
		ventanas.add(new Area(new Rectangle2D.Double(34, 29.5, 0.9, 27)));
		ventanas.add(new Area(new Rectangle2D.Double(57, 29.5, 0.9, 27)));
		return new Forma(restarPasos(new Area(p), ruedas, 1.7), ventanas, ruedas, 5, 97.5);
	}

	private static Forma camion() {
		double[][] ruedas = { { 20, 62, 8 }, { 39, 62, 8 }, { 106, 62, 8 } };
		Area a = new Area(new RoundRectangle2D.Double(3, 8, 84, 46, 4, 4));
		a.add(new Area(new Rectangle2D.Double(8, 55.4, 88, 4.6)));
		Path2D c = new Path2D.Double();
		c.moveTo(90, 62);
		c.lineTo(90, 18);
		c.curveTo(90, 15, 91.6, 13.4, 94.5, 13.4);
		c.lineTo(112, 13.4);
		c.curveTo(116, 13.4, 118.2, 15, 119, 18.6);
		c.lineTo(122.4, 36);
		c.curveTo(123.2, 40, 123.5, 43, 123.5, 47);
		c.lineTo(123.5, 59);
		c.curveTo(123.5, 61, 122.4, 62, 120.5, 62);
		c.closePath();
		a.add(new Area(c));
		Path2D v = new Path2D.Double();
		v.moveTo(101, 21);
		v.lineTo(111.5, 21);
		v.curveTo(113.4, 21, 114.4, 21.8, 114.8, 23.6);
		v.lineTo(117.4, 36.5);
		v.lineTo(101, 36.5);
		v.closePath();
		Area ventanas = new Area(v);
		for (int x = 24; x < 87; x += 21) {
			ventanas.add(new Area(new Rectangle2D.Double(x, 12, 0.8, 38)));
		}
		return new Forma(restarPasos(a, ruedas, 1.7), ventanas, ruedas, 3, 123.5);
	}

	private static Area linea(double ancho, double... xy) {
		Path2D p = new Path2D.Double();
		p.moveTo(xy[0], xy[1]);
		for (int i = 2; i < xy.length; i += 2) {
			p.lineTo(xy[i], xy[i + 1]);
		}
		return new Area(new BasicStroke((float) ancho, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND).createStrokedShape(p));
	}

	private static Forma moto() {
		double[][] ruedas = { { 13, 59, 11 }, { 59, 59, 11 } };
		// colín, asiento y depósito
		Path2D p = new Path2D.Double();
		p.moveTo(5, 37.5);
		p.curveTo(12, 38, 20, 40.5, 26, 40.5);
		p.curveTo(29, 34.5, 36, 31.5, 43, 32.5);
		p.curveTo(47, 33.2, 49.5, 35.5, 50.5, 39);
		p.lineTo(47, 46.5);
		p.lineTo(27, 47.5);
		p.curveTo(19, 46, 11, 42.5, 5, 37.5);
		p.closePath();
		Area a = new Area(p);
		Path2D motor = new Path2D.Double();
		motor.moveTo(27, 47);
		motor.lineTo(46, 46);
		motor.lineTo(45, 59);
		motor.curveTo(44, 62, 42, 63, 39, 63);
		motor.lineTo(31, 63);
		motor.curveTo(28, 63, 26.5, 61, 26.6, 58);
		motor.closePath();
		a.add(new Area(motor));
		a.add(linea(2.6, 29, 57, 13, 59));
		a.add(linea(2.6, 49, 33, 59, 59));
		a.add(linea(2.2, 49, 32, 43, 27.5));
		a.add(new Area(new Ellipse2D.Double(50, 33, 7.4, 7.4)));
		a.add(linea(3, 34, 62, 10, 52));
		Area v = new Area(new Ellipse2D.Double(32.5, 50, 8, 8));
		return new Forma(a, v, ruedas, 2, 70);
	}

	private static Forma avion() {
		double[][] ruedas = { { 49, 66, 4 }, { 87, 66, 4 } };
		Path2D p = new Path2D.Double();
		p.moveTo(6, 42);
		p.curveTo(22, 41, 34, 38, 44, 32);
		p.curveTo(50, 28.5, 60, 27.5, 68, 29.5);
		p.lineTo(79, 38.5);
		p.lineTo(98, 41);
		p.curveTo(103, 42, 105, 44.5, 105, 47.5);
		p.curveTo(105, 52.5, 101, 55.5, 94, 56);
		p.lineTo(54, 57);
		p.curveTo(34, 56, 18, 51, 6, 46);
		p.closePath();
		Area a = new Area(p);
		Path2D cola = new Path2D.Double();
		cola.moveTo(6, 45);
		cola.lineTo(2, 22);
		cola.lineTo(11, 22);
		cola.lineTo(27, 42);
		cola.closePath();
		a.add(new Area(cola));
		a.add(linea(1.8, 52, 55, 49, 66));
		a.add(linea(1.8, 88, 54, 87, 66));
		a.add(linea(1.8, 107, 33, 107, 61));
		Path2D v = new Path2D.Double();
		v.moveTo(47, 38.5);
		v.curveTo(52, 33.4, 60, 32.2, 66.5, 33.4);
		v.lineTo(73, 38.5);
		v.closePath();
		Area ventanas = new Area(v);
		ventanas.add(new Area(new RoundRectangle2D.Double(42, 46.6, 36, 2.6, 2.6, 2.6)));
		return new Forma(a, ventanas, ruedas, 1, 108);
	}

	// ------------------------------------------------------------------ pintado

	private static AffineTransform colocar(Forma f, double cx, double suelo, double escala) {
		AffineTransform t = new AffineTransform();
		t.translate(cx, suelo);
		t.scale(escala, escala);
		t.translate(-(f.x0 + f.x1) / 2, -SUELO);
		return t;
	}

	/** Vehículo macizo: verde en el tema claro, plateado en el oscuro; centrado en cx y apoyado en suelo. giro: ángulo de las ruedas. */
	public static void macizo(Graphics2D g0, TipoVehiculo tipo, double cx, double suelo, double escala, double giro) {
		Forma f = FORMAS.get(tipo);
		AffineTransform t = colocar(f, cx, suelo, escala);
		Graphics2D g = (Graphics2D) g0.create();
		Tema.hints(g);
		Shape cuerpo = t.createTransformedShape(f.cuerpo);
		Rectangle2D b = cuerpo.getBounds2D();
		boolean o = Tema.oscuro();
		g.setPaint(new GradientPaint(0, (float) b.getMinY(), o ? Logo.HIELO : new Color(0x2A7358), 0, (float) b.getMaxY(),
				o ? Logo.ACERO : new Color(0x124734)));
		g.fill(cuerpo);
		g.setColor(o ? Logo.CRISTAL : new Color(0xDCE5E0));
		g.fill(t.createTransformedShape(f.ventanas));
		for (double[] r : f.ruedas) {
			rueda(g, t, r, escala, giro);
		}
		if (tipo == TipoVehiculo.coche || tipo == TipoVehiculo.furgoneta) {
			double fx = tipo == TipoVehiculo.coche ? 85.4 : 91, fy = tipo == TipoVehiculo.coche ? 50.4 : 48.6;
			g.setColor(o ? new Color(0xFFF3D6) : new Color(0xF3F1E4));
			g.fill(t.createTransformedShape(new RoundRectangle2D.Double(fx, fy, 4.6, 2.2, 2, 2)));
		} else if (tipo == TipoVehiculo.camion) {
			g.setColor(o ? new Color(0xFFF3D6) : new Color(0xF3F1E4));
			g.fill(t.createTransformedShape(new RoundRectangle2D.Double(118.5, 51, 4.4, 2.6, 2, 2)));
		}
		g.dispose();
	}

	private static void rueda(Graphics2D g, AffineTransform t, double[] r, double e, double giro) {
		double[] c = { r[0], r[1] };
		t.transform(c, 0, c, 0, 1);
		double k = r[2] * e;
		g.setColor(Logo.NEUMATICO);
		g.fill(new Ellipse2D.Double(c[0] - k, c[1] - k, 2 * k, 2 * k));
		g.setColor(Tema.oscuro() ? new Color(0x55625C) : Logo.NEUMATICO);
		g.setStroke(new BasicStroke((float) Math.max(0.6, 0.7 * e)));
		g.draw(new Ellipse2D.Double(c[0] - k, c[1] - k, 2 * k, 2 * k));
		double l = k * 0.62;
		g.setColor(Logo.ACERO);
		g.fill(new Ellipse2D.Double(c[0] - l, c[1] - l, 2 * l, 2 * l));
		g.setColor(Logo.NEUMATICO);
		g.setStroke(new BasicStroke((float) Math.max(0.6, k * 0.1), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		for (int i = 0; i < 5; i++) {
			double a = giro + i * Math.PI * 2 / 5;
			g.draw(new Line2D.Double(c[0] + Math.cos(a) * l * 0.3, c[1] + Math.sin(a) * l * 0.3,
					c[0] + Math.cos(a) * l * 0.92, c[1] + Math.sin(a) * l * 0.92));
		}
	}

	/** Solo el contorno, trazado hasta 'progreso' (0–1) igual que en la animación de entrada. */
	public static void contorno(Graphics2D g0, TipoVehiculo tipo, double cx, double suelo, double escala, Color color,
			double progreso) {
		Forma f = FORMAS.get(tipo);
		AffineTransform t = colocar(f, cx, suelo, escala);
		Graphics2D g = (Graphics2D) g0.create();
		Tema.hints(g);
		g.setColor(color);
		Intro.trazar(g, t.createTransformedShape(f.cuerpo), progreso, 1.4f);
		Intro.trazar(g, t.createTransformedShape(f.ventanas), progreso, 1f);
		for (double[] r : f.ruedas) {
			Intro.trazar(g, t.createTransformedShape(new Ellipse2D.Double(r[0] - r[2], r[1] - r[2], 2 * r[2], 2 * r[2])),
					progreso, 1.4f);
		}
		g.dispose();
	}

	/** Pictograma de un solo color: los cristales y las llantas dejan ver el fondo. */
	public static void plano(Graphics2D g0, TipoVehiculo tipo, double cx, double suelo, double escala, Color color) {
		Forma f = FORMAS.get(tipo);
		Area a = new Area(f.cuerpo);
		a.subtract(f.ventanas);
		for (double[] r : f.ruedas) {
			a.add(new Area(new Ellipse2D.Double(r[0] - r[2], r[1] - r[2], 2 * r[2], 2 * r[2])));
			double h = r[2] * 0.46;
			a.subtract(new Area(new Ellipse2D.Double(r[0] - h, r[1] - h, 2 * h, 2 * h)));
		}
		Graphics2D g = (Graphics2D) g0.create();
		Tema.hints(g);
		g.setColor(color);
		g.fill(colocar(f, cx, suelo, escala).createTransformedShape(a));
		g.dispose();
	}

	/** Pictograma ajustado a una caja: centrado y con el suelo común a todos los tipos. */
	public static void enCaja(Graphics2D g, TipoVehiculo tipo, double x, double y, double w, double h, Color color) {
		double e = Math.min(w / 124.0 * 1.22, h / 52.0);
		e = Math.min(e, w / FORMAS.get(tipo).largo());
		plano(g, tipo, x + w / 2, y + h * 0.86, e, color);
	}
}
