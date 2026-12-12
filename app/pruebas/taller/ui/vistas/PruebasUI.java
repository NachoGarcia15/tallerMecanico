package taller.ui.vistas;

import java.awt.Component;
import java.awt.Container;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import javax.swing.SwingUtilities;

import taller.App;
import taller.modelo.Diario;
import taller.modelo.Servicio;
import taller.modelo.Taller;
import taller.ui.Campo;
import taller.ui.Capa;
import taller.ui.Ctx;
import taller.ui.Desplegable;
import taller.ui.Dialogo;
import taller.ui.Interruptor;
import taller.ui.Segmentado;
import tallermecanico.Cita;
import tallermecanico.Factura;
import tallermecanico.Intervencion;
import tallermecanico.Lavado;
import tallermecanico.Reparacion;
import tallermecanico.Revision;

/**
 * Pruebas de la interfaz: abre la aplicación real, rellena y confirma los diálogos como lo haría el usuario y comprueba
 * el estado del taller y que no se produce ningún error inesperado.
 */
public class PruebasUI {

	interface Paso {
		void run() throws Exception;
	}

	static final List<Throwable> ERRORES = new ArrayList<>();
	static int fallos;

	public static void main(String[] args) throws Exception {
		try {
			ejecutar();
		} catch (Throwable e) {
			System.out.println("  FALLO GRAVE: " + e);
			e.printStackTrace(System.out);
			System.exit(2);
		}
	}

