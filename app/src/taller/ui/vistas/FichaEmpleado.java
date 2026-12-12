package taller.ui.vistas;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import javax.swing.JPanel;

import taller.modelo.Fmt;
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
import tallermecanico.Empleado;
import tallermecanico.EstadoIntervencion;
import tallermecanico.Intervencion;
import tallermecanico.IntervencionMecanico;
import tallermecanico.Jefe;
import tallermecanico.Mecanico;
import tallermecanico.Repuesto;

/** RF19 · RF20 · RF21 · RF44 · Ficha de un mecánico o jefe de taller. */
public class FichaEmpleado extends Vista {

	private final String dni;

	public FichaEmpleado(String dni) {
		this.dni = dni;
	}

	@Override
	public String titulo() {
		var u = Comun.t().usuario(dni);
		return u == null ? "Empleado" : Taller.nombre(u);
	}

	@Override
	public String seccion() {
		return "personal";
	}

	@Override
	public boolean sigueValida() {
		return Comun.t().usuario(dni) instanceof Empleado;
	}

	@Override
	protected void construir() {
		Taller t = Comun.t();
		if (!(t.usuario(dni) instanceof Empleado e)) {
			return;
		}
		Boton editar = Boton.secundario("Editar datos", "editar");
		editar.alClic(() -> dialogoEditar(e));
		String sub = e instanceof Mecanico m ? "Mecánico · especialista en " + Taller.nombreTipo(m.getEspecialidad()).toLowerCase()
				: "Jefe de taller";
		cuerpo.add(cabecera(Taller.nombre(e), sub + " · DNI " + e.getDni(), editar));

		Tarjeta datos = new Tarjeta();
		datos.add(titulo("Datos"));
		datos.add(UI.rejilla(4, 16, Comun.dato("Teléfono", e.getTelefono()), Comun.dato("Correo", e.getCorreoElectronico()),
				Comun.dato("Antigüedad", Fmt.plural(e.getAntiguedad(), "año", "años")),
				Comun.dato("Salario", Fmt.eur(e.getSalario()))));

		if (e instanceof Mecanico m) {
			construirMecanico(t, m, datos);
		} else {
			construirJefe(t, (Jefe) e, datos);
		}
	}

