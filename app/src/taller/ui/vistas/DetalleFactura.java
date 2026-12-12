package taller.ui.vistas;

import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.awt.print.PageFormat;
import java.awt.print.Paper;
import java.awt.print.Printable;
import java.awt.print.PrinterException;
import java.awt.print.PrinterJob;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.List;

import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import taller.modelo.ErrorNegocio;
import taller.modelo.Fechas;
import taller.modelo.Fmt;
import taller.modelo.Taller;
import taller.ui.Archivos;
import taller.ui.Boton;
import taller.ui.Campo;
import taller.ui.Chip;
import taller.ui.Ctx;
import taller.ui.Dialogo;
import taller.ui.Disposicion;
import taller.ui.Etiqueta;
import taller.ui.FilaLista;
import taller.ui.Form;
import taller.ui.Segmentado;
import taller.ui.Tarjeta;
import taller.ui.Tema;
import taller.ui.Toasts;
import taller.ui.UI;
import taller.ui.Vista;
import taller.ui.documento.DocumentoFactura;
import taller.ui.documento.Lienzo;
import taller.ui.documento.LienzoGrafico;
import taller.ui.documento.PdfSimple;
import tallermecanico.EstadoPago;
import tallermecanico.Factura;
import tallermecanico.MetodoPago;
import tallermecanico.Pago;

/** RF48 · RF49 · RF50 · Detalle de factura, pagos, impresión y PDF. */
public class DetalleFactura extends Vista {

	private final String numero;

	public DetalleFactura(String numero) {
		this.numero = numero;
	}

	@Override
	public String titulo() {
		return numero;
	}

	@Override
	public String seccion() {
		return "facturacion";
	}

	@Override
	public boolean sigueValida() {
		return Comun.t().factura(numero) != null;
	}

	@Override
	protected void construir() {
		Taller t = Comun.t();
		Factura f = t.factura(numero);
		if (f == null) {
			return;
		}
		Boton imprimir = Boton.secundario("Imprimir", "imprimir");
		imprimir.alClic(() -> imprimir(f));
		Boton pdf = Boton.secundario("Guardar PDF", "descargar");
		pdf.alClic(() -> guardarPdf(f));
		Boton pagar = Boton.primario("Registrar pago", "dinero");
		pagar.alClic(() -> dialogoPago(f));
		pagar.setVisible(f.getEstadoPago() != EstadoPago.pagada);
		cuerpo.add(cabecera("Factura " + numero, Taller.nombre(f.getCita().getVehiculo().getPropietario()) + " · emitida "
				+ Fechas.media(f.getFechaEmision()), imprimir, pdf, pagar));

		// columna derecha
		JPanel der = UI.pila(16);
		Tarjeta resumen = new Tarjeta(new Disposicion.Pila(10));
		resumen.add(titulo("Cobro", new Chip(Comun.chip(f))));
		double total = f.getImporteTotal(), pagado = f.getTotalPagado();
		resumen.add(Etiqueta.de(Fmt.eur(t.pendiente(f)), Etiqueta.Estilo.NUMERO));
		resumen.add(Etiqueta.de("pendiente de " + Fmt.eur(total), Etiqueta.Estilo.SEC));
		resumen.add(new BarraProgreso(total <= 0 ? 1 : pagado / total));
		resumen.add(DetalleCita.linea("Base imponible", Fmt.eur(f.getBaseImponible()), false));
		resumen.add(DetalleCita.linea("IVA " + Fmt.num(f.getIva()) + " %", Fmt.eur(total - f.getBaseImponible()), false));
		resumen.add(DetalleCita.linea("Total", Fmt.eur(total), true));
		resumen.add(DetalleCita.linea("Pagado", Fmt.eur(pagado), false));
		if (f.getEstadoPago() != EstadoPago.pagada) {
			int dias = t.hoy() - f.getFechaEmision();
			resumen.add(Etiqueta.de(t.vencida(f) ? "Vencida: emitida hace " + dias + " días (más de 30)."
					: "Vence " + Fechas.relativa(f.getFechaEmision() + 31, t.hoy()) + " (a los 30 días de su emisión).",
					Etiqueta.Estilo.PEQUENA).color(() -> t.vencida(f) ? Tema.p().peligro : Tema.p().textoTer));
		}
		der.add(resumen);

		Tarjeta pagos = new Tarjeta(new Disposicion.Pila(4));
		List<Pago> ps = t.pagosDe(f);
		pagos.add(titulo("Pagos · " + ps.size()));
		if (ps.isEmpty()) {
			pagos.add(Etiqueta.de("Todavía no se ha registrado ningún pago.", Etiqueta.Estilo.SEC));
		}
		for (Pago p : ps) {
			String ic = switch (p.getMetodoPago()) {
				case efectivo -> "dinero";
				case tarjeta -> "tarjeta";
				case transferencia -> "banco";
			};
			pagos.add(new FilaLista("#EXITO:" + ic, Fmt.eur(p.getImporte()),
					Taller.nombre(p.getMetodoPago()) + " · " + Fechas.media(p.getFechaPago()), null));
		}
		der.add(pagos);

		Tarjeta rel = new Tarjeta(new Disposicion.Pila(4));
		rel.add(titulo("Relacionado"));
		var c = f.getCita().getVehiculo().getPropietario();
		FilaLista fc = new FilaLista(Taller.iniciales(c), Taller.nombre(c), "Cliente · " + c.getTelefono(), null);
		fc.alClic(() -> Ctx.nav.abrir(new FichaCliente(c.getDni())));
		FilaLista fci = new FilaLista("#INFO:citas", "Cita " + t.id(f.getCita()), Comun.vehiculo(f.getCita()), null);
		fci.alClic(() -> Ctx.nav.abrir(new DetalleCita(t.id(f.getCita()))));
		rel.add(fc);
		rel.add(fci);
		der.add(rel);

		Papel papel = new Papel(f);
		JPanel fila = UI.panel(new java.awt.BorderLayout(20, 0));
		fila.add(papel, java.awt.BorderLayout.CENTER);
		JPanel derCont = UI.panel(new java.awt.BorderLayout());
		derCont.add(der, java.awt.BorderLayout.NORTH);
		derCont.setPreferredSize(new Dimension(340, 10));
		fila.add(derCont, java.awt.BorderLayout.EAST);
		cuerpo.add(fila);
	}

