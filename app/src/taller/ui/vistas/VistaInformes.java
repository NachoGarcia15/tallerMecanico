package taller.ui.vistas;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;


import taller.modelo.Fechas;
import taller.modelo.Fmt;
import taller.modelo.Taller;
import taller.ui.Archivos;
import taller.ui.Boton;
import taller.ui.Disposicion;
import taller.ui.EstadoVacio;
import taller.ui.Etiqueta;
import taller.ui.Graficos;
import taller.ui.Kpi;
import taller.ui.Segmentado;
import taller.ui.Tarjeta;
import taller.ui.Tema;
import taller.ui.UI;
import taller.ui.Vista;
import tallermecanico.Cita;
import tallermecanico.Factura;
import tallermecanico.Intervencion;
import tallermecanico.IntervencionMecanico;
import tallermecanico.Lavado;
import tallermecanico.Mecanico;
import tallermecanico.Pago;
import tallermecanico.Reparacion;
import tallermecanico.Revision;

/** RF52 · RF53 · Informes con gráficos animados y exportación. */
public class VistaInformes extends Vista {

	private final Segmentado periodo = new Segmentado("4 semanas", "12 semanas", "Todo");

	public VistaInformes() {
		periodo.seleccionar(1, false);
		periodo.alCambiar(i -> {
			primeraVez = true;
			refrescar();
		});
	}

	@Override
	public String titulo() {
		return "Informes";
	}

	@Override
	public String seccion() {
		return "informes";
	}

	private int desde() {
		int hoy = Comun.hoy();
		return switch (periodo.sel()) {
			case 0 -> Math.max(0, hoy - 27);
			case 1 -> Math.max(0, hoy - 83);
			default -> 0;
		};
	}

	private record Cubeta(int ini, int fin) {
	}

	private List<Cubeta> cubetas() {
		int hoy = Comun.hoy(), d = desde();
		int total = hoy - d + 1;
		int paso = total <= 16 * 7 ? 7 : total <= 32 * 7 ? 14 : 30;
		List<Cubeta> r = new ArrayList<>();
		int fin = hoy + 1;
		while (fin > d) {
			int ini = Math.max(d, fin - paso);
			r.add(0, new Cubeta(ini, fin));
			fin = ini;
		}
		return r;
	}

