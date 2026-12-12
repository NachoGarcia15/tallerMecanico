package taller.ui.documento;

import java.awt.Color;
import java.awt.geom.Ellipse2D;
import java.util.List;

import taller.modelo.Fechas;
import taller.modelo.Fmt;
import taller.modelo.LineasFactura;
import taller.modelo.Taller;
import taller.ui.Logo;
import tallermecanico.Cliente;
import tallermecanico.EstadoPago;
import tallermecanico.Factura;
import tallermecanico.Pago;
import tallermecanico.Vehiculo;

/** Maquetación de una factura en A4, común a pantalla, impresora y PDF. */
public final class DocumentoFactura {

	// identidad: azul noche e índigo sobre grises fríos
	private static final Color NOCHE = new Color(0x16244A);
	private static final Color INDIGO = new Color(0x3157D5);
	private static final Color TINTA = new Color(0x101828);
	private static final Color GRIS = new Color(0x475467);
	private static final Color GRIS_CLARO = new Color(0x8A94A6);
	private static final Color LINEA = new Color(0xE3E7ED);
	private static final Color PANEL = new Color(0xF4F6FA);
	private static final Color CEBRA = new Color(0xF9FAFC);
	private static final Color BLANCO = Color.WHITE;
	private static final Color BLANCO_AZUL = new Color(0xC9D4F2);
	private static final Color VERDE = new Color(0x12704C);
	private static final Color VERDE_SUAVE = new Color(0xE0F3EA);
	private static final Color AMBAR = new Color(0x8F5E05);
	private static final Color AMBAR_SUAVE = new Color(0xFCF1D6);
	private static final Color ROJO = new Color(0xB42318);
	private static final Color ROJO_SUAVE = new Color(0xFDE6E4);
	private static final Color AZUL_SUAVE = new Color(0xE7ECFB);

	/** Datos del taller que emite la factura. */
	private static final String EMISOR = Logo.NOMBRE + " · Taller mecánico";
	private static final String DIRECCION = "Av. de la Industria, 12 · 29004 Málaga";
	private static final String CONTACTO = "Tel. 952 000 000 · taller@rodaje.es";

	private static final double M = 46;
	private static final double DER = Lienzo.ANCHO - M;
	private static final double LIMITE = Lienzo.ALTO - 72;
	private static final double C_CANT = DER - 196, C_PRECIO = DER - 96;

	private DocumentoFactura() {
	}

	/** Dibuja la factura; devuelve el número de páginas. */
	public static int dibujar(Lienzo l, Factura f, Taller t) {
		int total = maquetar(new Lienzo.Nulo(), f, t, 0);
		return maquetar(l, f, t, total);
	}

