package taller.ui.vistas;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import javax.swing.JPanel;

import taller.modelo.ErrorNegocio;
import taller.modelo.Fechas;
import taller.modelo.Fmt;
import taller.modelo.LineasFactura;
import taller.modelo.Taller;
import taller.ui.Archivos;
import taller.ui.Boton;
import taller.ui.Campo;
import taller.ui.Chip;
import taller.ui.Ctx;
import taller.ui.Dialogo;
import taller.ui.Disposicion;
import taller.ui.EstadoVacio;
import taller.ui.Etiqueta;
import taller.ui.FilaLista;
import taller.ui.Form;
import taller.ui.Kpi;
import taller.ui.Segmentado;
import taller.ui.Tabla;
import taller.ui.Tarjeta;
import taller.ui.Tema;
import taller.ui.Toasts;
import taller.ui.UI;
import taller.ui.Vista;
import tallermecanico.Cita;
import tallermecanico.Cliente;
import tallermecanico.EstadoPago;
import tallermecanico.Factura;

/** RF46 · RF47 · RF51 · Facturación: emisión, listado, morosos y vencidas. */
public class VistaFacturas extends Vista {

	private final Campo busca = new Campo("Buscar por número, cliente o cita").icono("buscar");
	private final Segmentado filtro = new Segmentado("Todas", "Pendientes", "Pagadas", "Vencidas y morosos");
	private final Tabla<Factura> tabla = new Tabla<>();

	public VistaFacturas() {
		Taller t = Comun.t();
		tabla.col("Factura", 0, Tabla.Tipo.DOBLE, f -> new String[] { f.getNumero(),
				Taller.nombre(f.getCita().getVehiculo().getPropietario()) })
				.col("Emisión", 190, Tabla.Tipo.DOBLE, f -> new String[] { Fechas.media(f.getFechaEmision()),
						Fmt.capitalizar(Fechas.relativa(f.getFechaEmision(), t.hoy())) })
				.col("Cita", 0, Tabla.Tipo.DOBLE, f -> new String[] { t.id(f.getCita()), Comun.vehiculo(f.getCita()) })
				.col("Total", 120, Tabla.Tipo.MONEDA, Factura::getImporteTotal)
				.col("Pendiente", 120, Tabla.Tipo.MONEDA, t::pendiente)
				.col("Estado", 190, Tabla.Tipo.CHIP, Comun::chip)
				.alClic(f -> Ctx.nav.abrir(new DetalleFactura(f.getNumero())))
				.vacio("No hay facturas", "Las facturas se emiten desde las citas completadas.");
		busca.alCambiar(this::filtrar);
		filtro.alCambiar(i -> refrescar());
	}

	@Override
	public String titulo() {
		return "Facturación";
	}

	@Override
	public String seccion() {
		return "facturacion";
	}