	private void construirMecanico(Taller t, Mecanico m, Tarjeta datos) {
		List<IntervencionMecanico> as = t.asignacionesDe(m);
		double importe = 0;
		for (IntervencionMecanico im : as) {
			importe += im.getSubtotal();
		}
		Intervencion actual = t.intervencionEnCurso(m);
		long pendientes = as.stream().filter(im -> im.getIntervencion().getEstado() == EstadoIntervencion.pendiente
				&& im.getIntervencion().getCita().esActiva()).count();
		boolean anim = primeraVez;
		cuerpo.add(UI.rejilla(4, 16,
				new Kpi("Horas trabajadas", t.horasDe(m), Fmt::horas, "reloj", Tema.Tono.ACENTO, null).animar(anim),
				new Kpi("Asignaciones", as.size(), v -> Fmt.ent(Math.round(v)), "llave", Tema.Tono.INFO, null).animar(anim),
				new Kpi("Mano de obra generada", importe, Fmt::eur, "euro", Tema.Tono.VIOLETA, null).animar(anim),
				new Kpi("Carga pendiente", pendientes, v -> Fmt.ent(Math.round(v)), "capas", Tema.Tono.AVISO,
						"Intervenciones por empezar").animar(anim)));

		Tarjeta ahora = new Tarjeta();
		ahora.add(titulo("Ahora mismo"));
		if (actual != null) {
			FilaLista f = new FilaLista("#ACENTO:" + taller.ui.Iconos.deIntervencion(actual),
					"Trabajando en " + Taller.tipo(actual).toLowerCase() + " " + t.id(actual),
					"Cita " + t.id(actual.getCita()) + " · " + Comun.vehiculo(actual.getCita()),
					new Chip("En curso", Tema.Tono.ACENTO));
			f.alClic(() -> Ctx.nav.abrir(new DetalleCita(t.id(actual.getCita()))));
			ahora.add(f);
		} else {
			ahora.add(FilaListaVacia("Disponible: no tiene ninguna intervención en curso."));
		}
		cuerpo.add(UI.rejilla(2, 18, datos, ahora));

		Tabla<IntervencionMecanico> tabla = new Tabla<IntervencionMecanico>()
				.col("Intervención", 0, Tabla.Tipo.DOBLE, im -> new String[] {
						Taller.tipo(im.getIntervencion()) + " · " + t.id(im.getIntervencion()),
						im.getTareaRealizada() == null || im.getTareaRealizada().isEmpty() ? "Sin tarea indicada"
								: im.getTareaRealizada() })
				.col("Cita", 0, Tabla.Tipo.DOBLE, im -> new String[] { t.id(im.getIntervencion().getCita()),
						Comun.vehiculo(im.getIntervencion().getCita()) })
				.col("Fechas", 190, Tabla.Tipo.TEXTO, im -> Comun.rango(im.getIntervencion().getCita()))
				.col("Horas", 90, Tabla.Tipo.NUMERO, im -> Fmt.horas(im.getHorasTrabajadas()))
				.col("Tarifa", 100, Tabla.Tipo.NUMERO, im -> Fmt.eur(im.getTarifaHora()))
				.col("Subtotal", 110, Tabla.Tipo.MONEDA, IntervencionMecanico::getSubtotal)
				.col("Estado", 120, Tabla.Tipo.CHIP, im -> Comun.chip(im.getIntervencion()))
				.alClic(im -> Ctx.nav.abrir(new DetalleCita(t.id(im.getIntervencion().getCita()))))
				.vacio("Sin asignaciones", "Todavía no se le ha asignado ninguna intervención.");
		List<IntervencionMecanico> orden = new ArrayList<>(as);
		orden.sort((a, b) -> Integer.compare(b.getIntervencion().getCita().getInicio(),
				a.getIntervencion().getCita().getInicio()));
		tabla.datos(orden);
		cuerpo.add(titulo("Asignaciones"));
		cuerpo.add(enTarjeta(tabla));
	}

	private static JPanel FilaListaVacia(String texto) {
		JPanel p = UI.pila(0, Etiqueta.de(texto, Etiqueta.Estilo.SEC));
		return p;
	}