	static void ejecutar() throws Exception {
		Thread.setDefaultUncaughtExceptionHandler((th, e) -> {
			synchronized (ERRORES) {
				ERRORES.add(e);
			}
		});
		Path dir = Files.createTempDirectory("taller-pruebas-ui");
		System.setProperty("taller.datos", dir.toString());
		System.setProperty("taller.sinIntro", "1");
		App.main(new String[0]);
		while (Ctx.ventana == null || !Ctx.ventana.isShowing()) {
			Thread.sleep(100);
		}
		Thread.sleep(500);
		Taller t = Ctx.taller;

		// ---------------------------------------------------------- RF10 alta cliente
		paso("alta cliente vacío -> error", () -> {
			VistaClientes.dialogoAlta();
		});
		pulsar();
		esperaError("alta cliente vacío");
		paso("alta cliente válido", () -> {
			campo("12345678Z").setText("45678912S");
			campo("Nombre").setText("Laura");
			campo("Apellidos").setText("Prueba Uno");
			campo("600 123 456").setText("611 222 333");
			campo("nombre@correo.es").setText("laura@prueba.es");
			campo("Calle").setText("Calle Larios 1, Málaga");
			campo("1234ABC").setText("9999XYZ");
			campo("Marca").setText("Kia");
			campo("Modelo").setText("Ceed");
			campo("2020").setText("2021");
			campo("0").setText("1.500");
		});
		pulsar();
		esperaCerrado("alta cliente");
		comprobar("cliente creado", t.cliente("45678912S") != null);
		comprobar("km 1.500 leídos como 1500", t.vehiculo("9999XYZ") != null && t.vehiculo("9999XYZ").getKilometraje() == 1500);

		// ---------------------------------------------------------- RF13/14/16
		abrirYPulsar("editar cliente", () -> FichaCliente.dialogoEditar(t.cliente("45678912S")), true);
		abrirYPulsar("vehículo vacío -> error", () -> FichaCliente.dialogoVehiculo(t.cliente("45678912S")), false);
		paso("cerrar", PruebasUI::cerrarTodo);
		paso("km", () -> {
			FichaVehiculo.dialogoKm(t.vehiculo("9999XYZ"));
			campo("").setText("2000");
		});
		pulsar();
		esperaCerrado("actualizar km");
		comprobar("km actualizados", t.vehiculo("9999XYZ").getKilometraje() == 2000);

		// ---------------------------------------------------------- RF25 asistente de cita
		int citasAntes = t.citas().size();
		String nuevaId = t.siguienteIdCita();
		paso("asistente paso 1", () -> {
			AsistenteCita.abrir("9999XYZ", null, null);
			campo("Ej.").setText("Revisión de los 2.000 km");
		});
		pulsar();
		esperaAbierto("asistente paso 2");
		pulsar();
		esperaAbierto("asistente paso 3");
		paso("asistente paso 3", () -> campo("Descripción").setText("Revisión general"));
		pulsar();
		esperaCerrado("asistente crear");
		comprobar("cita creada", t.citas().size() == citasAntes + 1 && t.cita(nuevaId) != null);
		Cita nueva = t.cita(nuevaId);
		comprobar("primera intervención es revisión", nueva != null && t.intervencionesDe(nueva).size() == 1
				&& t.intervencionesDe(nueva).get(0) instanceof Revision);

		// ---------------------------------------------------------- RF31-35 intervenciones
		paso("lavado con encerado", () -> {
			DetalleCita.dialogoIntervencion(nuevaId);
			seg(0).seleccionar(2, true);
			campo("Descripción").setText("Lavado completo");
			interruptor(0).setActivo(true, true);
		});
		pulsar();
		esperaCerrado("añadir lavado");
		Lavado lav = (Lavado) t.intervencionesDe(nueva).stream().filter(i -> i instanceof Lavado).findFirst().orElse(null);
		comprobar("lavado con encerado (22+10) = " + (lav == null ? null : lav.getCosteTotal()),
				lav != null && Math.abs(lav.getCosteTotal() - 32) < 0.001);

		paso("reparación grave sin supervisor", () -> {
			DetalleCita.dialogoIntervencion(nuevaId);
			seg(0).seleccionar(1, true);
			campo("Descripción").setText("Cambio de pastillas");
			campo("Qué avería").setText("Frenos gastados");
			seg(1).seleccionar(2, true);
		});
		pulsar();
		esperaError("grave sin jefe");
		paso("elegir supervisor", () -> desp(0).setSelectedIndex(1));
		pulsar();
		esperaCerrado("reparación grave con jefe");
		Reparacion rep = (Reparacion) t.intervencionesDe(nueva).stream().filter(i -> i instanceof Reparacion).findFirst()
				.orElse(null);
		comprobar("reparación con supervisor", rep != null && rep.getSupervisor() != null);

		// RF36/37/39 asignaciones y repuestos (valores por defecto)
		abrirYPulsar("asignar mecánico", () -> DetalleCita.dialogoAsignar(rep), true);
		comprobar("mecánico asignado", !t.asignacionesDe(rep).isEmpty());
		abrirYPulsar("editar asignación", () -> DetalleCita.dialogoEditarAsignacion(t.asignacionesDe(rep).get(0)), true);
		abrirYPulsar("añadir repuesto", () -> DetalleCita.dialogoRepuesto(rep), true);
		comprobar("repuesto añadido", !t.detallesDe(rep).isEmpty());
		abrirYPulsar("cantidad repuesto", () -> DetalleCita.dialogoCantidad(rep, t.detallesDe(rep).get(0)), true);
		Revision rev = (Revision) t.intervencionesDe(nueva).get(0);
		abrirYPulsar("vincular revisión", () -> DetalleCita.dialogoOrigen(rep), true);
		abrirYPulsar("cambiar supervisor", () -> DetalleCita.dialogoSupervisor(rep), true);
		paso("diagnóstico", () -> {
			DetalleCita.dialogoDiagnostico(rev);
			campo("").setText("Pastillas al 10 %");
		});
		pulsar();
		esperaCerrado("diagnóstico");

		// RF28/38 ciclo de vida: avanzar el reloj hasta la cita e iniciarla
		paso("avanzar reloj", () -> {
			int falta = nueva.getInicio() - t.hoy();
			if (falta > 0) {
				Ctx.servicio.avanzarReloj(falta);
			}
		});
		paso("iniciar cita", () -> Ctx.servicio.iniciarCita(nuevaId));
		comprobar("cita en curso", nueva.estaEnCurso());
		paso("abrir detalle", () -> Ctx.nav.abrir(new DetalleCita(nuevaId)));
		for (Intervencion i : new ArrayList<>(t.intervencionesDe(nueva))) {
			if (t.asignacionesDe(i).isEmpty()) {
				abrirYPulsar("asignar a " + t.id(i), () -> DetalleCita.dialogoAsignar(i), true);
			}
			paso("iniciar " + t.id(i), () -> Ctx.servicio.iniciarIntervencion(t.id(i)));
			paso("finalizar " + t.id(i), () -> {
				DetalleCita.dialogoFinalizar(i);
				for (Campo c : todos(Campo.class)) {
					if (c.getText().equals("0")) {
						c.setText("2");
					}
				}
			});
			pulsar();
			esperaCerrado("finalizar " + t.id(i));
		}
		paso("avanzar hasta el fin", () -> {
			int falta = nueva.getFinEstimado() - t.hoy();
			if (falta > 0) {
				Ctx.servicio.avanzarReloj(falta);
			}
		});
		paso("completar", () -> Ctx.servicio.completarCita(nuevaId));
		comprobar("cita completada", nueva.estaCompletada());
		paso("avanzar 1 día", () -> Ctx.servicio.avanzarReloj(1));

		// ---------------------------------------------------------- RF46/48 factura y pagos
		int factAntes = t.facturas().size();
		abrirYPulsar("emitir factura", () -> VistaFacturas.dialogoEmitir(nuevaId), true);
		comprobar("factura emitida", t.facturas().size() == factAntes + 1);
		Factura f = t.facturas().get(t.facturas().size() - 1);
		paso("pago parcial", () -> {
			DetalleFactura.dialogoPago(f);
			campo("Importe").setText("10");
		});
		pulsar();
		esperaCerrado("pago parcial");
		comprobar("pago parcial registrado", Math.abs(f.getTotalPagado() - 10) < 0.001);
		paso("pago excesivo", () -> {
			DetalleFactura.dialogoPago(f);
			campo("Importe").setText("999999");
		});
		pulsar();
		esperaError("pago excesivo");
		paso("cerrar", PruebasUI::cerrarTodo);
		abrirYPulsar("pago resto", () -> DetalleFactura.dialogoPago(f), true);
		comprobar("factura pagada", t.pendiente(f) < 0.005);
		paso("abrir factura", () -> Ctx.nav.abrir(new DetalleFactura(f.getNumero())));

		// ---------------------------------------------------------- personal, zonas, almacén
		abrirYPulsar("mecánico vacío", VistaPersonal::dialogoMecanico, false);
		paso("cerrar", PruebasUI::cerrarTodo);
		abrirYPulsar("jefe vacío", VistaPersonal::dialogoJefe, false);
		paso("cerrar", PruebasUI::cerrarTodo);
		paso("alta mecánico", () -> {
			VistaPersonal.dialogoMecanico();
			rellenarVacios();
			campo("12345678Z").setText("71234567H");
		});
		pulsar();
		esperaCerrado("alta mecánico");
		abrirYPulsar("editar empleado", () -> FichaEmpleado.dialogoEditar(t.mecanicos().get(0)), true);
		abrirYPulsar("zona vacía", VistaZonas::dialogoAlta, false);
		paso("cerrar", PruebasUI::cerrarTodo);
		abrirYPulsar("capacidad", () -> VistaZonas.dialogoCapacidad(t.zonas().get(0)), true);
		abrirYPulsar("repuesto vacío", VistaAlmacen::dialogoAlta, false);
		paso("cerrar", PruebasUI::cerrarTodo);
		paso("reponer", () -> {
			FichaRepuesto.dialogoReponer(t.repuestos().get(5));
			campo("Unidades").setText("3");
		});
		pulsar();
		esperaCerrado("reponer");
		comprobar("repuesto repuesto", t.repuestos().get(5).getStock() == 5);
		abrirYPulsar("editar repuesto", () -> FichaRepuesto.dialogoEditar(t.repuestos().get(0)), true);
		paso("buscar hueco", () -> VistaAgenda.dialogoHueco(null, null));
		pulsar();
		esperaAbierto("buscar hueco (se queda abierto con el resultado)");
		paso("cerrar", PruebasUI::cerrarTodo);

		// ---------------------------------------------------------- recorrido por todas las pantallas
		for (String s : new String[] { "inicio", "agenda", "citas", "clientes", "personal", "zonas", "almacen",
				"facturacion", "informes", "actividad", "ajustes" }) {
			paso("sección " + s, () -> Ctx.nav.seccion(s));
		}
		paso("tema", () -> Ctx.ventana.alternarTema());
		Thread.sleep(800);
		paso("tema", () -> Ctx.ventana.alternarTema());
		Thread.sleep(800);

		// ---------------------------------------------------------- RF04 persistencia
		Taller t2 = new Taller();
		Servicio s2 = new Servicio(t2, new Diario(dir.resolve("diario.txt")));
		String aviso = s2.cargar();
		comprobar("recarga sin avisos (" + aviso + ")", aviso == null);
		comprobar("recarga idéntica", t2.clientes().size() == t.clientes().size()
				&& t2.citas().size() == t.citas().size() && t2.facturas().size() == t.facturas().size()
				&& t2.hoy() == t.hoy() && t2.empleados().size() == t.empleados().size()
				&& Math.abs(t2.factura(f.getNumero()).getTotalPagado() - f.getTotalPagado()) < 0.001);

		System.out.println("Errores inesperados en diálogos: " + Dialogo.inesperados);
		System.out.println("Excepciones no capturadas: " + ERRORES.size());
		for (Throwable e : ERRORES) {
			e.printStackTrace(System.out);
		}
		boolean ok = fallos == 0 && ERRORES.isEmpty() && Dialogo.inesperados == 0;
		System.out.println(ok ? "PRUEBAS UI OK" : "PRUEBAS UI CON FALLOS: " + fallos);
		System.exit(ok ? 0 : 1);
	}