	@Override
	protected void construir() {
		Taller t = Comun.t();
		int d = desde(), hoy = t.hoy();
		Boton csv = Boton.secundario("Exportar datos", "descargar");
		csv.alClic(this::exportar);
		cuerpo.add(cabecera("Informes", "Del " + Fechas.media(d) + " al " + Fechas.media(hoy) + ".", periodo, csv));

		// datos del periodo
		double facturado = 0, cobrado = 0;
		for (Factura f : t.facturas()) {
			if (f.getFechaEmision() >= d) {
				facturado += f.getImporteTotal();
			}
			for (Pago p : t.pagosDe(f)) {
				if (p.getFechaPago() >= d) {
					cobrado += p.getImporte();
				}
			}
		}
		List<Cita> citas = new ArrayList<>();
		for (Cita c : t.citas()) {
			if (c.getInicio() >= d && c.getInicio() <= hoy || c.getFinEstimado() > d && c.getInicio() <= hoy) {
				citas.add(c);
			}
		}
		long completadas = citas.stream().filter(Cita::estaCompletada).count();
		Map<Mecanico, Double> horas = new LinkedHashMap<>();
		for (Mecanico m : t.mecanicos()) {
			horas.put(m, 0.0);
		}
		int[] porTipo = new int[3];
		double horasTot = 0;
		for (Cita c : citas) {
			for (Intervencion i : t.intervencionesDe(c)) {
				porTipo[i instanceof Revision ? 0 : i instanceof Reparacion ? 1 : 2]++;
				for (IntervencionMecanico im : t.asignacionesDe(i)) {
					horas.merge(im.getMecanico(), im.getHorasTrabajadas(), Double::sum);
					horasTot += im.getHorasTrabajadas();
				}
			}
		}
		boolean anim = primeraVez;
		cuerpo.add(UI.rejilla(4, 16,
				new Kpi("Facturado", facturado, Fmt::eur, "facturas", Tema.Tono.INFO, "Facturas emitidas en el periodo")
						.animar(anim),
				new Kpi("Cobrado", cobrado, Fmt::eur, "checkCirculo", Tema.Tono.EXITO, "Pagos recibidos en el periodo")
						.animar(anim),
				new Kpi("Citas completadas", completadas, v -> Fmt.ent(Math.round(v)), "citas", Tema.Tono.ACENTO,
						"de " + citas.size() + " en el periodo").animar(anim),
				new Kpi("Horas de mecánico", horasTot, Fmt::horas, "reloj", Tema.Tono.VIOLETA, "En las citas del periodo")
						.animar(anim)));

		// facturación por semana
		List<String> etq = new ArrayList<>(), sub = new ArrayList<>();
		List<double[]> vals = new ArrayList<>();
		for (Cubeta cb : cubetas()) {
			double cob = 0, pen = 0;
			for (Factura f : t.facturas()) {
				if (f.getFechaEmision() >= cb.ini && f.getFechaEmision() < cb.fin) {
					cob += f.getTotalPagado();
					pen += t.pendiente(f);
				}
			}
			etq.add(Fechas.reales() ? Fechas.fecha(cb.ini).getDayOfMonth() + " " + Fechas.mesCorto(cb.ini) : "Día " + cb.ini);
			sub.add(null);
			vals.add(new double[] { cob, pen });
		}
		Tarjeta fact = new Tarjeta(new Disposicion.Pila(10));
		List<Cubeta> cbs = cubetas();
		int paso = cbs.size() > 1 ? cbs.get(cbs.size() - 1).fin - cbs.get(cbs.size() - 1).ini : 7;
		String unidad = paso <= 7 ? "semana" : paso <= 14 ? "quincena" : "mes";
		fact.add(titulo("Facturación por " + unidad));
		fact.add(Etiqueta.de("Importe de las facturas emitidas cada " + unidad
				+ ", separado en lo ya cobrado y lo pendiente. Pasa el ratón por las columnas para ver el detalle.",
				Etiqueta.Estilo.PEQUENA));
		boolean hayFact = vals.stream().anyMatch(v -> v[0] + v[1] > 0);
		if (hayFact) {
			fact.add(new Graficos.Columnas(etq, sub, vals, new String[] { "Cobrado", "Pendiente" }, Fmt::eur,
					v -> v >= 1000 ? Fmt.ent(Math.round(v / 1000)) + " mil €" : Fmt.ent(Math.round(v)) + " €").alto(280));
		} else {
			fact.add(new EstadoVacio("informes", "Sin facturación", "No hay facturas en este periodo."));
		}
		cuerpo.add(fact);

		// citas por estado + intervenciones por tipo
		long[] est = new long[4];
		for (Cita c : citas) {
			est[c.estaProgramada() ? 0 : c.estaEnCurso() ? 1 : c.estaCompletada() ? 2 : 3]++;
		}
		Tarjeta estados = new Tarjeta(new Disposicion.Pila(10));
		estados.add(titulo("Citas por estado"));
		estados.add(new Graficos.BarrasH(List.of(
				new Graficos.BarrasH.Fila("Programadas", est[0], Long.toString(est[0]), Tema.Tono.INFO.fuerte()),
				new Graficos.BarrasH.Fila("En curso", est[1], Long.toString(est[1]), Tema.Tono.ACENTO.fuerte()),
				new Graficos.BarrasH.Fila("Completadas", est[2], Long.toString(est[2]), Tema.Tono.EXITO.fuerte()),
				new Graficos.BarrasH.Fila("Canceladas", est[3], Long.toString(est[3]), Tema.Tono.NEUTRO.fuerte())))
				.anchoEtiqueta(110));
		Tarjeta tipos = new Tarjeta(new Disposicion.Pila(10));
		tipos.add(titulo("Intervenciones por tipo"));
		double lavados = 0;
		for (Cita c : citas) {
			for (Intervencion i : t.intervencionesDe(c)) {
				if (i instanceof Lavado l) {
					lavados += l.getCosteTotal();
				}
			}
		}
		tipos.add(new Graficos.BarrasH(List.of(
				new Graficos.BarrasH.Fila("Revisiones", porTipo[0], Integer.toString(porTipo[0]), Graficos.serie(0)),
				new Graficos.BarrasH.Fila("Reparaciones", porTipo[1], Integer.toString(porTipo[1]), Graficos.serie(0)),
				new Graficos.BarrasH.Fila("Lavados", porTipo[2], Integer.toString(porTipo[2]), Graficos.serie(0))))
				.anchoEtiqueta(110));
		tipos.add(Etiqueta.de("Los lavados del periodo suman " + Fmt.eur(lavados) + " con sus extras.",
				Etiqueta.Estilo.PEQUENA));
		cuerpo.add(UI.rejilla(2, 18, estados, tipos));

		// mecánicos con más horas
		List<Map.Entry<Mecanico, Double>> orden = new ArrayList<>(horas.entrySet());
		orden.sort((a, b) -> Double.compare(b.getValue(), a.getValue()));
		List<Graficos.BarrasH.Fila> filas = new ArrayList<>();
		for (Map.Entry<Mecanico, Double> e : orden) {
			filas.add(new Graficos.BarrasH.Fila(Taller.nombre(e.getKey()) + " · " + Taller.nombreTipo(e.getKey().getEspecialidad()),
					e.getValue(), Fmt.horas(e.getValue()), Graficos.serie(0)));
		}
		Tarjeta mec = new Tarjeta(new Disposicion.Pila(10));
		mec.add(titulo("Mecánicos con más horas"));
		if (filas.isEmpty()) {
			mec.add(new EstadoVacio("personal", "Sin mecánicos", "Da de alta mecánicos para ver su actividad."));
		} else {
			mec.add(new Graficos.BarrasH(filas).anchoEtiqueta(260));
		}
		cuerpo.add(mec);
	}

	private void exportar() {
		Taller t = Comun.t();
		List<String[]> filas = new ArrayList<>();
		filas.add(new String[] { "Desde", "Hasta", "Facturado (€)", "Cobrado de esas facturas (€)", "Pendiente (€)",
				"Facturas" });
		for (Cubeta cb : cubetas()) {
			double tot = 0, cob = 0, pen = 0;
			int n = 0;
			for (Factura f : t.facturas()) {
				if (f.getFechaEmision() >= cb.ini && f.getFechaEmision() < cb.fin) {
					tot += f.getImporteTotal();
					cob += f.getTotalPagado();
					pen += t.pendiente(f);
					n++;
				}
			}
			filas.add(new String[] { Fechas.numerica(cb.ini), Fechas.numerica(cb.fin - 1), Archivos.num(tot),
					Archivos.num(cob), Archivos.num(pen), Integer.toString(n) });
		}
		Archivos.exportarCsv("informe-facturacion", filas);
	}
}