	@Override
	protected void construir() {
		Taller t = Comun.t();
		Boton csv = Boton.secundario("Exportar CSV", "descargar");
		csv.alClic(this::exportar);
		cuerpo.add(cabecera("Facturación", "Facturas emitidas, cobros y clientes morosos.", csv));
		double facturado = 0, cobrado = 0, pendiente = 0;
		int vencidas = 0;
		for (Factura f : t.facturas()) {
			facturado += f.getImporteTotal();
			cobrado += f.getTotalPagado();
			pendiente += t.pendiente(f);
			if (f.getEstadoPago() != EstadoPago.pagada && t.vencida(f)) {
				vencidas++;
			}
		}
		boolean anim = primeraVez;
		cuerpo.add(UI.rejilla(4, 16,
				new Kpi("Facturado", facturado, Fmt::eur, "facturas", Tema.Tono.INFO,
						Fmt.plural(t.facturas().size(), "factura", "facturas")).animar(anim),
				new Kpi("Cobrado", cobrado, Fmt::eur, "checkCirculo", Tema.Tono.EXITO, null).animar(anim),
				new Kpi("Pendiente de cobro", pendiente, Fmt::eur, "euro", Tema.Tono.AVISO, null).animar(anim),
				new Kpi("Facturas vencidas", vencidas, v -> Fmt.ent(Math.round(v)), "alerta",
						vencidas > 0 ? Tema.Tono.PELIGRO : Tema.Tono.EXITO, "Más de 30 días sin pagar").animar(anim)));

		List<Cita> sin = t.citasSinFacturar();
		if (!sin.isEmpty()) {
			Tarjeta porFacturar = new Tarjeta(new Disposicion.Pila(6));
			porFacturar.add(titulo("Citas completadas por facturar · " + sin.size()));
			for (Cita c : sin) {
				Boton b = Boton.suave("Emitir factura", "facturas").pequeno();
				String id = t.id(c);
				b.alClic(() -> dialogoEmitir(id));
				FilaLista f = new FilaLista("#VIOLETA:facturas", "Cita " + id + " · " + Comun.vehiculo(c),
						Taller.nombre(c.getVehiculo().getPropietario()) + " · salida " + Fechas.corta(c.getFinEstimado())
								+ " · base estimada " + Fmt.eur(t.baseEstimada(c)), b);
				f.alClic(() -> Ctx.nav.abrir(new DetalleCita(id)));
				porFacturar.add(f);
			}
			cuerpo.add(porFacturar);
		}

		int nPend = (int) t.facturas().stream().filter(f -> f.getEstadoPago() != EstadoPago.pagada).count();
		filtro.setOpciones("Todas · " + t.facturas().size(), "Pendientes · " + nPend,
				"Pagadas · " + (t.facturas().size() - nPend), "Vencidas y morosos · " + vencidas);
		cuerpo.add(UI.fila(14, UI.anchoFijo(busca, 340), UI.hueco(), filtro));
		if (filtro.sel() == 3) {
			construirMorosos(t);
		}
		cuerpo.add(enTarjeta(tabla));
		filtrar();
	}

	private void construirMorosos(Taller t) {
		List<Cliente> morosos = t.morosos();
		Tarjeta tar = new Tarjeta(new Disposicion.Pila(6));
		tar.add(titulo("Clientes morosos · " + morosos.size()));
		tar.add(Etiqueta.de("Un cliente es moroso si tiene alguna factura sin pagar emitida hace más de 30 días.",
				Etiqueta.Estilo.PEQUENA));
		if (morosos.isEmpty()) {
			tar.add(new EstadoVacio("checkCirculo", "Sin morosos", "Todos los clientes están al día."));
		}
		for (Cliente c : morosos) {
			FilaLista f = new FilaLista(Taller.iniciales(c), Taller.nombre(c),
					c.getTelefono() + " · " + Fmt.plural(t.facturasPendientesDe(c).size(), "factura pendiente",
							"facturas pendientes"),
					UI.fila(12, FilaLista.valor(Fmt.eur(t.pendienteDe(c)), "pendiente"), new Chip("Moroso", Tema.Tono.PELIGRO)));
			f.alClic(() -> Ctx.nav.abrir(new FichaCliente(c.getDni())));
			tar.add(f);
		}
		cuerpo.add(tar);
		cuerpo.add(titulo("Facturas vencidas"));
	}

	private List<Factura> visibles() {
		Taller t = Comun.t();
		List<Factura> r = new ArrayList<>();
		for (Factura f : t.facturas()) {
			boolean ok = switch (filtro.sel()) {
				case 1 -> f.getEstadoPago() != EstadoPago.pagada;
				case 2 -> f.getEstadoPago() == EstadoPago.pagada;
				case 3 -> f.getEstadoPago() != EstadoPago.pagada && t.vencida(f);
				default -> true;
			};
			if (ok && Comun.coincide(busca.valor(), f.getNumero(), Taller.nombre(f.getCita().getVehiculo().getPropietario()),
					t.id(f.getCita()), f.getCita().getVehiculo().getMatricula())) {
				r.add(f);
			}
		}
		r.sort(Comparator.comparingInt(Factura::getFechaEmision).reversed());
		return r;
	}

	private void filtrar() {
		tabla.datos(visibles());
		cuerpo.revalidate();
		cuerpo.repaint();
	}

