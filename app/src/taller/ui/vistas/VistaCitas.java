package taller.ui.vistas;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import taller.modelo.Fechas;
import taller.modelo.Taller;
import taller.ui.Archivos;
import taller.ui.Boton;
import taller.ui.Campo;
import taller.ui.Ctx;
import taller.ui.Segmentado;
import taller.ui.Tabla;
import taller.ui.UI;
import taller.ui.Vista;
import tallermecanico.Cita;
import tallermecanico.Factura;

/** RF27 · Listado de citas filtrable por estado y texto. */
public class VistaCitas extends Vista {

	private final Campo busca = new Campo("Buscar por cita, matrícula, cliente o motivo").icono("buscar");
	private final Segmentado filtro = new Segmentado("Todas", "Programadas", "En curso", "Completadas", "Canceladas");
	private final Tabla<Cita> tabla = new Tabla<>();

	public VistaCitas() {
		Taller t = Comun.t();
		tabla.col("Cita", 0, Tabla.Tipo.DOBLE, c -> new String[] { t.id(c),
				c.getMotivo() == null || c.getMotivo().isEmpty() ? "Sin motivo indicado" : c.getMotivo() })
				.col("Vehículo", 0, Tabla.Tipo.DOBLE,
						c -> new String[] { c.getVehiculo().getMatricula() + " · " + Taller.modelo(c.getVehiculo()),
								Taller.nombre(c.getVehiculo().getPropietario()) })
				.col("Zona", 130, Tabla.Tipo.TEXTO, c -> c.getZona().getCodigo())
				.col("Fechas", 220, Tabla.Tipo.DOBLE,
						c -> new String[] { Comun.rango(c), Comun.cuando(c) })
				.col("Estado", 130, Tabla.Tipo.CHIP, Comun::chip)
				.col("Importe", 120, Tabla.Tipo.MONEDA, c -> c.getFactura() != null ? c.getFactura().getImporteTotal()
						: t.baseEstimada(c))
				.alClic(c -> Ctx.nav.abrir(new DetalleCita(t.id(c))))
				.vacio("No hay citas", "Prueba con otro filtro o crea una cita nueva.");
		busca.alCambiar(this::filtrar);
		filtro.alCambiar(i -> filtrar());
	}

	@Override
	public String titulo() {
		return "Citas";
	}

	@Override
	public String seccion() {
		return "citas";
	}

	@Override
	protected void construir() {
		Boton csv = Boton.secundario("Exportar CSV", "descargar");
		csv.alClic(this::exportar);
		Boton agenda = Boton.secundario("Ver agenda", "agenda");
		agenda.alClic(() -> Ctx.nav.seccion("agenda"));
		Boton nueva = Boton.primario("Nueva cita", "calendarioMas");
		nueva.alClic(() -> AsistenteCita.abrir(null, null, null));
		Taller t = Comun.t();
		long[] n = new long[4];
		for (Cita c : t.citas()) {
			n[c.estaProgramada() ? 0 : c.estaEnCurso() ? 1 : c.estaCompletada() ? 2 : 3]++;
		}
		filtro.setOpciones("Todas · " + t.citas().size(), "Programadas · " + n[0], "En curso · " + n[1],
				"Completadas · " + n[2], "Canceladas · " + n[3]);
		cuerpo.add(cabecera("Citas", "Todas las visitas al taller y su estado.", csv, agenda, nueva));
		cuerpo.add(UI.fila(14, UI.anchoFijo(busca, 380), UI.hueco(), filtro));
		cuerpo.add(enTarjeta(tabla));
		filtrar();
	}

	private List<Cita> visibles() {
		Taller t = Comun.t();
		List<Cita> r = new ArrayList<>();
		int f = filtro.sel();
		for (Cita c : t.citas()) {
			boolean ok = switch (f) {
				case 1 -> c.estaProgramada();
				case 2 -> c.estaEnCurso();
				case 3 -> c.estaCompletada();
				case 4 -> c.estaCancelada();
				default -> true;
			};
			Factura fa = c.getFactura();
			if (ok && Comun.coincide(busca.valor(), t.id(c), c.getMotivo(), c.getVehiculo().getMatricula(),
					Taller.modelo(c.getVehiculo()), Taller.nombre(c.getVehiculo().getPropietario()),
					c.getZona().getCodigo(), fa == null ? null : fa.getNumero())) {
				r.add(c);
			}
		}
		r.sort(Comparator.comparingInt((Cita c) -> orden(c)).thenComparing(Comparator.comparingInt(Cita::getInicio)
				.reversed()));
		return r;
	}

	private static int orden(Cita c) {
		return c.estaEnCurso() ? 0 : c.estaProgramada() ? 1 : c.estaCompletada() ? 2 : 3;
	}

	private void filtrar() {
		tabla.datos(visibles());
		cuerpo.revalidate();
		cuerpo.repaint();
	}

	private void exportar() {
		Taller t = Comun.t();
		List<String[]> filas = new ArrayList<>();
		filas.add(new String[] { "Cita", "Estado", "Motivo", "Matrícula", "Vehículo", "Cliente", "DNI cliente", "Zona",
				"Día inicio", "Día fin", "Fecha inicio", "Fecha fin", "Intervenciones", "Importe estimado (€)", "Factura" });
		for (Cita c : visibles()) {
			filas.add(new String[] { t.id(c), Taller.estado(c), c.getMotivo(), c.getVehiculo().getMatricula(),
					Taller.modelo(c.getVehiculo()), Taller.nombre(c.getVehiculo().getPropietario()),
					c.getVehiculo().getPropietario().getDni(), c.getZona().getCodigo(), Integer.toString(c.getInicio()),
					Integer.toString(c.getFinEstimado()), Fechas.numerica(c.getInicio()), Fechas.numerica(c.getFinEstimado()),
					Integer.toString(t.intervencionesDe(c).size()), Archivos.num(t.baseEstimada(c)),
					c.getFactura() == null ? "" : c.getFactura().getNumero() });
		}
		Archivos.exportarCsv("citas", filas);
	}
}