	private static int maquetar(Lienzo l, Factura f, Taller t, int totalPaginas) {
		Cliente c = f.getCita().getVehiculo().getPropietario();
		Vehiculo v = f.getCita().getVehiculo();
		int[] pagina = { 1 };

		bandaSuperior(l);

		// cabecera: logotipo, nombre y título
		double y = 34;
		for (Logo.Figura fg : Logo.figuras(M, y, 50)) {
			l.forma(fg.forma(), fg.color());
		}
		l.texto(Logo.NOMBRE, M + 62, y + 24, 21, true, NOCHE);
		l.texto("GESTIÓN DE TALLER MECÁNICO", M + 62.5, y + 38, 6.8, true, GRIS_CLARO);
		derecha(l, "FACTURA", DER, y + 24, 24, true, NOCHE);
		derecha(l, "Nº " + f.getNumero(), DER, y + 40, 10.5, true, INDIGO);
		y += 70;

		// emisor y datos de la factura
		double yy = y + 6;
		etiqueta(l, "EMITIDA POR", M, yy);
		yy += 15;
		l.texto(EMISOR, M, yy, 9.5, true, TINTA);
		yy += 13;
		l.texto(DIRECCION, M, yy, 8.8, false, GRIS);
		yy += 12;
		l.texto(CONTACTO, M, yy, 8.8, false, GRIS);

		double pw = 236, px = DER - pw;
		int vence = f.getFechaEmision() + 30;
		l.rectRedondeado(px, y, pw, 74, 6, PANEL);
		parPanel(l, "Fecha de emisión", Fechas.numerica(f.getFechaEmision()), px, y + 18, pw);
		parPanel(l, "Vencimiento", Fechas.numerica(vence), px, y + 33, pw);
		parPanel(l, "Cita", t.id(f.getCita()), px, y + 48, pw);
		parPanel(l, "Servicio",
				Fechas.numerica(f.getCita().getInicio()) + " – " + Fechas.numerica(f.getCita().getFinEstimado()), px,
				y + 63, pw);
		y += 92;

		// cliente y vehículo
		double gap = 14, cw = (DER - M - gap) / 2;
		tarjeta(l, M, y, cw, 84, "FACTURAR A");
		tarjeta(l, M + cw + gap, y, cw, 84, "VEHÍCULO");
		double tx = M + 18, ty = y + 34;
		l.texto(Lienzo.recortar(Taller.nombre(c), 11, true, cw - 32), tx, ty, 11, true, TINTA);
		ty += 14;
		l.texto("DNI " + c.getDni() + "  ·  " + c.getTelefono(), tx, ty, 8.6, false, GRIS);
		ty += 12;
		if (c.getDireccion() != null && !c.getDireccion().isEmpty()) {
			l.texto(Lienzo.recortar(c.getDireccion(), 8.6, false, cw - 32), tx, ty, 8.6, false, GRIS);
			ty += 12;
		}
		if (c.getCorreoElectronico() != null && !c.getCorreoElectronico().isEmpty()) {
			l.texto(Lienzo.recortar(c.getCorreoElectronico(), 8.6, false, cw - 32), tx, ty, 8.6, false, GRIS);
		}
		tx = M + cw + gap + 18;
		ty = y + 34;
		l.texto(v.getMatricula(), tx, ty, 11, true, TINTA);
		ty += 14;
		l.texto(Lienzo.recortar(Taller.modelo(v) + " (" + v.getAnio() + ")", 8.6, false, cw - 32), tx, ty, 8.6, false,
				GRIS);
		ty += 12;
		l.texto(Taller.nombreTipo(v.getTipo()) + "  ·  " + Fmt.km(v.getKilometraje()), tx, ty, 8.6, false, GRIS);
		ty += 12;
		l.texto("Zona de trabajo " + f.getCita().getZona().getCodigo(), tx, ty, 8.6, false, GRIS);
		y += 106;

		// conceptos
		y = cabeceraTabla(l, y);
		List<LineasFactura.Linea> lineas = LineasFactura.de(t, f.getCita());
		String categoria = null;
		int fila = 0;
		for (LineasFactura.Linea ln : lineas) {
			boolean conDetalle = ln.detalle() != null && !ln.detalle().isEmpty();
			double alto = conDetalle ? 32 : 22;
			boolean nuevaCat = !ln.categoria().equals(categoria);
			if (y + alto + (nuevaCat ? 24 : 0) > LIMITE) {
				pie(l, f, pagina[0], totalPaginas);
				y = nuevaPagina(l, f, pagina);
				y = cabeceraTabla(l, y);
				nuevaCat = true;
			}
			if (nuevaCat) {
				categoria = ln.categoria();
				y += 6;
				l.texto(categoria.toUpperCase(), M + 10, y + 10, 7.2, true, INDIGO);
				y += 18;
				fila = 0;
			}
			if (fila % 2 == 1) {
				l.rect(M, y - 2, DER - M, alto, CEBRA);
			}
			l.texto(Lienzo.recortar(ln.concepto(), 9.6, true, C_CANT - M - 60), M + 10, y + 12, 9.6, true, TINTA);
			if (conDetalle) {
				l.texto(Lienzo.recortar(ln.detalle(), 8, false, C_CANT - M - 60), M + 10, y + 24, 8, false, GRIS);
			}
			String cant = Fmt.num(ln.cantidad()) + (ln.unidad() == null || ln.unidad().isEmpty() ? "" : " " + ln.unidad());
			derecha(l, cant, C_CANT, y + 12, 9.2, false, TINTA);
			derecha(l, Fmt.eur(ln.precio()), C_PRECIO, y + 12, 9.2, false, TINTA);
			derecha(l, Fmt.eur(ln.importe()), DER - 10, y + 12, 9.6, true, TINTA);
			y += alto;
			l.linea(M, y - 2, DER, y - 2, 0.5, LINEA);
			fila++;
		}
		if (lineas.isEmpty()) {
			l.texto("Sin conceptos facturables.", M + 10, y + 14, 9.2, false, GRIS);
			y += 26;
		}

		// resumen: estado y pagos a la izquierda, totales a la derecha
		List<Pago> pagos = t.pagosDe(f);
		double altoBloque = Math.max(150, 120 + pagos.size() * 15);
		if (y + 22 + altoBloque > LIMITE) {
			pie(l, f, pagina[0], totalPaginas);
			y = nuevaPagina(l, f, pagina);
		}
		y += 22;
		double xt = DER - 236;
		double yt = y + 4;
		filaTotal(l, "Base imponible", Fmt.eur(f.getBaseImponible()), xt, yt, false, TINTA);
		yt += 18;
		filaTotal(l, "IVA (" + Fmt.num(f.getIva()) + " %)", Fmt.eur(f.getImporteTotal() - f.getBaseImponible()), xt, yt,
				false, TINTA);
		yt += 12;
		l.rectRedondeado(xt - 12, yt, DER - xt + 12, 38, 6, NOCHE);
		l.texto("TOTAL", xt, yt + 23.5, 9, true, BLANCO_AZUL);
		derecha(l, Fmt.eur(f.getImporteTotal()), DER - 12, yt + 25.5, 16, true, BLANCO);
		yt += 58;
		filaTotal(l, "Pagado", Fmt.eur(f.getTotalPagado()), xt, yt, false, TINTA);
		yt += 18;
		EstadoPago ep = f.getEstadoPago();
		boolean vencida = ep != EstadoPago.pagada && t.vencida(f);
		filaTotal(l, "Pendiente", Fmt.eur(t.pendiente(f)), xt, yt, true, vencida ? ROJO : TINTA);

		// estado del cobro, pagos y condiciones
		double lx = M, lw = xt - 44 - M;
		etiqueta(l, "ESTADO DEL COBRO", lx, y + 4);
		Color[] ce = ep == EstadoPago.pagada ? new Color[] { VERDE_SUAVE, VERDE }
				: vencida ? new Color[] { ROJO_SUAVE, ROJO }
						: ep == EstadoPago.parcial ? new Color[] { AMBAR_SUAVE, AMBAR } : new Color[] { AZUL_SUAVE, INDIGO };
		String est = (vencida ? "VENCIDA · " : "") + Taller.nombre(ep).toUpperCase();
		double we = Lienzo.ancho(est, 8.2, true) + 26;
		l.rectRedondeado(lx, y + 12, we, 20, 10, ce[0]);
		l.forma(new Ellipse2D.Double(lx + 9, y + 19.5, 5, 5), ce[1]);
		l.texto(est, lx + 19, y + 25.4, 8.2, true, ce[1]);
		double yp = y + 52;
		etiqueta(l, "PAGOS RECIBIDOS", lx, yp);
		yp += 4;
		if (pagos.isEmpty()) {
			yp += 14;
			l.texto("Todavía no se ha recibido ningún pago.", lx, yp, 8.8, false, GRIS);
		}
		for (Pago p : pagos) {
			yp += 15;
			l.texto(Fechas.numerica(p.getFechaPago()), lx, yp, 8.8, false, TINTA);
			l.texto(Taller.nombre(p.getMetodoPago()), lx + 68, yp, 8.8, false, GRIS);
			derecha(l, Fmt.eur(p.getImporte()), lx + lw, yp, 8.8, true, TINTA);
		}
		yp += 24;
		etiqueta(l, "CONDICIONES", lx, yp);
		yp += 14;
		l.texto("Pago a 30 días desde la emisión (vence el " + Fechas.numerica(vence) + ").", lx, yp, 8.4, false, GRIS);
		yp += 12;
		l.texto("Efectivo, tarjeta o transferencia en el propio taller.", lx, yp, 8.4, false, GRIS);

		pie(l, f, pagina[0], totalPaginas);
		return pagina[0];
	}

