package taller.ui.vistas;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import javax.swing.JComponent;
import javax.swing.JPanel;

import taller.modelo.Fechas;
import taller.modelo.Fmt;
import taller.modelo.Taller;
import taller.ui.Boton;
import taller.ui.Ctx;
import taller.ui.Disposicion;
import taller.ui.EstadoVacio;
import taller.ui.Etiqueta;
import taller.ui.FilaLista;
import taller.ui.Nave;
import taller.ui.Tarjeta;
import taller.ui.UI;
import taller.ui.Vista;
import tallermecanico.Cita;
import tallermecanico.Cliente;
import tallermecanico.Factura;
import tallermecanico.Repuesto;

/** RF01 · Inicio: la nave con lo que hay hoy en cada plaza y, debajo, lo que viene y lo que falta. */
public class VistaInicio extends Vista {

	@Override
	public String titulo() {
		return "Inicio";
	}

	@Override
	public String seccion() {
		return "inicio";
	}

	@Override
	protected void construir() {
		Taller t = Comun.t();
		int hoy = t.hoy();
		Boton nueva = Boton.primario("Nueva cita", "calendarioMas");
		nueva.alClic(() -> AsistenteCita.abrir(null, null, null));
		Boton cliente = Boton.secundario("Nuevo cliente", "personaMas");
		cliente.alClic(VistaClientes::dialogoAlta);
		cuerpo.add(cabecera(Fechas.reales() ? Fmt.capitalizar(Fechas.larga(hoy)) : "Día " + hoy, resumenDelDia(t), cliente,
				nueva));

		if (t.zonas().isEmpty()) {
			Boton b = Boton.primario("Crear la primera zona", "mas");
			b.alClic(VistaZonas::dialogoAlta);
			cuerpo.add(enTarjeta(new EstadoVacio("zonas", "El taller aún no tiene zonas",
					"Crea una zona de trabajo para empezar a recibir vehículos.", b)));
		} else {
			cuerpo.add(new Nave(t, t.zonas(), primeraVez).alClicCita(c -> Ctx.nav.abrir(new DetalleCita(t.id(c))))
					.alClicLibre(z -> AsistenteCita.abrir(null, z.getCodigo(), hoy)));
		}

		JPanel lado = UI.pila(24);
		lado.add(cobros(t));
		lado.add(atencion(t));
		cuerpo.add(UI.rejilla(5, 24, UI.span(UI.pila(0, proximas(t)), 3), UI.span(lado, 2)));
	}

	/** Una frase con lo que pasa hoy. */
	private static String resumenDelDia(Taller t) {
		int hoy = t.hoy();
		long curso = t.citas().stream().filter(Cita::estaEnCurso).count();
		long entran = t.citas().stream().filter(c -> c.estaProgramada() && c.getInicio() == hoy).count();
		long semana = t.citas().stream().filter(c -> c.estaProgramada() && c.getInicio() > hoy && c.getInicio() <= hoy + 7)
				.count();
		String a = curso == 0 ? "Ningún vehículo en reparación" : Fmt.plural((int) curso, "vehículo", "vehículos")
				+ " en reparación";
		String b = entran == 0 ? "hoy no entra ninguno" : entran == 1 ? "hoy entra 1" : "hoy entran " + entran;
		String c = semana == 0 ? "" : " Quedan " + Fmt.plural((int) semana, "cita", "citas") + " para los próximos 7 días.";
		if (semana == 1) {
			c = " Queda 1 cita para los próximos 7 días.";
		}
		return a + "; " + b + "." + c;
	}

	private static Tarjeta proximas(Taller t) {
		Tarjeta r = new Tarjeta(new Disposicion.Pila(6));
		r.add(titulo("Próximas citas", enlace("Abrir agenda", () -> Ctx.nav.seccion("agenda"))));
		List<Cita> prog = new ArrayList<>(t.citas().stream().filter(Cita::estaProgramada).toList());
		prog.sort(Comparator.comparingInt(Cita::getInicio));
		if (prog.isEmpty()) {
			Boton b = Boton.suave("Programar una cita", null);
			b.alClic(() -> AsistenteCita.abrir(null, null, null));
			r.add(new EstadoVacio("agenda", "Agenda libre", "No hay citas programadas.", b));
		}
		for (Cita c : prog.subList(0, Math.min(7, prog.size()))) {
			r.add(filaCita(c));
		}
		return r;
	}