	private void exportar() {
		Taller t = Comun.t();
		List<String[]> filas = new ArrayList<>();
		filas.add(new String[] { "Número", "Fecha emisión", "Cliente", "DNI", "Cita", "Matrícula", "Base (€)", "IVA (%)",
				"Total (€)", "Pagado (€)", "Pendiente (€)", "Estado", "Vencida" });
		for (Factura f : visibles()) {
			Cliente c = f.getCita().getVehiculo().getPropietario();
			filas.add(new String[] { f.getNumero(), Fechas.numerica(f.getFechaEmision()), Taller.nombre(c), c.getDni(),
					t.id(f.getCita()), f.getCita().getVehiculo().getMatricula(), Archivos.num(f.getBaseImponible()),
					Archivos.num(f.getIva()), Archivos.num(f.getImporteTotal()), Archivos.num(f.getTotalPagado()),
					Archivos.num(t.pendiente(f)), Taller.nombre(f.getEstadoPago()),
					f.getEstadoPago() != EstadoPago.pagada && t.vencida(f) ? "Sí" : "No" });
		}
		Archivos.exportarCsv("facturas", filas);
	}

	/** RF46 · Emitir la factura de una cita completada (número automático, IVA editable). */
	public static void dialogoEmitir(String citaId) {
		Taller t = Comun.t();
		Cita c = t.cita(citaId);
		if (c == null) {
			return;
		}
		Campo iva = new Campo("21", "21").sufijo("%");
		JPanel lineas = UI.pila(6);
		for (LineasFactura.Linea l : LineasFactura.de(t, c)) {
			lineas.add(DetalleCita.linea(l.concepto() + (l.detalle() == null || l.detalle().isEmpty() ? "" : " · " + l.detalle()),
					Fmt.eur(l.importe()), false));
		}
		double base = t.baseEstimada(c);
		Etiqueta ivaTxt = Etiqueta.de("", Etiqueta.Estilo.CUERPO);
		Etiqueta total = Etiqueta.de("", Etiqueta.Estilo.NUMERO);
		Runnable calc = () -> {
			try {
				double p = Fmt.parseDecimal(iva.valor());
				ivaTxt.setText("IVA " + Fmt.num(p) + " %: " + Fmt.eur(base * p / 100));
				total.setText(Fmt.eur(base * (1 + p / 100)));
			} catch (RuntimeException e) {
				ivaTxt.setText("Escribe un porcentaje de IVA");
				total.setText("—");
			}
		};
		iva.alCambiar(calc);
		calc.run();
		Tarjeta tot = new Tarjeta(new Disposicion.Pila(4));
		tot.padding(14, 16, 14, 16).fondo(() -> Tema.p().acentoSuave);
		tot.add(Etiqueta.de("Base imponible: " + Fmt.eur(base), Etiqueta.Estilo.CUERPO));
		tot.add(ivaTxt);
		tot.add(Etiqueta.de("Total de la factura", Etiqueta.Estilo.MAYUS));
		tot.add(total);
		String num = Ctx.servicio.siguienteNumeroFactura();
		boolean pronto = t.hoy() <= c.getFinEstimado();
		JPanel cuerpo = UI.pila(14, Form.seccion("Conceptos"), lineas, UI.anchoFijo(Form.campo("IVA", iva), 160), tot,
				Form.nota("Número " + num + " · fecha de emisión: hoy, " + Fechas.media(t.hoy()) + "."
						+ (pronto ? " Atención: la factura debe emitirse después de la salida estimada ("
								+ Fechas.corta(c.getFinEstimado()) + "). Avanza el reloj antes de emitirla." : "")));
		Dialogo.nuevo("Emitir factura", "Cita " + citaId + " · " + Taller.nombre(c.getVehiculo().getPropietario()))
				.icono("facturas", Tema.Tono.VIOLETA).contenido(cuerpo).ancho(600).secundario("Cancelar")
				.primario("Emitir " + num, "check", () -> {
					double p;
					try {
						p = Fmt.parseDecimal(iva.valor());
					} catch (NumberFormatException e) {
						throw new ErrorNegocio("Escribe un IVA válido (por ejemplo 21).");
					}
					String n = Ctx.servicio.emitirFactura(citaId, p);
					Toasts.exito("Factura " + n + " emitida", null);
					javax.swing.SwingUtilities.invokeLater(() -> Ctx.nav.abrir(new DetalleFactura(n)));
				}).mostrar();
	}
}