	// ------------------------------------------------------------------ utilidades

	static void paso(String nombre, Paso p) throws Exception {
		Exception[] ex = new Exception[1];
		SwingUtilities.invokeAndWait(() -> {
			try {
				p.run();
			} catch (Exception e) {
				ex[0] = e;
			}
		});
		if (ex[0] != null) {
			fallos++;
			System.out.println("  FALLO en " + nombre + ": " + ex[0]);
			ex[0].printStackTrace(System.out);
		}
		Thread.sleep(250);
	}

	static void pulsar() throws Exception {
		paso("pulsar", () -> Dialogo.ultimo().ejecutarPrimaria());
		Thread.sleep(250);
	}

	static void abrirYPulsar(String nombre, Paso abrir, boolean debeCerrar) throws Exception {
		paso(nombre, abrir);
		pulsar();
		if (debeCerrar) {
			esperaCerrado(nombre);
		} else {
			esperaError(nombre);
		}
	}

	static void esperaCerrado(String nombre) throws Exception {
		String[] r = new String[2];
		SwingUtilities.invokeAndWait(() -> {
			r[0] = Dialogo.ultimo().abierto() ? "abierto" : "cerrado";
			r[1] = Dialogo.ultimo().errorVisible();
		});
		comprobar(nombre + " (" + r[0] + (r[1] != null ? ": " + r[1] : "") + ")", r[0].equals("cerrado"));
		paso("cerrar", PruebasUI::cerrarTodo);
	}