	private static Tarjeta cobros(Taller t) {
		double pendiente = 0;
		int n = 0, vencidas = 0;
		for (Factura f : t.facturas()) {
			double p = t.pendiente(f);
			if (p > 0.004) {
				pendiente += p;
				n++;
				vencidas += t.vencida(f) ? 1 : 0;
			}
		}
		Tarjeta r = new Tarjeta(new Disposicion.Pila(4));
		r.add(titulo("Por cobrar", enlace("Ver facturas", () -> Ctx.nav.seccion("facturacion"))));
		r.add(Etiqueta.de(Fmt.eur(pendiente), Etiqueta.Estilo.NUMERO));
		r.add(Etiqueta.de(n == 0 ? "Todas las facturas están pagadas."
				: "En " + Fmt.plural(n, "factura", "facturas") + (vencidas == 0 ? ", ninguna vencida."
						: vencidas == 1 ? ", 1 vencida." : ", " + vencidas + " vencidas."),
				Etiqueta.Estilo.SEC));
		return r;
	}

	private static Tarjeta atencion(Taller t) {
		int hoy = t.hoy();
		Tarjeta r = new Tarjeta(new Disposicion.Pila(6));
		r.add(titulo("Requiere atención"));
		int antes = r.getComponentCount();
		for (Cita c : t.citas()) {
			if (c.estaProgramada() && c.getInicio() < hoy) {
				r.add(new FilaLista("#AVISO:reloj", "Cita " + t.id(c) + " sin iniciar",
						"Debía empezar " + Fechas.relativa(c.getInicio(), hoy) + " · " + c.getVehiculo().getMatricula(), null)
						.alClic(() -> Ctx.nav.abrir(new DetalleCita(t.id(c)))));
			}
		}
		for (Cita c : t.citasSinFacturar()) {
			r.add(new FilaLista("#NEUTRO:facturas", "Cita " + t.id(c) + " sin facturar", Comun.vehiculo(c), null)
					.alClic(() -> Ctx.nav.abrir(new DetalleCita(t.id(c)))));
		}
		for (Cliente c : t.morosos()) {
			r.add(new FilaLista("#PELIGRO:euro", Taller.nombre(c), "Moroso, debe " + Fmt.eur(t.pendienteDe(c)), null)
					.alClic(() -> Ctx.nav.abrir(new FichaCliente(c.getDni()))));
		}
		for (Repuesto x : t.repuestos()) {
			if (x.isBajoMinimos()) {
				r.add(new FilaLista("#AVISO:caja", x.getNombre(),
						(x.getStock() == 0 ? "Agotado" : "Quedan " + x.getStock()) + ", el mínimo es " + x.getStockMinimo(), null)
						.alClic(() -> Ctx.nav.abrir(new FichaRepuesto(x.getCodigoReferencia()))));
			}
		}
		if (r.getComponentCount() == antes) {
			r.add(Etiqueta.de("Nada pendiente: stock, cobros y citas al día.", Etiqueta.Estilo.SEC));
		}
		return r;
	}

	static Boton enlace(String texto, Runnable r) {
		Boton b = Boton.fantasma(texto, "flecha").pequeno();
		b.alClic(r);
		return b;
	}

	private static JComponent filaCita(Cita c) {
		Taller t = Comun.t();
		int d = c.getInicio();
		String motivo = c.getMotivo() == null || c.getMotivo().isEmpty() ? "Cita " + t.id(c) : c.getMotivo();
		return new FilaLista(Fechas.reales() ? "=" + Fechas.fecha(d).getDayOfMonth() + "|" + Fechas.diaSemanaCorto(d)
				: "=" + d + "|día", motivo,
				c.getVehiculo().getMatricula() + " · " + Taller.modelo(c.getVehiculo()) + " · "
						+ Taller.nombre(c.getVehiculo().getPropietario()),
				FilaLista.valor(Fmt.capitalizar(Fechas.relativa(d, t.hoy())), c.getZona().getCodigo()))
				.alClic(() -> Ctx.nav.abrir(new DetalleCita(t.id(c))));
	}
}
