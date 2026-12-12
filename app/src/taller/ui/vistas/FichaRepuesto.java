package taller.ui.vistas;

import java.util.ArrayList;
import java.util.List;

import javax.swing.JPanel;

import taller.modelo.ErrorNegocio;
import taller.modelo.Fmt;
import taller.modelo.Reglas;
import taller.modelo.Taller;
import taller.ui.Boton;
import taller.ui.Campo;
import taller.ui.Chip;
import taller.ui.Ctx;
import taller.ui.Dialogo;
import taller.ui.Disposicion;
import taller.ui.Etiqueta;
import taller.ui.FilaLista;
import taller.ui.Form;
import taller.ui.Interruptor;
import taller.ui.Kpi;
import taller.ui.Tabla;
import taller.ui.Tarjeta;
import taller.ui.Tema;
import taller.ui.Toasts;
import taller.ui.UI;
import taller.ui.Vista;
import tallermecanico.DetalleRepuesto;
import tallermecanico.EstadoIntervencion;
import tallermecanico.Jefe;
import tallermecanico.Repuesto;

/** RF42 · RF43 · RF44 · Ficha de un repuesto. */
public class FichaRepuesto extends Vista {

	private final String codigo;

	public FichaRepuesto(String codigo) {
		this.codigo = codigo;
	}

	@Override
	public String titulo() {
		Repuesto r = Comun.t().repuesto(codigo);
		return r == null ? codigo : r.getNombre();
	}

	@Override
	public String seccion() {
		return "almacen";
	}

	@Override
	public boolean sigueValida() {
		return Comun.t().repuesto(codigo) != null;
	}

	@Override
	protected void construir() {
		Taller t = Comun.t();
		Repuesto r = t.repuesto(codigo);
		if (r == null) {
			return;
		}
		Boton editar = Boton.secundario("Precio y mínimo", "editar");
		editar.alClic(() -> dialogoEditar(r));
		Boton reponer = Boton.primario("Reponer stock", "mas");
		reponer.alClic(() -> dialogoReponer(r));
		cuerpo.add(cabecera(r.getNombre(), r.getCodigoReferencia() + " · " + Taller.nombreTipo(r.getTipo()) + " · "
				+ Fmt.eur(r.getPrecioUnitario()) + " la unidad", editar, reponer));
		boolean anim = primeraVez;
		cuerpo.add(UI.rejilla(4, 16,
				new Kpi("En stock", r.getStock(), v -> Fmt.ent(Math.round(v)), "caja",
						r.getStock() == 0 ? Tema.Tono.PELIGRO : r.isBajoMinimos() ? Tema.Tono.AVISO : Tema.Tono.EXITO,
						r.isBajoMinimos() ? "Por debajo del mínimo" : "Nivel correcto").animar(anim),
				new Kpi("Stock mínimo", r.getStockMinimo(), v -> Fmt.ent(Math.round(v)), "alerta", Tema.Tono.NEUTRO,
						"Umbral de aviso").animar(anim),
				new Kpi("Reservadas", r.getUnidadesComprometidas(), v -> Fmt.ent(Math.round(v)), "capas", Tema.Tono.INFO,
						"En reparaciones pendientes").animar(anim),
				new Kpi("Disponibles", Reglas.disponibles(r), v -> Fmt.ent(Math.round(v)), "checkCirculo",
						Tema.Tono.ACENTO, "Libres para nuevas reservas").animar(anim)));

		// suscripciones (Observer)
		Tarjeta sus = new Tarjeta(new Disposicion.Pila(6));
		sus.add(titulo("Jefes avisados", new Chip(Comun.chipStock(r))));
		sus.add(Etiqueta.de("Cuando el stock baja del mínimo, el repuesto notifica a sus observadores.",
				Etiqueta.Estilo.PEQUENA));
		if (t.jefes().isEmpty()) {
			sus.add(Etiqueta.de("No hay jefes de taller dados de alta.", Etiqueta.Estilo.SEC));
		}
		for (Jefe j : t.jefes()) {
			Interruptor in = new Interruptor(t.suscriptores(r).contains(j));
			in.alCambiar(b -> Ctx.hacer(() -> Ctx.servicio.suscribir(codigo, j.getDni(), b),
					b ? Taller.nombre(j) + " recibirá las alertas" : Taller.nombre(j) + " ya no recibirá alertas"));
			FilaLista f = new FilaLista(Taller.iniciales(j), Taller.nombre(j), "Jefe de taller", in);
			sus.add(f);
		}

		Tarjeta alertas = new Tarjeta(new Disposicion.Pila(6));
		alertas.add(titulo("Historial de alertas"));
		List<taller.modelo.AlertaStock> al = new ArrayList<>();
		for (taller.modelo.AlertaStock a : t.alertas()) {
			if (a.codigo().equals(codigo)) {
				al.add(0, a);
			}
		}
		if (al.isEmpty()) {
			alertas.add(Etiqueta.de("Nunca ha bajado del mínimo.", Etiqueta.Estilo.SEC));
		}
		for (taller.modelo.AlertaStock a : al) {
			alertas.add(new FilaLista("#AVISO:campana", "Bajó a " + a.stock() + " ud. (mínimo " + a.minimo() + ")",
					taller.modelo.Fechas.larga(a.dia()), null));
		}
		cuerpo.add(UI.rejilla(2, 18, sus, alertas));

		Tabla<DetalleRepuesto> uso = new Tabla<DetalleRepuesto>()
				.col("Reparación", 0, Tabla.Tipo.DOBLE, d -> new String[] { t.id(d.getReparacion()) + " · "
						+ d.getReparacion().getDescripcion(), d.getReparacion().getAveria() })
				.col("Cita", 0, Tabla.Tipo.DOBLE, d -> new String[] { t.id(d.getReparacion().getCita()),
						Comun.vehiculo(d.getReparacion().getCita()) })
				.col("Unidades", 100, Tabla.Tipo.NUMERO, d -> Integer.toString(d.getCantidad()))
				.col("Precio aplicado", 140, Tabla.Tipo.NUMERO, d -> Fmt.eur(d.getPrecioUnitarioAplicado()))
				.col("Estado", 140, Tabla.Tipo.CHIP, d -> d.getReparacion().getEstado() == EstadoIntervencion.pendiente
						? (d.getReparacion().getCita().estaCancelada() ? new Chip.Spec("Cita cancelada", Tema.Tono.NEUTRO)
								: new Chip.Spec("Reservado", Tema.Tono.INFO))
						: new Chip.Spec("Consumido", Tema.Tono.EXITO))
				.alClic(d -> Ctx.nav.abrir(new DetalleCita(t.id(d.getReparacion().getCita()))))
				.vacio("Sin uso", "Este repuesto aún no se ha utilizado en ninguna reparación.");
		uso.datos(t.detallesDe(r));
		cuerpo.add(titulo("Uso en reparaciones"));
		cuerpo.add(enTarjeta(uso));
	}