	/** Factura dibujada como una hoja de papel, escalada al ancho disponible. */
	private static final class Papel extends JComponent {
		private final Factura f;
		private int paginas = 1;

		Papel(Factura f) {
			this.f = f;
			BufferedImage img = new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB);
			Graphics2D g = img.createGraphics();
			LienzoGrafico l = new LienzoGrafico(g, -2);
			paginas = DocumentoFactura.dibujar(l, f, Comun.t());
			g.dispose();
		}

		private double escala() {
			return Math.min(1.25, Math.max(0.5, (getWidth() - 16) / Lienzo.ANCHO));
		}

		@Override
		public Dimension getPreferredSize() {
			double e = getWidth() > 0 ? escala() : 1.0;
			return new Dimension(480, (int) Math.ceil((paginas * (Lienzo.ALTO + LienzoGrafico.SEPARACION)) * e) + 16);
		}

		@Override
		public void setBounds(int x, int y, int w, int h) {
			int antes = getWidth();
			super.setBounds(x, y, w, h);
			if (antes != w) {
				SwingUtilities.invokeLater(this::revalidate);
			}
		}

		@Override
		protected void paintComponent(Graphics g0) {
			Graphics2D g = Tema.g2(g0);
			double e = escala();
			double ox = (getWidth() - Lienzo.ANCHO * e) / 2;
			for (int i = 0; i < paginas; i++) {
				double y = 6 + i * (Lienzo.ALTO + LienzoGrafico.SEPARACION) * e;
				for (int k = 4; k >= 1; k--) {
					g.setColor(Tema.alfa(java.awt.Color.BLACK, Tema.oscuro() ? 30 / k : 14 / k));
					g.fill(new RoundRectangle2D.Double(ox - k, y - k + 2, Lienzo.ANCHO * e + 2 * k, Lienzo.ALTO * e + 2 * k,
							6 + k, 6 + k));
				}
			}
			Graphics2D gp = (Graphics2D) g.create();
			gp.translate(ox, 6);
			gp.scale(e, e);
			gp.clip(new Rectangle2D.Double(0, 0, Lienzo.ANCHO, paginas * (Lienzo.ALTO + LienzoGrafico.SEPARACION)));
			DocumentoFactura.dibujar(new LienzoGrafico(gp, -1), f, Comun.t());
			gp.dispose();
			g.dispose();
		}
	}

	/** Barra fina de progreso de cobro. */
	private static final class BarraProgreso extends JComponent {
		private final double frac;
		private double prog;

		BarraProgreso(double frac) {
			this.frac = Math.max(0, Math.min(1, frac));
			taller.ui.Anim.animar(800, 100, t -> {
				prog = t;
				repaint();
			}, null, taller.ui.Anim::salida);
		}

		@Override
		public Dimension getPreferredSize() {
			return new Dimension(100, 10);
		}

		@Override
		protected void paintComponent(Graphics g0) {
			Graphics2D g = Tema.g2(g0);
			Tema.Paleta p = Tema.p();
			g.setColor(p.oscuro ? p.superficieHover : Tema.mezcla(p.fondo, p.borde, 0.5));
			g.fill(new RoundRectangle2D.Double(0, 2, getWidth(), 6, 6, 6));
			double w = getWidth() * frac * prog;
			if (w > 0.5) {
				g.setColor(p.exito);
				g.fill(new RoundRectangle2D.Double(0, 2, Math.max(6, w), 6, 6, 6));
			}
			g.dispose();
		}
	}

	// ------------------------------------------------------------------ acciones

	/** RF48 · Registrar un pago (sin superar lo pendiente). */
	static void dialogoPago(Factura f) {
		Taller t = Comun.t();
		double pend = t.pendiente(f);
		Campo importe = new Campo("Importe", Fmt.num(pend)).sufijo("€");
		Segmentado metodo = new Segmentado("Efectivo", "Tarjeta", "Transferencia").iconos("dinero", "tarjeta", "banco");
		metodo.seleccionar(1, false);
		Boton todo = Boton.fantasma("Todo lo pendiente", null).pequeno();
		todo.alClic(() -> importe.setText(Fmt.num(pend)));
		JPanel cuerpo = UI.pila(14, UI.fila(12, UI.anchoFijo(Form.campo("Importe", importe), 220),
				UI.pila(0, UI.espacio(1, 22), todo)), Form.campo("Método de pago", metodo),
				Form.nota("Pendiente: " + Fmt.eur(pend) + ". El pago se registra con fecha de hoy (" + Fechas.media(t.hoy())
						+ ") y no puede superar lo pendiente."));
		Dialogo.nuevo("Registrar pago", "Factura " + f.getNumero() + " · total " + Fmt.eur(f.getImporteTotal()))
				.icono("dinero", Tema.Tono.EXITO).contenido(cuerpo).ancho(520).secundario("Cancelar")
				.primario("Registrar", "check", () -> {
					double imp = Form.decimal(importe, "Importe");
					if (imp <= 0) {
						throw new ErrorNegocio("El importe debe ser mayor que 0 (regla 34 del modelo).");
					}
					MetodoPago m = switch (metodo.sel()) {
						case 0 -> MetodoPago.efectivo;
						case 1 -> MetodoPago.tarjeta;
						default -> MetodoPago.transferencia;
					};
					Ctx.servicio.registrarPago(f.getNumero(), imp, m);
					Factura ff = Comun.t().factura(f.getNumero());
					Toasts.exito("Pago registrado", Fmt.eur(imp) + (ff != null && ff.getEstadoPago() == EstadoPago.pagada
							? " · factura pagada por completo" : ""));
				}).mostrar();
	}

	/** RF50 · Imprimir con el diálogo del sistema (permite «Microsoft Print to PDF»). */
	static void imprimir(Factura f) {
		PrinterJob job = PrinterJob.getPrinterJob();
		job.setJobName("Factura " + f.getNumero());
		PageFormat pf = job.defaultPage();
		Paper papel = new Paper();
		papel.setSize(Lienzo.ANCHO, Lienzo.ALTO);
		papel.setImageableArea(0, 0, Lienzo.ANCHO, Lienzo.ALTO);
		pf.setPaper(papel);
		pf.setOrientation(PageFormat.PORTRAIT);
		Taller t = Comun.t();
		BufferedImage img = new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB);
		Graphics2D gc = img.createGraphics();
		int paginas = DocumentoFactura.dibujar(new LienzoGrafico(gc, -2), f, t);
		gc.dispose();
		Printable pr = (g, formato, indice) -> {
			if (indice >= paginas) {
				return Printable.NO_SUCH_PAGE;
			}
			Graphics2D g2 = (Graphics2D) g;
			double sx = formato.getImageableWidth() / Lienzo.ANCHO;
			double sy = formato.getImageableHeight() / Lienzo.ALTO;
			double s = Math.min(sx, sy);
			g2.translate(formato.getImageableX(), formato.getImageableY());
			g2.scale(s, s);
			DocumentoFactura.dibujar(new LienzoGrafico(g2, indice), f, t);
			return Printable.PAGE_EXISTS;
		};
		job.setPrintable(pr, job.validatePage(pf));
		if (job.printDialog()) {
			new Thread(() -> {
				try {
					job.print();
					SwingUtilities.invokeLater(() -> Toasts.exito("Factura enviada a la impresora", f.getNumero()));
				} catch (PrinterException e) {
					SwingUtilities.invokeLater(() -> Toasts.error("No se pudo imprimir", e.getMessage()));
				}
			}, "impresion").start();
		}
	}

	/** RF50 · Guardar la factura como PDF. */
	static void guardarPdf(Factura f) {
		File destino = Archivos.elegirDestino("Guardar factura en PDF", "Factura " + f.getNumero() + ".pdf", ".pdf");
		if (destino == null) {
			return;
		}
		try (OutputStream out = new FileOutputStream(destino)) {
			PdfSimple pdf = new PdfSimple("Factura " + f.getNumero());
			DocumentoFactura.dibujar(pdf, f, Comun.t());
			pdf.escribir(out);
			Toasts.exito("PDF guardado", destino.getName());
			try {
				if (java.awt.Desktop.isDesktopSupported()) {
					java.awt.Desktop.getDesktop().open(destino);
				}
			} catch (IOException | RuntimeException e) {
				// abrirlo es opcional
			}
		} catch (IOException e) {
			Toasts.error("No se pudo guardar el PDF", e.getMessage());
		}
	}
}
