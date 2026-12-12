package taller.ui.vistas;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import javax.swing.JComponent;
import javax.swing.JPanel;

import taller.modelo.Fechas;
import taller.modelo.Fmt;
import taller.modelo.Taller;
import taller.ui.Boton;
import taller.ui.Chip;
import taller.ui.Ctx;
import taller.ui.EstadoVacio;
import taller.ui.Etiqueta;
import taller.ui.FilaLista;
import taller.ui.Kpi;
import taller.ui.Tarjeta;
import taller.ui.Tema;
import taller.ui.UI;
import taller.ui.Vista;
import tallermecanico.Cita;
import tallermecanico.Cliente;
import tallermecanico.Factura;
import tallermecanico.Repuesto;

/** RF01 · Panel de inicio con el estado del taller de un vistazo. */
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
		int hora = LocalTime.now().getHour();
		String saludo = hora < 13 ? "Buenos días" : hora < 21 ? "Buenas tardes" : "Buenas noches";
		Boton nueva = Boton.primario("Nueva cita", "calendarioMas");
		nueva.alClic(() -> AsistenteCita.abrir(null, null, null));
		Boton cliente = Boton.secundario("Nuevo cliente", "personaMas");
		cliente.alClic(VistaClientes::dialogoAlta);
		cuerpo.add(cabecera(saludo, "Así está el taller " + (Fechas.reales() ? "hoy, " + Fechas.larga(hoy) : "el día " + hoy)
				+ ".", cliente, nueva));

		long enCurso = t.citas().stream().filter(Cita::estaEnCurso).count();
		long programadas = t.citas().stream().filter(Cita::estaProgramada).count();
		long semana = t.citas().stream().filter(c -> c.estaProgramada() && c.getInicio() < hoy + 7).count();
		double pendiente = 0;
		int nPend = 0;
		for (Factura f : t.facturas()) {
			double p = t.pendiente(f);
			if (p > 0.004) {
				pendiente += p;
				nPend++;
			}
		}
		long bajo = t.repuestos().stream().filter(Repuesto::isBajoMinimos).count();
		int morosos = t.morosos().size();
		boolean anim = primeraVez;
		JPanel kpis = UI.rejilla(5, 16,
				new Kpi("Citas en curso", enCurso, v -> Fmt.ent(Math.round(v)), "llave", Tema.Tono.ACENTO,
						"Vehículos ahora en el taller").animar(anim),
				new Kpi("Citas programadas", programadas, v -> Fmt.ent(Math.round(v)), "agenda", Tema.Tono.INFO,
						semana + " en los próximos 7 días").animar(anim),
				new Kpi("Pendiente de cobro", pendiente, Fmt::eur, "euro", Tema.Tono.VIOLETA,
						Fmt.plural(nPend, "factura", "facturas") + " sin cobrar del todo").animar(anim),
				new Kpi("Stock bajo mínimos", bajo, v -> Fmt.ent(Math.round(v)), "caja",
						bajo > 0 ? Tema.Tono.AVISO : Tema.Tono.EXITO, bajo > 0 ? "Conviene reponer" : "Stock en orden")
						.animar(anim),
				new Kpi("Clientes morosos", morosos, v -> Fmt.ent(Math.round(v)), "alerta",
						morosos > 0 ? Tema.Tono.PELIGRO : Tema.Tono.EXITO, "Facturas de más de 30 días").animar(anim));
		hacerClicables(kpis);
		cuerpo.add(kpis);

		// columnas
		Tarjeta enTaller = new Tarjeta();
		enTaller.add(titulo("En el taller ahora", enlace("Ver citas", () -> Ctx.nav.seccion("citas"))));
		List<Cita> curso = new ArrayList<>(t.citas().stream().filter(Cita::estaEnCurso).toList());
		curso.sort(Comparator.comparingInt(Cita::getFinEstimado));
		if (curso.isEmpty()) {
			enTaller.add(new EstadoVacio("llave", "Taller tranquilo", "No hay ninguna cita en curso."));
		}
		for (Cita c : curso) {
			enTaller.add(filaCita(c, true));
		}

		Tarjeta proximas = new Tarjeta();
		proximas.add(titulo("Próximas citas", enlace("Abrir agenda", () -> Ctx.nav.seccion("agenda"))));
		List<Cita> prog = new ArrayList<>(t.citas().stream().filter(Cita::estaProgramada).toList());
		prog.sort(Comparator.comparingInt(Cita::getInicio));
		if (prog.isEmpty()) {
			Boton b = Boton.suave("Programar una cita", "calendarioMas");
			b.alClic(() -> AsistenteCita.abrir(null, null, null));
			proximas.add(new EstadoVacio("agenda", "Agenda libre", "No hay citas programadas.", b));
		}
		for (int i = 0; i < Math.min(6, prog.size()); i++) {
			proximas.add(filaCita(prog.get(i), false));
		}
		cuerpo.add(UI.rejilla(2, 18, enTaller, proximas));

		// atención
		Tarjeta atencion = new Tarjeta();
		atencion.add(titulo("Requiere atención"));
		boolean algo = false;
		for (Repuesto r : t.repuestos()) {
			if (r.isBajoMinimos()) {
				algo = true;
				FilaLista f = new FilaLista("#AVISO:caja", r.getNombre(),
						r.getCodigoReferencia() + " · quedan " + r.getStock() + " (mínimo " + r.getStockMinimo() + ")",
						new Chip(Comun.chipStock(r)));
				f.alClic(() -> Ctx.nav.abrir(new FichaRepuesto(r.getCodigoReferencia())));
				atencion.add(f);
			}
		}
		for (Cliente c : t.morosos()) {
			algo = true;
			FilaLista f = new FilaLista(Taller.iniciales(c), Taller.nombre(c) + " es moroso",
					"Debe " + Fmt.eur(t.pendienteDe(c)) + " · " + c.getTelefono(), new Chip("Moroso", Tema.Tono.PELIGRO));
			f.alClic(() -> Ctx.nav.abrir(new FichaCliente(c.getDni())));
			atencion.add(f);
		}
		for (Cita c : t.citasSinFacturar()) {
			algo = true;
			FilaLista f = new FilaLista("#VIOLETA:facturas", "Cita " + t.id(c) + " completada sin facturar",
					Comun.vehiculo(c) + " · " + Taller.nombre(c.getVehiculo().getPropietario()),
					new Chip("Por facturar", Tema.Tono.VIOLETA));
			f.alClic(() -> Ctx.nav.abrir(new DetalleCita(t.id(c))));
			atencion.add(f);
		}
		for (Cita c : t.citas()) {
			if (c.estaProgramada() && c.getInicio() < hoy) {
				algo = true;
				FilaLista f = new FilaLista("#AVISO:reloj", "Cita " + t.id(c) + " sin iniciar",
						"Debía empezar " + Fechas.relativa(c.getInicio(), hoy) + " · " + Comun.vehiculo(c),
						new Chip("Retrasada", Tema.Tono.AVISO));
				f.alClic(() -> Ctx.nav.abrir(new DetalleCita(t.id(c))));
				atencion.add(f);
			}
		}
		if (!algo) {
			atencion.add(new EstadoVacio("checkCirculo", "Todo en orden", "No hay avisos pendientes."));
		}
		cuerpo.add(atencion);
	}

	private static void hacerClicables(JPanel kpis) {
		String[] destinos = { "citas", "agenda", "facturacion", "almacen", "facturacion" };
		for (int i = 0; i < kpis.getComponentCount() && i < destinos.length; i++) {
			String d = destinos[i];
			((Tarjeta) kpis.getComponent(i)).clicable(() -> Ctx.nav.seccion(d));
		}
	}

	static Boton enlace(String texto, Runnable r) {
		Boton b = Boton.fantasma(texto, "flecha").pequeno();
		b.alClic(r);
		return b;
	}

	static JComponent filaCita(Cita c, boolean enCurso) {
		Taller t = Comun.t();
		String motivo = c.getMotivo() == null || c.getMotivo().isEmpty() ? "Cita " + t.id(c) : c.getMotivo();
		String sub = c.getVehiculo().getMatricula() + " · " + Taller.modelo(c.getVehiculo()) + " · "
				+ Taller.nombre(c.getVehiculo().getPropietario());
		String der = enCurso ? "Fin " + Fechas.relativa(c.getFinEstimado(), t.hoy())
				: Fmt.capitalizar(Fechas.relativa(c.getInicio(), t.hoy()));
		FilaLista f = new FilaLista("#" + Comun.tono(c).name() + ":" + taller.ui.Iconos.deTipo(c.getVehiculo().getTipo()),
				motivo, sub, FilaLista.valor(der, c.getZona().getCodigo()));
		f.alClic(() -> Ctx.nav.abrir(new DetalleCita(t.id(c))));
		return f;
	}

	static Etiqueta pequena(String s) {
		return Etiqueta.de(s, Etiqueta.Estilo.PEQUENA);
	}
}