	static void esperaAbierto(String nombre) throws Exception {
		String[] r = new String[2];
		SwingUtilities.invokeAndWait(() -> {
			r[0] = Dialogo.ultimo().abierto() ? "abierto" : "cerrado";
			r[1] = Dialogo.ultimo().errorVisible();
		});
		comprobar(nombre + (r[1] != null ? " (" + r[1] + ")" : ""), r[0].equals("abierto") && r[1] == null);
	}

	static void esperaError(String nombre) throws Exception {
		String[] r = new String[1];
		SwingUtilities.invokeAndWait(() -> r[0] = Dialogo.ultimo().errorVisible());
		comprobar(nombre + " -> «" + r[0] + "»", r[0] != null);
	}

	static void comprobar(String que, boolean ok) {
		System.out.println((ok ? "  ok: " : "  FALLO: ") + que);
		if (!ok) {
			fallos++;
		}
	}

	static void cerrarTodo() {
		while (Capa.hayAbiertas()) {
			Capa.cerrarSuperior();
		}
	}

	static <T extends Component> List<T> buscar(Container c, Class<T> tipo, List<T> acc) {
		for (Component h : c.getComponents()) {
			if (tipo.isInstance(h)) {
				acc.add(tipo.cast(h));
			}
			if (h instanceof Container k) {
				buscar(k, tipo, acc);
			}
		}
		return acc;
	}

	static <T extends Component> List<T> todos(Class<T> tipo) {
		List<T> r = buscar(Dialogo.ultimo().raiz(), tipo, new ArrayList<>());
		r.removeIf(x -> !visible(x));
		return r;
	}

	static boolean visible(Component c) {
		for (Component x = c; x != null; x = x.getParent()) {
			if (!x.isVisible()) {
				return false;
			}
		}
		return true;
	}

	static String placeholder(Campo c) {
		try {
			Field f = Campo.class.getDeclaredField("placeholder");
			f.setAccessible(true);
			Object v = f.get(c);
			return v == null ? "" : v.toString();
		} catch (ReflectiveOperationException e) {
			throw new IllegalStateException(e);
		}
	}

	static Campo campo(String prefijo) {
		for (Campo c : todos(Campo.class)) {
			if (placeholder(c).startsWith(prefijo)) {
				return c;
			}
		}
		throw new IllegalStateException("No hay campo «" + prefijo + "»");
	}

	/** Rellena los campos vacíos con valores plausibles según su placeholder. */
	static void rellenarVacios() {
		for (Campo c : todos(Campo.class)) {
			if (!c.getText().isBlank()) {
				continue;
			}
			String p = placeholder(c).toLowerCase();
			c.setText(p.contains("@") ? "x@prueba.es" : p.matches(".*\\d{3} \\d{3}.*") ? "622 000 111"
					: p.matches("[0-9.,]+.*") ? "3" : "Prueba");
		}
	}

	static Segmentado seg(int i) {
		return todos(Segmentado.class).get(i);
	}

	static Interruptor interruptor(int i) {
		return todos(Interruptor.class).get(i);
	}

	@SuppressWarnings("rawtypes")
	static Desplegable desp(int i) {
		return todos(Desplegable.class).get(i);
	}
}
