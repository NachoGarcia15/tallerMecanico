package taller.ui.vistas;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.swing.JPanel;

import taller.modelo.Fmt;
import taller.modelo.Reglas;
import taller.modelo.Taller;
import taller.ui.Archivos;
import taller.ui.Boton;
import taller.ui.Campo;
import taller.ui.Ctx;
import taller.ui.Desplegable;
import taller.ui.Dialogo;
import taller.ui.FilaLista;
import taller.ui.Form;
import taller.ui.Interruptor;
import taller.ui.Kpi;
import taller.ui.Segmentado;
import taller.ui.Tabla;
import taller.ui.Tema;
import taller.ui.Toasts;
import taller.ui.UI;
import taller.ui.Vista;
import tallermecanico.Jefe;
import tallermecanico.Repuesto;
import tallermecanico.TipoRepuesto;

/** RF40 · RF41 · Almacén de repuestos. */
public class VistaAlmacen extends Vista {

	private final Campo busca = new Campo("Buscar por nombre o código").icono("buscar");
	private final Segmentado filtro = new Segmentado("Todos", "Bajo mínimos");
	private final Desplegable<TipoRepuesto> tipo;
	private final Tabla<Repuesto> tabla = new Tabla<>();

	public VistaAlmacen() {
		List<TipoRepuesto> tipos = new ArrayList<>();
		tipos.add(null);
		tipos.addAll(List.of(TipoRepuesto.values()));
		tipo = new Desplegable<>(tipos, x -> x == null ? "Todos los tipos" : Taller.nombreTipo(x));
		tabla.col("Repuesto", 0, Tabla.Tipo.DOBLE, r -> new String[] { r.getNombre(), r.getCodigoReferencia() })
				.col("Tipo", 150, Tabla.Tipo.TEXTO, r -> Taller.nombreTipo(r.getTipo()))
				.col("Precio", 110, Tabla.Tipo.MONEDA, Repuesto::getPrecioUnitario)
				.col("Stock", 200, Tabla.Tipo.BARRA, r -> {
					double ref = Math.max(Math.max(1, r.getStockMinimo() * 3), r.getStock());
					return new Tabla.Barra(r.getStock() / ref, r.getStock() + " / mín. " + r.getStockMinimo(),
							r.getStock() == 0 ? Tema.Tono.PELIGRO : r.isBajoMinimos() ? Tema.Tono.AVISO : Tema.Tono.EXITO);
				})
				.col("Reservadas", 110, Tabla.Tipo.NUMERO, r -> Integer.toString(r.getUnidadesComprometidas()))
				.col("Estado", 140, Tabla.Tipo.CHIP, Comun::chipStock)
				.alClic(r -> Ctx.nav.abrir(new FichaRepuesto(r.getCodigoReferencia())))
				.vacio("No hay repuestos", "Da de alta repuestos o cambia el filtro.");
		busca.alCambiar(this::filtrar);
		filtro.alCambiar(i -> filtrar());
		tipo.alCambiar(this::filtrar);
	}

	@Override
	public String titulo() {
		return "Almacén";
	}

	@Override
	public String seccion() {
		return "almacen";
	}

	@Override
	protected void construir() {
		Taller t = Comun.t();
		Boton csv = Boton.secundario("Exportar CSV", "descargar");
		csv.alClic(this::exportar);
		Boton nuevo = Boton.primario("Nuevo repuesto", "mas");
		nuevo.alClic(VistaAlmacen::dialogoAlta);
		cuerpo.add(cabecera("Almacén", "Stock de repuestos, reservas y avisos de mínimos.", csv, nuevo));
		int unidades = 0, bajo = 0;
		double valor = 0;
		for (Repuesto r : t.repuestos()) {
			unidades += r.getStock();
			valor += r.getStock() * r.getPrecioUnitario();
			bajo += r.isBajoMinimos() ? 1 : 0;
		}
		boolean anim = primeraVez;
		cuerpo.add(UI.rejilla(4, 16,
				new Kpi("Referencias", t.repuestos().size(), v -> Fmt.ent(Math.round(v)), "caja", Tema.Tono.INFO, null)
						.animar(anim),
				new Kpi("Unidades en stock", unidades, v -> Fmt.ent(Math.round(v)), "capas", Tema.Tono.ACENTO, null)
						.animar(anim),
				new Kpi("Valor del inventario", valor, Fmt::eur, "euro", Tema.Tono.VIOLETA, "A precio de venta").animar(anim),
				new Kpi("Bajo mínimos", bajo, v -> Fmt.ent(Math.round(v)), "alerta",
						bajo > 0 ? Tema.Tono.AVISO : Tema.Tono.EXITO, bajo > 0 ? "Conviene reponer" : "Todo en orden")
						.animar(anim)));
		filtro.setOpciones("Todos · " + t.repuestos().size(), "Bajo mínimos · " + bajo);
		cuerpo.add(UI.fila(14, UI.anchoFijo(busca, 320), UI.anchoFijo(tipo, 220), UI.hueco(), filtro));
		cuerpo.add(enTarjeta(tabla));
		filtrar();
	}