	private static void bandaSuperior(Lienzo l) {
		l.rect(0, 0, Lienzo.ANCHO, 5, NOCHE);
		l.rect(0, 5, Lienzo.ANCHO * 0.38, 1.6, INDIGO);
	}

	/** Cabecera de la tabla de conceptos sobre una banda azul noche. */
	private static double cabeceraTabla(Lienzo l, double y) {
		l.rectRedondeado(M, y, DER - M, 24, 5, NOCHE);
		l.texto("DESCRIPCIÓN", M + 10, y + 15.5, 7.4, true, BLANCO);
		derecha(l, "CANTIDAD", C_CANT, y + 15.5, 7.4, true, BLANCO_AZUL);
		derecha(l, "PRECIO UNIT.", C_PRECIO, y + 15.5, 7.4, true, BLANCO_AZUL);
		derecha(l, "IMPORTE", DER - 10, y + 15.5, 7.4, true, BLANCO);
		return y + 30;
	}

	/** Página de continuación con una cabecera reducida. */
	private static double nuevaPagina(Lienzo l, Factura f, int[] pagina) {
		l.nuevaPagina();
		pagina[0]++;
		bandaSuperior(l);
		for (Logo.Figura fg : Logo.figuras(M, 28, 26)) {
			l.forma(fg.forma(), fg.color());
		}
		l.texto(Logo.NOMBRE, M + 34, 46, 12, true, NOCHE);
		derecha(l, "Factura Nº " + f.getNumero() + " (continuación)", DER, 46, 9, true, GRIS);
		return 76;
	}