	private void construirJefe(Taller t, Jefe j, Tarjeta datos) {
		List<String> alertas = new ArrayList<>(j.getAlertasStock());
		List<Intervencion> sup = t.supervisadasPor(j);
		List<Repuesto> sus = t.suscritosDe(j);
		boolean anim = primeraVez;
		cuerpo.add(UI.rejilla(3, 16,
				new Kpi("Alertas recibidas", alertas.size(), v -> Fmt.ent(Math.round(v)), "campana", Tema.Tono.AVISO, null)
						.animar(anim),
				new Kpi("Reparaciones supervisadas", sup.size(), v -> Fmt.ent(Math.round(v)), "escudo", Tema.Tono.INFO,
						null).animar(anim),
				new Kpi("Repuestos vigilados", sus.size(), v -> Fmt.ent(Math.round(v)), "caja", Tema.Tono.ACENTO,
						"de " + t.repuestos().size() + " en el almacén").animar(anim)));
		cuerpo.add(datos);

		// bandeja de alertas (patrón Observer)
		Tarjeta bandeja = new Tarjeta(new Disposicion.Pila(6));
		bandeja.add(titulo("Bandeja de alertas de stock"));
		bandeja.add(Etiqueta.de("Mensajes que el almacén le ha enviado como observador de los repuestos.",
				Etiqueta.Estilo.PEQUENA));
		if (alertas.isEmpty()) {
			bandeja.add(Etiqueta.de("No ha recibido ninguna alerta.", Etiqueta.Estilo.SEC));
		}
		Collections.reverse(alertas);
		for (String a : alertas) {
			// formato del modelo: "[ALERTA ...] Repuesto bajo mínimos: Nombre (COD) -> stock=2, mínimo=3"
			String cuerpoMsg = a.contains("] ") ? a.substring(a.indexOf("] ") + 2) : a;
			String tit = cuerpoMsg, sub = null;
			int flecha = cuerpoMsg.indexOf(" -> ");
			if (flecha > 0) {
				tit = cuerpoMsg.substring(0, flecha);
				sub = cuerpoMsg.substring(flecha + 4).replace("stock=", "stock ").replace("mínimo=", "mínimo ");
			}
			if (tit.startsWith("Repuesto bajo mínimos: ")) {
				tit = tit.substring("Repuesto bajo mínimos: ".length());
				sub = "Bajo mínimos · " + (sub == null ? "" : sub);
			}
			FilaLista fl = new FilaLista("#AVISO:campana", tit, sub, null);
			int ab = tit.lastIndexOf('('), ce = tit.lastIndexOf(')');
			if (ab >= 0 && ce > ab) {
				String cod = tit.substring(ab + 1, ce);
				if (t.repuesto(cod) != null) {
					fl.alClic(() -> Ctx.nav.abrir(new FichaRepuesto(cod)));
				}
			}
			bandeja.add(fl);
		}
		Tarjeta supervisa = new Tarjeta(new Disposicion.Pila(6));
		supervisa.add(titulo("Reparaciones que supervisa"));
		if (sup.isEmpty()) {
			supervisa.add(Etiqueta.de("No supervisa ninguna reparación.", Etiqueta.Estilo.SEC));
		}
		for (Intervencion i : sup) {
			FilaLista f = new FilaLista("#INFO:llave", t.id(i) + " · " + i.getDescripcion(),
					"Cita " + t.id(i.getCita()) + " · " + Comun.vehiculo(i.getCita()), new Chip(Comun.chip(i)));
			f.alClic(() -> Ctx.nav.abrir(new DetalleCita(t.id(i.getCita()))));
			supervisa.add(f);
		}
		cuerpo.add(UI.rejilla(2, 18, bandeja, supervisa));

		// suscripciones
		Tarjeta suscr = new Tarjeta(new Disposicion.Pila(4));
		suscr.add(titulo("Suscripciones a alertas de stock"));
		suscr.add(Etiqueta.de("Activa los repuestos de los que quiere recibir aviso cuando bajen del mínimo.",
				Etiqueta.Estilo.PEQUENA));
		JPanel rej = UI.rejilla(2, 6);
		for (Repuesto r : t.repuestos()) {
			Interruptor in = new Interruptor(t.suscriptores(r).contains(j));
			in.alCambiar(b -> Ctx.hacer(() -> Ctx.servicio.suscribir(r.getCodigoReferencia(), j.getDni(), b), null));
			rej.add(new FilaLista(r.isBajoMinimos() ? "#AVISO:caja" : "@caja", r.getNombre(),
					r.getCodigoReferencia() + " · stock " + r.getStock() + " / mínimo " + r.getStockMinimo(), in));
		}
		suscr.add(rej);
		cuerpo.add(suscr);
	}

	/** RF20 · Editar antigüedad, salario y contacto. */
	static void dialogoEditar(Empleado e) {
		Campo tel = new Campo("Teléfono", e.getTelefono());
		Campo correo = new Campo("Correo", e.getCorreoElectronico() == null ? "" : e.getCorreoElectronico());
		Campo antig = new Campo("Antigüedad", Integer.toString(e.getAntiguedad())).sufijo("años");
		Campo salario = new Campo("Salario", Fmt.num(e.getSalario())).sufijo("€");
		JPanel cuerpo = UI.pila(14, UI.rejilla(2, 14, Form.campo("Teléfono", tel), Form.campo("Correo", correo)),
				UI.rejilla(2, 14, Form.campo("Antigüedad", antig), Form.campo("Salario bruto mensual", salario)));
		Dialogo.nuevo("Editar datos", Taller.nombre(e) + " · " + Taller.rol(e)).icono("editar", Tema.Tono.INFO)
				.contenido(cuerpo).ancho(560).secundario("Cancelar").primario("Guardar", "check", () -> {
					Ctx.servicio.editarEmpleado(e.getDni(), tel.valor(), correo.valor(), Form.entero(antig, "Antigüedad"),
							Form.decimal(salario, "Salario"));
					Toasts.exito("Datos actualizados", null);
				}).mostrar();
	}
}