	/** RF42 · Reponer stock. */
	static void dialogoReponer(Repuesto r) {
		Campo n = new Campo("Unidades", "").sufijo("ud.");
		Etiqueta prev = Etiqueta.de("Stock actual: " + r.getStock() + " ud.", Etiqueta.Estilo.SEC);
		n.alCambiar(() -> {
			try {
				int k = Integer.parseInt(n.valor());
				prev.setText("Quedará en " + (r.getStock() + k) + " ud." + (r.getStock() + k < r.getStockMinimo()
						? " (aún por debajo del mínimo de " + r.getStockMinimo() + ")" : ""));
			} catch (NumberFormatException e) {
				prev.setText("Stock actual: " + r.getStock() + " ud.");
			}
		});
		Dialogo.nuevo("Reponer stock", r.getNombre() + " · " + r.getCodigoReferencia()).icono("caja", Tema.Tono.EXITO)
				.contenido(UI.pila(10, UI.anchoFijo(Form.campo("Unidades recibidas", n), 220), prev)).ancho(460)
				.secundario("Cancelar").primario("Reponer", "check", () -> {
					int k = Form.entero(n, "Unidades");
					if (k <= 0) {
						throw new ErrorNegocio("Indica cuántas unidades llegan (más de 0).");
					}
					Ctx.servicio.reponer(r.getCodigoReferencia(), k);
					Toasts.exito("Stock repuesto", "+" + k + " ud. de " + r.getNombre());
				}).mostrar();
	}

	/** RF43 · Cambiar precio y stock mínimo. */
	static void dialogoEditar(Repuesto r) {
		Campo precio = new Campo("Precio", Fmt.num(r.getPrecioUnitario())).sufijo("€");
		Campo min = new Campo("Mínimo", Integer.toString(r.getStockMinimo())).sufijo("ud.");
		JPanel cuerpo = UI.pila(12, UI.rejilla(2, 14, Form.campo("Precio unitario", precio), Form.campo("Stock mínimo", min)),
				Form.nota("El nuevo precio se aplica a los repuestos que se añadan a partir de ahora; "
						+ "las reparaciones ya registradas conservan el precio con el que se añadieron."));
		Dialogo.nuevo("Precio y stock mínimo", r.getNombre()).icono("editar", Tema.Tono.INFO).contenido(cuerpo)
				.ancho(520).secundario("Cancelar").primario("Guardar", "check", () -> {
					Ctx.servicio.editarRepuesto(r.getCodigoReferencia(), Form.decimal(precio, "Precio"),
							Form.entero(min, "Stock mínimo"));
					Toasts.exito("Repuesto actualizado", null);
				}).mostrar();
	}
}
