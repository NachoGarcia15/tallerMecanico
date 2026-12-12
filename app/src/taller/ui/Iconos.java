package taller.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Shape;
import java.awt.geom.AffineTransform;
import java.awt.geom.Arc2D;
import java.awt.geom.Area;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.util.function.Supplier;

import javax.swing.Icon;

/** Iconos vectoriales de trazo fino dibujados con Java2D (rejilla de 24×24). */
public final class Iconos {

	private Iconos() {
	}

	public static void pintar(Graphics2D g0, String nombre, double x, double y, double size, Color color) {
		Graphics2D g = (Graphics2D) g0.create();
		Tema.hints(g);
		g.translate(x, y);
		g.scale(size / 24.0, size / 24.0);
		g.setColor(color);
		g.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		dibujar(g, nombre);
		g.dispose();
	}

	public static Icon icono(String nombre, int size, Supplier<Color> color) {
		return new Icon() {
			@Override
			public void paintIcon(Component c, Graphics g, int x, int y) {
				pintar((Graphics2D) g, nombre, x, y, size, color.get());
			}

			@Override
			public int getIconWidth() {
				return size;
			}

			@Override
			public int getIconHeight() {
				return size;
			}
		};
	}

	private static void l(Graphics2D g, double x1, double y1, double x2, double y2) {
		g.draw(new Line2D.Double(x1, y1, x2, y2));
	}

	private static void poly(Graphics2D g, boolean cerrar, double... p) {
		Path2D.Double path = new Path2D.Double();
		path.moveTo(p[0], p[1]);
		for (int i = 2; i < p.length; i += 2) {
			path.lineTo(p[i], p[i + 1]);
		}
		if (cerrar) {
			path.closePath();
		}
		g.draw(path);
	}

	private static void rr(Graphics2D g, double x, double y, double w, double h, double r) {
		g.draw(new RoundRectangle2D.Double(x, y, w, h, r * 2, r * 2));
	}

	private static void c(Graphics2D g, double cx, double cy, double r) {
		g.draw(new Ellipse2D.Double(cx - r, cy - r, r * 2, r * 2));
	}

	private static void cf(Graphics2D g, double cx, double cy, double r) {
		g.fill(new Ellipse2D.Double(cx - r, cy - r, r * 2, r * 2));
	}

	private static void arc(Graphics2D g, double x, double y, double w, double h, double ini, double ext) {
		g.draw(new Arc2D.Double(x, y, w, h, ini, ext, Arc2D.OPEN));
	}