	private List<Repuesto> visibles() {
		List<Repuesto> r = new ArrayList<>();
		for (Repuesto x : Comun.t().repuestos()) {
			if (filtro.sel() == 1 && !x.isBajoMinimos()) {
				continue;
			}
			if (tipo.sel() != null && x.getTipo() != tipo.sel()) {
				continue;
			}
			if (Comun.coincide(busca.valor(), x.getNombre(), x.getCodigoReferencia(), Taller.nombreTipo(x.getTipo()))) {
				r.add(x);
			}
		}
		return r;
	}

	private void filtrar() {
		tabla.datos(visibles());
		cuerpo.revalidate();
		cuerpo.repaint();
	}

	private void exportar() {
		List<String[]> filas = new ArrayList<>();
		filas.add(new String[] { "Código", "Nombre", "Tipo", "Precio (€)", "Stock", "Mínimo", "Reservadas",
				"Disponibles", "Bajo mínimos" });
		for (Repuesto r : visibles()) {
			filas.add(new String[] { r.getCodigoReferencia(), r.getNombre(), Taller.nombreTipo(r.getTipo()),
					Archivos.num(r.getPrecioUnitario()), Integer.toString(r.getStock()),
					Integer.toString(r.getStockMinimo()), Integer.toString(r.getUnidadesComprometidas()),
					Integer.toString(Reglas.disponibles(r)), r.isBajoMinimos() ? "Sí" : "No" });
		}
		Archivos.exportarCsv("almacen", filas);
	}

	/** RF40 · Alta de repuesto, con los jefes que recibirán sus alertas. */
	public static void dialogoAlta() {
		Taller t = Comun.t();
		Campo cod = new Campo("REF-XXX-011");
		Desplegable<TipoRepuesto> tipo = new Desplegable<>(List.of(TipoRepuesto.values()), Taller::nombreTipo);
		Campo nombre = new Campo("Nombre del repuesto");
		Campo precio = new Campo("0,00").sufijo("€");
		Campo stock = new Campo("0", "0").sufijo("ud.");
		Campo minimo = new Campo("0", "2").sufijo("ud.");
		JPanel cuerpo = UI.pila(14, UI.rejilla(2, 14, Form.campo("Código de referencia", cod), Form.campo("Tipo", tipo)),
				Form.campo("Nombre", nombre),
				UI.rejilla(3, 14, Form.campo("Precio unitario", precio), Form.campo("Stock inicial", stock),
						Form.campo("Stock mínimo", minimo)));
		Map<Jefe, Interruptor> sus = new LinkedHashMap<>();
		if (!t.jefes().isEmpty()) {
			cuerpo.add(Form.seccion("Avisar a (alertas de stock)"));
			for (Jefe j : t.jefes()) {
				Interruptor in = new Interruptor(true);
				sus.put(j, in);
				cuerpo.add(new FilaLista(Taller.iniciales(j), Taller.nombre(j), "Jefe de taller", in));
			}
		}
		Dialogo.nuevo("Nuevo repuesto", "Añade una referencia al almacén.").icono("caja", Tema.Tono.ACENTO)
				.contenido(cuerpo).ancho(620).secundario("Cancelar").primario("Dar de alta", "check", () -> {
					List<String> dnis = new ArrayList<>();
					for (Map.Entry<Jefe, Interruptor> e : sus.entrySet()) {
						if (e.getValue().activo()) {
							dnis.add(e.getKey().getDni());
						}
					}
					Ctx.servicio.altaRepuesto(cod.valor(), Form.eleccion(tipo, "el tipo"), Form.texto(nombre, "Nombre", true),
							Form.decimal(precio, "Precio"), Form.entero(stock, "Stock inicial"),
							Form.entero(minimo, "Stock mínimo"), dnis);
					Toasts.exito("Repuesto dado de alta", nombre.valor());
				}).mostrar();
	}
}