	private static void pie(Lienzo l, Factura f, int pagina, int total) {
		double y = Lienzo.ALTO - 36;
		l.linea(M, y - 16, DER, y - 16, 0.6, LINEA);
		l.texto(EMISOR + "  ·  " + DIRECCION, M, y, 7.6, false, GRIS_CLARO);
		l.texto("Gracias por confiar en " + Logo.NOMBRE + ".", M, y + 11, 7.6, true, GRIS);
		String p = "Factura " + f.getNumero() + "  ·  Página " + pagina + (total > 0 ? " de " + total : "");
		derecha(l, p, DER, y, 7.6, false, GRIS_CLARO);
	}

	private static void tarjeta(Lienzo l, double x, double y, double w, double h, String titulo) {
		l.rectRedondeado(x, y, w, h, 6, PANEL);
		l.rectRedondeado(x, y + 12, 3, h - 24, 1.5, INDIGO);
		etiqueta(l, titulo, x + 18, y + 18);
	}

	private static void etiqueta(Lienzo l, String s, double x, double y) {
		l.texto(s, x, y, 7, true, GRIS_CLARO);
	}

	private static void parPanel(Lienzo l, String a, String b, double x, double y, double w) {
		l.texto(a, x + 14, y, 8.6, false, GRIS);
		derecha(l, b, x + w - 14, y, 8.6, true, TINTA);
	}

	private static void filaTotal(Lienzo l, String a, String b, double x, double y, boolean fuerte, Color color) {
		l.texto(a, x, y, 9.2, fuerte, fuerte ? TINTA : GRIS);
		derecha(l, b, DER - 12, y, fuerte ? 10.5 : 9.6, fuerte, color);
	}

	private static void derecha(Lienzo l, String s, double xDer, double y, double tam, boolean negrita, Color c) {
		l.texto(s, xDer - Lienzo.ancho(s, tam, negrita), y, tam, negrita, c);
	}
}