	private static void dibujar(Graphics2D g, String n) {
		switch (n) {
			case "inicio" -> {
				poly(g, false, 3.5, 10.5, 12, 3.5, 20.5, 10.5);
				poly(g, false, 5.5, 9, 5.5, 20, 9.8, 20, 9.8, 14.5, 14.2, 14.5, 14.2, 20, 18.5, 20, 18.5, 9);
			}
			case "agenda" -> {
				rr(g, 3.5, 5, 17, 15.5, 3);
				l(g, 3.5, 10, 20.5, 10);
				l(g, 8, 3, 8, 7);
				l(g, 16, 3, 16, 7);
				cf(g, 8, 14, 1.05);
				cf(g, 12, 14, 1.05);
				cf(g, 16, 14, 1.05);
			}
			case "citas" -> {
				rr(g, 5, 4.5, 14, 16.5, 2.5);
				rr(g, 9, 2.8, 6, 3.4, 1.2);
				l(g, 8.5, 11, 15.5, 11);
				l(g, 8.5, 14.5, 15.5, 14.5);
				l(g, 8.5, 18, 12.5, 18);
			}
			case "clientes" -> {
				c(g, 9, 8, 3.4);
				arc(g, 3, 14.2, 12, 11, 0, 180);
				c(g, 17, 9, 2.5);
				arc(g, 14.5, 14.5, 7, 7.5, 0, 110);
			}
			case "usuario" -> {
				c(g, 12, 8, 3.8);
				arc(g, 4.5, 14.5, 15, 12, 0, 180);
			}
			case "personal" -> {
				rr(g, 3, 5, 18, 14, 2.8);
				c(g, 9, 10.5, 2.1);
				arc(g, 5.2, 13.7, 7.6, 5.4, 0, 180);
				l(g, 14.5, 10, 18, 10);
				l(g, 14.5, 13.5, 17, 13.5);
			}
			case "zonas" -> {
				rr(g, 3.5, 3.5, 7.2, 7.2, 2);
				rr(g, 13.3, 3.5, 7.2, 7.2, 2);
				rr(g, 3.5, 13.3, 7.2, 7.2, 2);
				rr(g, 13.3, 13.3, 7.2, 7.2, 2);
			}
			case "almacen" -> {
				poly(g, true, 12, 3, 20.5, 7.5, 20.5, 16.5, 12, 21, 3.5, 16.5, 3.5, 7.5);
				poly(g, false, 3.5, 7.5, 12, 12, 20.5, 7.5);
				l(g, 12, 12, 12, 21);
				l(g, 7.8, 5.2, 16.2, 9.8);
			}
			case "facturas" -> {
				poly(g, true, 5.5, 3, 18.5, 3, 18.5, 21, 16.3, 19.5, 14.2, 21, 12, 19.5, 9.8, 21, 7.7, 19.5, 5.5, 21);
				l(g, 9, 8, 15, 8);
				l(g, 9, 11.5, 15, 11.5);
				l(g, 9, 15, 12.5, 15);
			}
			case "informes" -> {
				g.setStroke(new BasicStroke(2.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
				l(g, 5, 20, 5, 13.5);
				l(g, 10, 20, 10, 8);
				l(g, 15, 20, 15, 11.5);
				l(g, 20, 20, 20, 4.5);
			}
			case "actividad" -> poly(g, false, 2.5, 12, 6.5, 12, 9.5, 5, 14.5, 19, 17.5, 12, 21.5, 12);
			case "ajustes" -> {
				l(g, 4, 7, 6.6, 7);
				l(g, 11.4, 7, 20, 7);
				c(g, 9, 7, 2.4);
				l(g, 4, 17, 12.6, 17);
				l(g, 17.4, 17, 20, 17);
				c(g, 15, 17, 2.4);
			}
			case "buscar" -> {
				c(g, 10.5, 10.5, 6.3);
				l(g, 15.2, 15.2, 20.3, 20.3);
			}
			case "mas" -> {
				l(g, 12, 5, 12, 19);
				l(g, 5, 12, 19, 12);
			}
			case "menos" -> l(g, 5, 12, 19, 12);
			case "atras", "chevronIzq" -> poly(g, false, 14.5, 5.5, 8, 12, 14.5, 18.5);
			case "chevronDer" -> poly(g, false, 9.5, 5.5, 16, 12, 9.5, 18.5);
			case "chevronAbajo" -> poly(g, false, 6, 9.5, 12, 15.5, 18, 9.5);
			case "chevronArriba" -> poly(g, false, 6, 14.5, 12, 8.5, 18, 14.5);
			case "check" -> poly(g, false, 5, 12.5, 10, 17.5, 19, 7);
			case "cerrar" -> {
				l(g, 6.5, 6.5, 17.5, 17.5);
				l(g, 17.5, 6.5, 6.5, 17.5);
			}
			case "alerta" -> {
				Path2D.Double p = new Path2D.Double();
				p.moveTo(10.3, 4.2);
				p.quadTo(12, 1.6, 13.7, 4.2);
				p.lineTo(21, 17.6);
				p.quadTo(22.4, 20.5, 19.2, 20.5);
				p.lineTo(4.8, 20.5);
				p.quadTo(1.6, 20.5, 3, 17.6);
				p.closePath();
				g.draw(p);
				l(g, 12, 9.5, 12, 13.8);
				cf(g, 12, 17, 1.1);
			}
			case "info" -> {
				c(g, 12, 12, 9);
				l(g, 12, 11, 12, 16.5);
				cf(g, 12, 7.9, 1.1);
			}
			case "checkCirculo" -> {
				c(g, 12, 12, 9);
				poly(g, false, 8, 12.3, 10.8, 15, 16, 9.5);
			}
			case "xCirculo" -> {
				c(g, 12, 12, 9);
				l(g, 9, 9, 15, 15);
				l(g, 15, 9, 9, 15);
			}
			case "coche" -> {
				poly(g, false, 3, 16, 3, 12, 5.3, 7.5, 18.7, 7.5, 21, 12, 21, 16);
				l(g, 3, 12, 21, 12);
				c(g, 7.5, 16.5, 2);
				c(g, 16.5, 16.5, 2);
				l(g, 9.5, 16.5, 14.5, 16.5);
				l(g, 12, 7.5, 12, 12);
			}
			case "moto" -> {
				c(g, 5.5, 16, 3.3);
				c(g, 18.5, 16, 3.3);
				poly(g, false, 5.5, 16, 9.5, 10.5, 15, 10.5, 18.5, 16);
				poly(g, false, 15, 10.5, 13.8, 6.5, 16.8, 6.5);
				l(g, 8.5, 9, 12, 9);
			}
			case "furgoneta" -> {
				poly(g, true, 2.5, 16.5, 2.5, 6.5, 15, 6.5, 19.5, 11, 21.5, 12.2, 21.5, 16.5);
				l(g, 15, 6.5, 15, 11);
				l(g, 15, 11, 19.5, 11);
				c(g, 7, 17, 1.9);
				c(g, 17, 17, 1.9);
			}
			case "camion" -> {
				rr(g, 2.5, 5.5, 11, 10.5, 1.2);
				poly(g, false, 13.5, 9, 18, 9, 21.5, 12.5, 21.5, 16, 13.5, 16);
				c(g, 6.5, 17.5, 1.9);
				c(g, 17, 17.5, 1.9);
			}
			case "avion" -> {
				Path2D.Double p = new Path2D.Double();
				p.moveTo(12, 2.5);
				p.curveTo(13, 2.5, 13, 4, 13, 5);
				p.lineTo(13, 9.5);
				p.lineTo(21, 14);
				p.lineTo(21, 16);
				p.lineTo(13, 13.5);
				p.lineTo(13, 18);
				p.lineTo(15.5, 20);
				p.lineTo(15.5, 21.5);
				p.lineTo(12, 20.5);
				p.lineTo(8.5, 21.5);
				p.lineTo(8.5, 20);
				p.lineTo(11, 18);
				p.lineTo(11, 13.5);
				p.lineTo(3, 16);
				p.lineTo(3, 14);
				p.lineTo(11, 9.5);
				p.lineTo(11, 5);
				p.curveTo(11, 4, 11, 2.5, 12, 2.5);
				p.closePath();
				g.draw(p);
			}
			case "sol" -> {
				c(g, 12, 12, 4);
				for (int i = 0; i < 8; i++) {
					double a = Math.PI / 4 * i;
					l(g, 12 + Math.cos(a) * 7, 12 + Math.sin(a) * 7, 12 + Math.cos(a) * 9.3, 12 + Math.sin(a) * 9.3);
				}
			}
			case "luna" -> {
				Area a = new Area(new Ellipse2D.Double(3.5, 3.5, 17, 17));
				a.subtract(new Area(new Ellipse2D.Double(9, 0.5, 15, 15)));
				g.draw(a);
			}
			case "campana" -> {
				Path2D.Double p = new Path2D.Double();
				p.moveTo(6, 16.5);
				p.lineTo(6, 11);
				p.curveTo(6, 7.2, 8.7, 4.5, 12, 4.5);
				p.curveTo(15.3, 4.5, 18, 7.2, 18, 11);
				p.lineTo(18, 16.5);
				p.lineTo(19.8, 18.2);
				p.lineTo(4.2, 18.2);
				p.closePath();
				g.draw(p);
				l(g, 10, 21, 14, 21);
			}
			case "play" -> poly(g, true, 8, 5, 19, 12, 8, 19);
			case "parar" -> rr(g, 6, 6, 12, 12, 2);
			case "editar" -> {
				poly(g, true, 4, 20, 4.8, 16.2, 15.6, 5.4, 18.6, 8.4, 7.8, 19.2);
				l(g, 13.6, 7.4, 16.6, 10.4);
			}
			case "descargar" -> {
				l(g, 12, 4, 12, 15);
				poly(g, false, 7, 10.5, 12, 15.5, 17, 10.5);
				l(g, 4.5, 19.5, 19.5, 19.5);
			}
			case "imprimir" -> {
				poly(g, false, 6.5, 8.5, 6.5, 3.5, 17.5, 3.5, 17.5, 8.5);
				rr(g, 3, 8.5, 18, 8.5, 2);
				rr(g, 7, 14, 10, 7, 0.8);
			}
			case "euro" -> {
				arc(g, 6, 4.5, 14, 15, 50, 260);
				l(g, 3.5, 10.3, 13, 10.3);
				l(g, 3.5, 13.7, 12, 13.7);
			}
			case "gota" -> {
				Path2D.Double p = new Path2D.Double();
				p.moveTo(12, 3);
				p.curveTo(9, 7, 5.5, 10.8, 5.5, 14.5);
				p.curveTo(5.5, 18.1, 8.4, 21, 12, 21);
				p.curveTo(15.6, 21, 18.5, 18.1, 18.5, 14.5);
				p.curveTo(18.5, 10.8, 15, 7, 12, 3);
				p.closePath();
				g.draw(p);
				arc(g, 8.5, 11.5, 7, 7, 200, 70);
			}
			case "revision" -> {
				rr(g, 5, 4.5, 14, 16.5, 2.5);
				rr(g, 9, 2.8, 6, 3.4, 1.2);
				poly(g, false, 8.7, 13.3, 11, 15.6, 15.5, 10.8);
			}
			case "llave", "reparacion" -> {
				arc(g, 11.5, 3.5, 9, 9, 80, 290);
				g.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
				l(g, 12.8, 11.2, 4.6, 19.4);
			}
			case "enlace" -> {
				AffineTransform at = g.getTransform();
				g.rotate(-Math.PI / 4, 12, 12);
				rr(g, 2.5, 8.6, 10.5, 6.8, 3.4);
				rr(g, 11, 8.6, 10.5, 6.8, 3.4);
				g.setTransform(at);
			}
			case "flecha" -> {
				l(g, 5, 12, 19, 12);
				poly(g, false, 13, 6, 19, 12, 13, 18);
			}
			case "reloj" -> {
				c(g, 12, 12, 9);
				poly(g, false, 12, 7, 12, 12, 15.5, 14);
			}
			case "documento" -> {
				poly(g, true, 6, 2.8, 14, 2.8, 19, 7.8, 19, 21.2, 6, 21.2);
				poly(g, false, 14, 2.8, 14, 7.8, 19, 7.8);
				l(g, 9, 13, 16, 13);
				l(g, 9, 16.5, 14, 16.5);
			}
			case "dinero" -> {
				rr(g, 2.5, 6, 19, 12, 2.5);
				c(g, 12, 12, 2.7);
				l(g, 6, 9.5, 6, 9.6);
				l(g, 18, 14.5, 18, 14.6);
			}
			case "tarjeta" -> {
				rr(g, 2.5, 5.5, 19, 13, 2.5);
				l(g, 2.5, 10, 21.5, 10);
				l(g, 6, 14.5, 9.5, 14.5);
			}
			case "banco" -> {
				poly(g, true, 3, 9, 12, 4, 21, 9);
				l(g, 5.5, 11, 5.5, 17);
				l(g, 10, 11, 10, 17);
				l(g, 14, 11, 14, 17);
				l(g, 18.5, 11, 18.5, 17);
				l(g, 3, 20, 21, 20);
			}
			case "basura" -> {
				l(g, 4.5, 6.5, 19.5, 6.5);
				poly(g, false, 9.5, 6.5, 9.5, 4, 14.5, 4, 14.5, 6.5);
				poly(g, false, 6.5, 6.5, 7.5, 20.5, 16.5, 20.5, 17.5, 6.5);
			}
			case "tendencia" -> {
				poly(g, false, 3, 17, 9, 11, 13, 15, 21, 7);
				poly(g, false, 15, 7, 21, 7, 21, 13);
			}
			case "refrescar" -> {
				arc(g, 4, 4, 16, 16, 30, 280);
				poly(g, false, 20.5, 3.8, 19.4, 8.4, 14.8, 7.4);
			}
			case "caja" -> {
				rr(g, 3.5, 8, 17, 12.5, 2);
				poly(g, false, 3.5, 8, 6, 3.5, 18, 3.5, 20.5, 8);
				l(g, 9.5, 12, 14.5, 12);
			}
			case "escudo" -> {
				Path2D.Double p = new Path2D.Double();
				p.moveTo(12, 3);
				p.lineTo(19.5, 6);
				p.curveTo(19.5, 13, 17, 18, 12, 21);
				p.curveTo(7, 18, 4.5, 13, 4.5, 6);
				p.closePath();
				g.draw(p);
			}
			case "taller" -> {
				poly(g, false, 3, 20.5, 3, 9, 12, 3.5, 21, 9, 21, 20.5);
				rr(g, 7, 12.5, 10, 8, 1);
				l(g, 7, 16.5, 17, 16.5);
			}
			case "calendarioMas" -> {
				rr(g, 3.5, 5, 17, 15.5, 3);
				l(g, 3.5, 10, 20.5, 10);
				l(g, 8, 3, 8, 7);
				l(g, 16, 3, 16, 7);
				l(g, 12, 12.5, 12, 17.5);
				l(g, 9.5, 15, 14.5, 15);
			}
			case "persona+", "personaMas" -> {
				c(g, 10, 8, 3.6);
				arc(g, 3, 14.3, 14, 12, 0, 180);
				l(g, 19, 7.5, 19, 13.5);
				l(g, 16, 10.5, 22, 10.5);
			}
			case "velocimetro" -> {
				arc(g, 3, 4.5, 18, 18, -20, 220);
				l(g, 12, 13.5, 16, 9);
				cf(g, 12, 13.5, 1.3);
			}
			case "capas" -> {
				poly(g, true, 12, 3.5, 21, 8, 12, 12.5, 3, 8);
				poly(g, false, 3, 12, 12, 16.5, 21, 12);
				poly(g, false, 3, 16, 12, 20.5, 21, 16);
			}
			case "estrella" -> {
				Path2D.Double p = new Path2D.Double();
				for (int i = 0; i < 10; i++) {
					double r = i % 2 == 0 ? 9 : 4;
					double a = -Math.PI / 2 + Math.PI / 5 * i;
					double px = 12 + Math.cos(a) * r, py = 12.5 + Math.sin(a) * r;
					if (i == 0) {
						p.moveTo(px, py);
					} else {
						p.lineTo(px, py);
					}
				}
				p.closePath();
				g.draw(p);
			}
			case "teclado" -> {
				rr(g, 2.5, 6, 19, 12, 2.5);
				l(g, 7, 14.5, 17, 14.5);
				l(g, 6.5, 10, 6.6, 10);
				l(g, 10, 10, 10.1, 10);
				l(g, 13.5, 10, 13.6, 10);
				l(g, 17, 10, 17.1, 10);
			}
			default -> c(g, 12, 12, 8);
		}
	}

	public static String deTipo(tallermecanico.TipoVehiculo t) {
		return switch (t) {
			case moto -> "moto";
			case coche -> "coche";
			case furgoneta -> "furgoneta";
			case avion -> "avion";
			case camion -> "camion";
		};
	}

	public static String deIntervencion(tallermecanico.Intervencion i) {
		if (i instanceof tallermecanico.Revision) {
			return "revision";
		}
		if (i instanceof tallermecanico.Reparacion) {
			return "llave";
		}
		return "gota";
	}

	/** Engranaje sólido usado como logotipo. */
	public static Shape engranaje(double cx, double cy, double r) {
		Area a = new Area(new Ellipse2D.Double(cx - r * 0.74, cy - r * 0.74, r * 1.48, r * 1.48));
		int dientes = 8;
		for (int i = 0; i < dientes; i++) {
			double ang = Math.PI * 2 / dientes * i;
			RoundRectangle2D.Double d = new RoundRectangle2D.Double(cx - r * 0.17, cy - r, r * 0.34, r * 0.45,
					r * 0.12, r * 0.12);
			Shape s = AffineTransform.getRotateInstance(ang, cx, cy).createTransformedShape(d);
			a.add(new Area(s));
		}
		a.subtract(new Area(new Ellipse2D.Double(cx - r * 0.33, cy - r * 0.33, r * 0.66, r * 0.66)));
		return a;
	}
}
