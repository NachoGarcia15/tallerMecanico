package taller.modelo;

import java.io.IOException;
import java.time.Year;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.regex.Pattern;

import tallermecanico.Cita;
import tallermecanico.Cliente;
import tallermecanico.Clock;
import tallermecanico.ComponenteLavado;
import tallermecanico.DetalleRepuesto;
import tallermecanico.Empleado;
import tallermecanico.Encerado;
import tallermecanico.EstadoIntervencion;
import tallermecanico.EstadoPago;
import tallermecanico.Factura;
import tallermecanico.GravedadAveria;
import tallermecanico.Intervencion;
import tallermecanico.IntervencionMecanico;
import tallermecanico.Jefe;
import tallermecanico.Lavado;
import tallermecanico.Mecanico;
import tallermecanico.MetodoPago;
import tallermecanico.ObservadorStock;
import tallermecanico.Ozono;
import tallermecanico.Pago;
import tallermecanico.PuenteDominio;
import tallermecanico.Reparacion;
import tallermecanico.Repuesto;
import tallermecanico.Revision;
import tallermecanico.TipoLavado;
import tallermecanico.TipoRepuesto;
import tallermecanico.TipoVehiculo;
import tallermecanico.Usuario;
import tallermecanico.Vehiculo;
import tallermecanico.ZonaTrabajo;

/**
 * Casos de uso de la aplicación sobre el dominio.
 *
 * Cada acción: (1) comprueba las reglas del modelo antes de tocar nada para dar
 * un mensaje claro, (2) llama al dominio (con -ea sus asserts siguen activos como
 * red de seguridad), (3) si todo va bien la apunta en el diario. Si algo falla a
 * mitad, el estado se reconstruye desde el diario: la acción no deja rastro.
 */
public final class Servicio {

	private static final Pattern CORREO = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
	private static final Pattern TELEFONO = Pattern.compile("^[+0-9 ()-]{6,20}$");

	private final Taller t;
	private final Diario diario;
	private boolean reproduciendo;
	private final List<Runnable> oyentes = new ArrayList<>();
	private final List<Consumer<AlertaStock>> oyentesAlerta = new ArrayList<>();
	private final List<AlertaStock> alertasPendientes = new ArrayList<>();

	/** Observador propio de la app (patrón Observer del dominio): alimenta los avisos. */
	private final ObservadorStock observadorApp = new ObservadorStock() {
		@Override
		public void actualizar(Repuesto r) {
			AlertaStock a = new AlertaStock(t.hoy(), r.getCodigoReferencia(), r.getNombre(), r.getStock(),
					r.getStockMinimo(), System.currentTimeMillis());
			t.alertas.add(a);
			if (!reproduciendo) {
				alertasPendientes.add(a);
			}
		}
	};

	public Servicio(Taller taller, Diario diario) {
		this.t = taller;
		this.diario = diario;
	}

	public Taller taller() {
		return t;
	}

	public Diario diario() {
		return diario;
	}

	public void alCambiar(Runnable r) {
		oyentes.add(r);
	}

	public void alAlertaStock(Consumer<AlertaStock> c) {
		oyentesAlerta.add(c);
	}

	private boolean silencio;

	private void notificar() {
		if (silencio) {
			return;
		}
		for (Runnable r : new ArrayList<>(oyentes)) {
			r.run();
		}
	}

	// ================================================================ ciclo

	/**
	 * Carga el diario. Devuelve null si todo fue bien o un aviso si alguna entrada
	 * no se pudo reproducir (se conserva lo anterior a ella).
	 */
	public String cargar() {
		List<Entrada> entradas;
		try {
			entradas = diario.cargar();
		} catch (IOException | RuntimeException e) {
			reiniciarEstado();
			return "No se pudo leer el diario de datos: " + e.getMessage();
		}
		String aviso = reproducir(entradas);
		if (aviso != null) {
			diario.reescribir(t.historial);
		}
		return aviso;
	}

	private void reiniciarEstado() {
		PuenteDominio.reiniciarRegistros();
		t.vaciar();
		Clock.ejemplar();
	}

	private String reproducir(List<Entrada> entradas) {
		reiniciarEstado();
		reproduciendo = true;
		try {
			for (Entrada e : entradas) {
				try {
					for (Comando c : e.comandos()) {
						aplicar(c);
					}
					t.historial.add(e);
				} catch (RuntimeException | AssertionError ex) {
					List<Entrada> buenas = new ArrayList<>(t.historial);
					reproduciendo = true;
					reiniciarEstado();
					for (Entrada b : buenas) {
						for (Comando c : b.comandos()) {
							aplicar(c);
						}
						t.historial.add(b);
					}
					return "Se descartó una operación del diario que ya no era válida: «" + e.descripcion() + "».";
				}
			}
			return null;
		} finally {
			reproduciendo = false;
		}
	}

	private void reconstruir() {
		List<Entrada> copia = new ArrayList<>(t.historial);
		reproducir(copia);
	}

	/** Borra todos los datos y, opcionalmente, carga la demostración. */
	public void reiniciar(boolean demo) {
		diario.borrar();
		reiniciarEstado();
		if (demo) {
			silencio = true;
			try {
				DatosDemo.cargar(this);
			} finally {
				silencio = false;
			}
		}
		notificar();
	}

	public boolean reproduciendo() {
		return reproduciendo;
	}

	/** Ejecuta un lote de comandos de forma atómica. Devuelve el resultado del último. */
	public Object lote(String descripcion, String categoria, Comando... cmds) {
		Object res = null;
		alertasPendientes.clear();
		int i = 0;
		try {
			for (; i < cmds.length; i++) {
				res = aplicar(cmds[i]);
			}
		} catch (ErrorNegocio e) {
			if (i > 0) {
				reconstruir();
				notificar();
			}
			throw e;
		} catch (AssertionError e) {
			reconstruir();
			notificar();
			throw new ErrorNegocio(traducir(e.getMessage()));
		} catch (RuntimeException e) {
			reconstruir();
			notificar();
			throw new ErrorNegocio("No se pudo completar la operación (" + e.getClass().getSimpleName() + ": "
					+ e.getMessage() + ").");
		}
		Entrada en = new Entrada(System.currentTimeMillis(), t.hoy(), descripcion, categoria, List.of(cmds));
		diario.anexar(en);
		t.historial.add(en);
		List<AlertaStock> nuevas = new ArrayList<>(alertasPendientes);
		alertasPendientes.clear();
		notificar();
		if (silencio) {
			return res;
		}
		for (AlertaStock a : nuevas) {
			for (Consumer<AlertaStock> c : new ArrayList<>(oyentesAlerta)) {
				c.accept(a);
			}
		}
		return res;
	}

	private Object uno(String descripcion, String categoria, Comando c) {
		return lote(descripcion, categoria, c);
	}

	static String traducir(String m) {
		if (m == null || m.isBlank()) {
			return "El modelo rechazó la operación porque incumple una de sus reglas.";
		}
		String s = m.trim();
		String regla = "";
		if (s.startsWith("(")) {
			int k = s.indexOf(')');
			if (k > 0) {
				regla = s.substring(1, k);
				s = s.substring(k + 1).trim();
			}
		}
		int dosPuntos = s.indexOf(':');
		if (dosPuntos > 0 && dosPuntos < 45 && !s.substring(0, dosPuntos).contains(" ")
				|| s.startsWith("Pre ") || s.startsWith("Post ")) {
			s = s.substring(dosPuntos + 1).trim();
		}
		s = Fmt.capitalizar(s);
		if (!s.endsWith(".") && !s.endsWith(")")) {
			s += ".";
		}
		return regla.isEmpty() ? s : s + " (regla " + regla + " del modelo)";
	}

	// ================================================================ ayudas

	private static String req(String v, String campo) {
		if (v == null || v.isBlank()) {
			throw new ErrorNegocio("El campo «" + campo + "» es obligatorio.");
		}
		return v.trim();
	}

	private static String opc(String v) {
		return v == null ? "" : v.trim();
	}

	private static void comprobarContacto(String telefono, String correo) {
		if (!TELEFONO.matcher(telefono).matches()) {
			throw new ErrorNegocio("El teléfono «" + telefono + "» no parece válido.");
		}
		if (!correo.isEmpty() && !CORREO.matcher(correo).matches()) {
			throw new ErrorNegocio("El correo electrónico «" + correo + "» no es válido.");
		}
	}

	public static String normalizarDni(String dni) {
		return dni == null ? null : dni.trim().toUpperCase().replace(" ", "").replace("-", "");
	}

	public static String normalizarMatricula(String m) {
		return m == null ? null : m.trim().toUpperCase().replace(" ", "").replace("-", "");
	}

	private Cita citaExistente(String id) {
		Cita c = t.cita(id);
		if (c == null) {
			throw new ErrorNegocio("No existe la cita " + id + ".");
		}
		return c;
	}

	private Intervencion intervencionExistente(String id) {
		Intervencion i = t.intervencion(id);
		if (i == null) {
			throw new ErrorNegocio("No existe la intervención " + id + ".");
		}
		return i;
	}

	private Reparacion reparacionExistente(String id) {
		if (intervencionExistente(id) instanceof Reparacion r) {
			return r;
		}
		throw new ErrorNegocio("La intervención " + id + " no es una reparación.");
	}

	private Mecanico mecanicoExistente(String dni) {
		Mecanico m = t.mecanico(dni);
		if (m == null) {
			throw new ErrorNegocio("No existe ningún mecánico con DNI " + dni + ".");
		}
		return m;
	}

	private Jefe jefeExistente(String dni) {
		Jefe j = t.jefe(dni);
		if (j == null) {
			throw new ErrorNegocio("No existe ningún jefe de taller con DNI " + dni + ".");
		}
		return j;
	}

	private Repuesto repuestoExistente(String codigo) {
		Repuesto r = t.repuesto(codigo);
		if (r == null) {
			throw new ErrorNegocio("No existe el repuesto " + codigo + ".");
		}
		return r;
	}

	private IntervencionMecanico asignacion(Intervencion i, Mecanico m) {
		for (IntervencionMecanico im : t.asignacionesDe(i)) {
			if (im.getMecanico() == m) {
				return im;
			}
		}
		throw new ErrorNegocio(Taller.nombre(m) + " no está asignado a esta intervención.");
	}

	private DetalleRepuesto detalle(Reparacion r, Repuesto rep) {
		for (DetalleRepuesto d : t.detallesDe(r)) {
			if (d.getRepuesto() == rep) {
				return d;
			}
		}
		throw new ErrorNegocio("La reparación no usa el repuesto " + rep.getCodigoReferencia() + ".");
	}

	private static void noCompletada(Cita c, String accion) {
		if (c.estaCompletada()) {
			throw new ErrorNegocio("La cita ya está completada: no se puede " + accion + ".");
		}
	}

	private void registrarIntervencion(Intervencion i) {
		String id = String.format("I-%03d", t.intervenciones.size() + 1);
		t.intervenciones.add(i);
		t.intervencionesPorId.put(id, i);
		t.ids.put(i, id);
	}

	public String siguienteNumeroFactura() {
		int anio = Fechas.anio(t.hoy());
		int n = t.facturas.size() + 1;
		String num;
		do {
			num = String.format("FAC-%d-%04d", anio, n++);
		} while (t.facturasPorNumero.containsKey(num));
		return num;
	}

	// ================================================================ dispatcher

	private Object aplicar(Comando c) {
		return switch (c.tipo) {
			case "RELOJ" -> hacerReloj(c.i(0));
			case "CLIENTE" -> hacerCliente(c);
			case "CLIENTE_EDIT" -> hacerClienteEdit(c);
			case "VEHICULO" -> hacerVehiculo(c);
			case "KM" -> hacerKm(c.s(0), c.i(1));
			case "MECANICO" -> hacerEmpleado(c, true);
			case "JEFE" -> hacerEmpleado(c, false);
			case "EMPLEADO_EDIT" -> hacerEmpleadoEdit(c);
			case "ZONA" -> hacerZona(c.s(0), TipoVehiculo.valueOf(c.s(1)), c.i(2));
			case "ZONA_CAP" -> hacerZonaCap(c.s(0), c.i(1));
			case "CITA" -> hacerCita(c);
			case "CITA_INICIAR" -> hacerCitaIniciar(c.s(0));
			case "CITA_COMPLETAR" -> hacerCitaCompletar(c.s(0));
			case "CITA_CANCELAR" -> hacerCitaCancelar(c.s(0));
			case "CITA_REPROGRAMAR" -> hacerCitaReprogramar(c.s(0));
			case "REVISION" -> hacerRevision(c);
			case "REPARACION" -> hacerReparacion(c);
			case "LAVADO" -> hacerLavado(c);
			case "REVISION_EDIT" -> hacerRevisionEdit(c);
			case "SUPERVISOR" -> hacerSupervisor(c.s(0), c.s(1));
			case "ORIGEN" -> hacerOrigen(c.s(0), c.s(1));
			case "ASIGNAR" -> hacerAsignar(c);
			case "ASIGNACION_EDIT" -> hacerAsignacionEdit(c);
			case "DESASIGNAR" -> hacerDesasignar(c.s(0), c.s(1));
			case "INT_INICIAR" -> hacerIntIniciar(c.s(0));
			case "INT_FINALIZAR" -> hacerIntFinalizar(c.s(0));
			case "DETALLE" -> hacerDetalle(c.s(0), c.s(1), c.i(2));
			case "DETALLE_EDIT" -> hacerDetalleEdit(c.s(0), c.s(1), c.i(2));
			case "DETALLE_QUITAR" -> hacerDetalleQuitar(c.s(0), c.s(1));
			case "REPUESTO" -> hacerRepuesto(c);
			case "REPONER" -> hacerReponer(c.s(0), c.i(1));
			case "REPUESTO_EDIT" -> hacerRepuestoEdit(c.s(0), c.d(1), c.i(2));
			case "SUSCRIBIR" -> hacerSuscribir(c.s(0), c.s(1), true);
			case "DESUSCRIBIR" -> hacerSuscribir(c.s(0), c.s(1), false);
			case "FACTURA" -> hacerFactura(c.s(0), c.s(1), c.i(2), c.d(3));
			case "PAGO" -> hacerPago(c.s(0), c.i(1), c.d(2), MetodoPago.valueOf(c.s(3)));
			default -> throw new ErrorNegocio("Operación desconocida en el diario: " + c.tipo);
		};
	}

	// ================================================================ reloj

	public void avanzarReloj(int dias) {
		int hoy = t.hoy();
		uno("Reloj avanzado " + Fmt.plural(dias, "día", "días") + ": " + Fechas.corta(hoy) + " → "
				+ Fechas.corta(hoy + dias), "reloj", new Comando("RELOJ", dias));
	}

	private Object hacerReloj(int dias) {
		if (dias < 1 || dias > 3650) {
			throw new ErrorNegocio("El reloj solo puede avanzar entre 1 y 3650 días.");
		}
		Clock.ejemplar().avanzar(dias);
		return null;
	}

	// ================================================================ clientes

	public void altaCliente(String dni, String nombre, String apellidos, String telefono, String correo,
			String direccion, String matricula, String marca, String modelo, int anio, int km, TipoVehiculo tipo) {
		dni = normalizarDni(dni);
		matricula = normalizarMatricula(matricula);
		uno("Alta del cliente " + opc(nombre) + " " + opc(apellidos) + " con el vehículo " + matricula, "cliente",
				new Comando("CLIENTE", dni, opc(nombre), opc(apellidos), opc(telefono), opc(correo), opc(direccion),
						matricula, opc(marca), opc(modelo), anio, km, tipo == null ? null : tipo.name()));
	}

	private void comprobarVehiculoNuevo(String matricula, String marca, String modelo, int anio, int km,
			String tipo) {
		req(matricula, "Matrícula");
		req(marca, "Marca");
		req(modelo, "Modelo");
		if (tipo == null) {
			throw new ErrorNegocio("Elige el tipo de vehículo.");
		}
		if (!matricula.matches("[A-Z0-9]{4,10}")) {
			throw new ErrorNegocio("La matrícula «" + matricula + "» solo puede tener letras y números (4 a 10).");
		}
		if (t.vehiculos.containsKey(matricula)) {
			throw new ErrorNegocio("Ya existe un vehículo con la matrícula " + matricula + " (regla 5 del modelo).");
		}
		int max = Year.now().getValue() + 1;
		if (anio < 1900 || anio > max) {
			throw new ErrorNegocio("El año debe estar entre 1900 y " + max + " (regla 6 del modelo).");
		}
		if (km < 0) {
			throw new ErrorNegocio("El kilometraje no puede ser negativo (regla 6 del modelo).");
		}
	}

	private void comprobarDniNuevo(String dni) {
		req(dni, "DNI");
		if (!dni.matches("[A-Z0-9]{5,12}")) {
			throw new ErrorNegocio("El DNI «" + dni + "» solo puede tener letras y números.");
		}
		if (t.usuarios.containsKey(dni)) {
			throw new ErrorNegocio("Ya hay una persona registrada con el DNI " + dni + " (regla 3 del modelo).");
		}
	}

	private Object hacerCliente(Comando c) {
		String dni = c.s(0);
		comprobarDniNuevo(dni);
		req(c.s(1), "Nombre");
		req(c.s(2), "Apellidos");
		req(c.s(3), "Teléfono");
		comprobarContacto(c.s(3), c.s(4));
		comprobarVehiculoNuevo(c.s(6), c.s(7), c.s(8), c.i(9), c.i(10), c.s(11));
		Cliente cli = new Cliente(dni, c.s(1), c.s(2), c.s(3), c.s(4), c.s(5), c.s(6), c.s(7), c.s(8), c.i(9),
				c.i(10), TipoVehiculo.valueOf(c.s(11)));
		t.clientes.add(cli);
		t.usuarios.put(dni, cli);
		for (Vehiculo v : t.vehiculosDe(cli)) {
			t.vehiculos.put(v.getMatricula(), v);
		}
		return dni;
	}

	public void editarCliente(String dni, String telefono, String correo, String direccion) {
		Cliente cli = t.cliente(dni);
		uno("Datos de contacto actualizados de " + Taller.nombre(cli), "cliente",
				new Comando("CLIENTE_EDIT", dni, opc(telefono), opc(correo), opc(direccion)));
	}

	private Object hacerClienteEdit(Comando c) {
		Cliente cli = t.cliente(c.s(0));
		if (cli == null) {
			throw new ErrorNegocio("No existe el cliente " + c.s(0) + ".");
		}
		req(c.s(1), "Teléfono");
		comprobarContacto(c.s(1), c.s(2));
		PuenteDominio.setTelefono(cli, c.s(1));
		PuenteDominio.setCorreo(cli, c.s(2));
		PuenteDominio.setDireccion(cli, c.s(3));
		return null;
	}

	public void altaVehiculo(String dni, String matricula, String marca, String modelo, int anio, int km,
			TipoVehiculo tipo) {
		matricula = normalizarMatricula(matricula);
		Cliente cli = t.cliente(dni);
		uno("Vehículo " + matricula + " añadido a " + Taller.nombre(cli), "vehiculo", new Comando("VEHICULO", dni,
				matricula, opc(marca), opc(modelo), anio, km, tipo == null ? null : tipo.name()));
	}

	private Object hacerVehiculo(Comando c) {
		Cliente cli = t.cliente(c.s(0));
		if (cli == null) {
			throw new ErrorNegocio("No existe el cliente " + c.s(0) + ".");
		}
		comprobarVehiculoNuevo(c.s(1), c.s(2), c.s(3), c.i(4), c.i(5), c.s(6));
		Vehiculo v = new Vehiculo(c.s(1), c.s(2), c.s(3), c.i(4), c.i(5), TipoVehiculo.valueOf(c.s(6)), cli);
		t.vehiculos.put(v.getMatricula(), v);
		return v.getMatricula();
	}

	public void actualizarKm(String matricula, int km) {
		uno("Kilometraje de " + matricula + " actualizado a " + Fmt.km(km), "vehiculo",
				new Comando("KM", matricula, km));
	}

	private Object hacerKm(String matricula, int km) {
		Vehiculo v = t.vehiculo(matricula);
		if (v == null) {
			throw new ErrorNegocio("No existe el vehículo " + matricula + ".");
		}
		if (km < 0) {
			throw new ErrorNegocio("El kilometraje no puede ser negativo (regla 6 del modelo).");
		}
		if (km < v.getKilometraje()) {
			throw new ErrorNegocio("El cuentakilómetros no puede retroceder: ahora marca " + Fmt.km(v.getKilometraje())
					+ ".");
		}
		PuenteDominio.setKilometraje(v, km);
		return null;
	}

	// ================================================================ personal

	public void altaMecanico(String dni, String nombre, String apellidos, String telefono, String correo,
			int antiguedad, double salario, TipoVehiculo especialidad) {
		dni = normalizarDni(dni);
		uno("Alta del mecánico " + opc(nombre) + " " + opc(apellidos), "personal",
				new Comando("MECANICO", dni, opc(nombre), opc(apellidos), opc(telefono), opc(correo), antiguedad,
						salario, especialidad == null ? null : especialidad.name()));
	}

	/** Alta de jefe; si 'suscribirTodo', queda suscrito a las alertas de todos los repuestos. */
	public void altaJefe(String dni, String nombre, String apellidos, String telefono, String correo, int antiguedad,
			double salario, boolean suscribirTodo) {
		String d = normalizarDni(dni);
		List<Comando> cmds = new ArrayList<>();
		cmds.add(new Comando("JEFE", d, opc(nombre), opc(apellidos), opc(telefono), opc(correo), antiguedad,
				salario));
		if (suscribirTodo) {
			for (Repuesto r : t.repuestos) {
				cmds.add(new Comando("SUSCRIBIR", r.getCodigoReferencia(), d));
			}
		}
		lote("Alta del jefe de taller " + opc(nombre) + " " + opc(apellidos), "personal",
				cmds.toArray(new Comando[0]));
	}

	private Object hacerEmpleado(Comando c, boolean mecanico) {
		String dni = c.s(0);
		comprobarDniNuevo(dni);
		req(c.s(1), "Nombre");
		req(c.s(2), "Apellidos");
		req(c.s(3), "Teléfono");
		comprobarContacto(c.s(3), c.s(4));
		int antig = c.i(5);
		double salario = c.d(6);
		if (antig < 0) {
			throw new ErrorNegocio("La antigüedad no puede ser negativa (regla 4 del modelo).");
		}
		if (salario <= 0) {
			throw new ErrorNegocio("El salario debe ser mayor que 0 (regla 4 del modelo).");
		}
		Empleado e;
		if (mecanico) {
			if (c.s(7) == null) {
				throw new ErrorNegocio("Elige la especialidad del mecánico.");
			}
			Mecanico m = new Mecanico(dni, c.s(1), c.s(2), c.s(3), c.s(4), antig, salario,
					TipoVehiculo.valueOf(c.s(7)));
			t.mecanicos.add(m);
			e = m;
		} else {
			Jefe j = new Jefe(dni, c.s(1), c.s(2), c.s(3), c.s(4), antig, salario);
			t.jefes.add(j);
			e = j;
		}
		t.usuarios.put(dni, e);
		return dni;
	}

	public void editarEmpleado(String dni, String telefono, String correo, int antiguedad, double salario) {
		Usuario u = t.usuario(dni);
		uno("Datos actualizados de " + Taller.nombre(u), "personal",
				new Comando("EMPLEADO_EDIT", dni, opc(telefono), opc(correo), antiguedad, salario));
	}

	private Object hacerEmpleadoEdit(Comando c) {
		if (!(t.usuario(c.s(0)) instanceof Empleado e)) {
			throw new ErrorNegocio("No existe el empleado " + c.s(0) + ".");
		}
		req(c.s(1), "Teléfono");
		comprobarContacto(c.s(1), c.s(2));
		if (c.i(3) < 0) {
			throw new ErrorNegocio("La antigüedad no puede ser negativa (regla 4 del modelo).");
		}
		if (c.d(4) <= 0) {
			throw new ErrorNegocio("El salario debe ser mayor que 0 (regla 4 del modelo).");
		}
		PuenteDominio.setTelefono(e, c.s(1));
		PuenteDominio.setCorreo(e, c.s(2));
		PuenteDominio.setAntiguedad(e, c.i(3));
		PuenteDominio.setSalario(e, c.d(4));
		return null;
	}

	// ================================================================ zonas

	public void altaZona(String codigo, TipoVehiculo tipo, int max) {
		String cod = codigo == null ? null : codigo.trim().toUpperCase();
		uno("Alta de la zona de trabajo " + cod, "zona",
				new Comando("ZONA", cod, tipo == null ? null : tipo.name(), max));
	}

	private Object hacerZona(String codigo, TipoVehiculo tipo, int max) {
		req(codigo, "Código");
		if (t.zonasPorCodigo.containsKey(codigo)) {
			throw new ErrorNegocio("Ya existe una zona con el código " + codigo + " (regla 9 del modelo).");
		}
		if (max < 1) {
			throw new ErrorNegocio("La zona debe admitir al menos un vehículo (regla 10 del modelo).");
		}
		ZonaTrabajo z = new ZonaTrabajo(codigo, tipo, max);
		t.zonas.add(z);
		t.zonasPorCodigo.put(codigo, z);
		return codigo;
	}

	public void cambiarCapacidad(String codigo, int max) {
		uno("Capacidad de la zona " + codigo + " cambiada a " + Fmt.plural(max, "vehículo", "vehículos"), "zona",
				new Comando("ZONA_CAP", codigo, max));
	}

	private Object hacerZonaCap(String codigo, int max) {
		ZonaTrabajo z = t.zona(codigo);
		if (z == null) {
			throw new ErrorNegocio("No existe la zona " + codigo + ".");
		}
		if (max < 1) {
			throw new ErrorNegocio("La zona debe admitir al menos un vehículo (regla 10 del modelo).");
		}
		if (!Reglas.capacidadOk(Reglas.intervalosActivos(t, z, null), max)) {
			throw new ErrorNegocio("No se puede bajar a " + max + ": hay días con más citas activas a la vez "
					+ "(regla 11 del modelo). Cancela o completa alguna antes.");
		}
		PuenteDominio.setMaxVehiculos(z, max);
		return null;
	}

	// ================================================================ citas

	public static Comando cmdCita(String matricula, String zona, int inicio, int fin, String motivo) {
		return new Comando("CITA", matricula, zona, inicio, fin, opc(motivo));
	}

	public String crearCita(String descripcion, Comando... cmds) {
		Object r = lote(descripcion, "cita", cmds);
		return r == null ? null : r.toString();
	}

	private Object hacerCita(Comando c) {
		Vehiculo v = t.vehiculo(c.s(0));
		if (v == null) {
			throw new ErrorNegocio("Elige un vehículo.");
		}
		ZonaTrabajo z = t.zona(c.s(1));
		if (z == null) {
			throw new ErrorNegocio("Elige una zona de trabajo.");
		}
		int inicio = c.i(2);
		int fin = c.i(3);
		req(c.s(4), "Motivo");
		if (inicio < 0 || fin <= inicio) {
			throw new ErrorNegocio("La salida debe ser posterior a la entrada (regla 12 del modelo).");
		}
		if (inicio < t.hoy()) {
			throw new ErrorNegocio("No se pueden crear citas en días pasados (hoy es " + Fechas.corta(t.hoy())
					+ ").");
		}
		if (z.getTipoAdmitido() != v.getTipo()) {
			throw new ErrorNegocio("La zona " + z.getCodigo() + " es para "
					+ Taller.nombreTipo(z.getTipoAdmitido()).toLowerCase() + " y el vehículo es "
					+ Taller.nombreTipo(v.getTipo()).toLowerCase() + " (regla 13 del modelo).");
		}
		List<String> conf = Reglas.conflictosCita(t, v, z, inicio, fin, null);
		if (!conf.isEmpty()) {
			throw new ErrorNegocio(conf.get(0));
		}
		Cita cita = new Cita(inicio, fin, c.s(4), v, z);
		String id = String.format("C-%03d", t.citas.size() + 1);
		t.citas.add(cita);
		t.citasPorId.put(id, cita);
		t.ids.put(cita, id);
		return id;
	}

	private void conIntervenciones(Cita c, String accion) {
		if (t.intervencionesDe(c).isEmpty()) {
			throw new ErrorNegocio("Añade al menos una intervención antes de " + accion + " la cita.");
		}
	}

	public void iniciarCita(String id) {
		uno("Cita " + id + " iniciada", "cita", new Comando("CITA_INICIAR", id));
	}

	private Object hacerCitaIniciar(String id) {
		Cita c = citaExistente(id);
		if (!c.estaProgramada()) {
			throw new ErrorNegocio("Solo se puede iniciar una cita programada (está " + Taller.estado(c).toLowerCase()
					+ ").");
		}
		conIntervenciones(c, "iniciar");
		Cita otra = t.citaEnCurso(c.getVehiculo());
		if (otra != null) {
			throw new ErrorNegocio("El vehículo ya está en el taller con la cita " + t.id(otra)
					+ ": complétala primero (regla 8 del modelo).");
		}
		c.iniciar();
		return null;
	}

	public void completarCita(String id) {
		uno("Cita " + id + " completada", "cita", new Comando("CITA_COMPLETAR", id));
	}

	private Object hacerCitaCompletar(String id) {
		Cita c = citaExistente(id);
		if (!c.estaEnCurso()) {
			throw new ErrorNegocio("Solo se puede completar una cita en curso.");
		}
		conIntervenciones(c, "completar");
		List<String> pendientes = new ArrayList<>();
		for (Intervencion i : t.intervencionesDe(c)) {
			if (i.getEstado() != EstadoIntervencion.finalizada) {
				pendientes.add(t.id(i) + " (" + Taller.tipo(i).toLowerCase() + ")");
			}
		}
		if (!pendientes.isEmpty()) {
			throw new ErrorNegocio("Para completar la cita todas las intervenciones deben estar finalizadas. Faltan: "
					+ String.join(", ", pendientes) + ".");
		}
		c.completar();
		return null;
	}

	public void cancelarCita(String id) {
		uno("Cita " + id + " cancelada", "cita", new Comando("CITA_CANCELAR", id));
	}

	private Object hacerCitaCancelar(String id) {
		Cita c = citaExistente(id);
		if (!c.estaProgramada()) {
			throw new ErrorNegocio("Solo se puede cancelar una cita programada.");
		}
		conIntervenciones(c, "cancelar");
		c.cancelar();
		return null;
	}

	public void reprogramarCita(String id) {
		uno("Cita " + id + " reprogramada", "cita", new Comando("CITA_REPROGRAMAR", id));
	}

	private Object hacerCitaReprogramar(String id) {
		Cita c = citaExistente(id);
		if (!c.estaCancelada()) {
			throw new ErrorNegocio("Solo se puede reprogramar una cita cancelada.");
		}
		conIntervenciones(c, "reprogramar");
		List<String> conf = Reglas.conflictosCita(t, c.getVehiculo(), c.getZona(), c.getInicio(), c.getFinEstimado(),
				c);
		if (!conf.isEmpty()) {
			throw new ErrorNegocio("No se puede reactivar: " + Character.toLowerCase(conf.get(0).charAt(0))
					+ conf.get(0).substring(1));
		}
		for (Intervencion i : t.intervencionesDe(c)) {
			for (IntervencionMecanico im : t.asignacionesDe(i)) {
				Cita otra = Reglas.solapeMecanicoReactivando(t, im.getMecanico(), c);
				if (otra != null) {
					throw new ErrorNegocio(Taller.nombre(im.getMecanico()) + " ya tiene la cita " + t.id(otra)
							+ " en esas fechas (regla 24 del modelo).");
				}
			}
		}
		Map<Repuesto, Integer> necesita = new LinkedHashMap<>();
		for (Intervencion i : t.intervencionesDe(c)) {
			if (i instanceof Reparacion r && r.getEstado() == EstadoIntervencion.pendiente) {
				for (DetalleRepuesto d : t.detallesDe(r)) {
					necesita.merge(d.getRepuesto(), d.getCantidad(), Integer::sum);
				}
			}
		}
		for (Map.Entry<Repuesto, Integer> e : necesita.entrySet()) {
			Repuesto r = e.getKey();
			if (r.getUnidadesComprometidas() + e.getValue() > r.getStock()) {
				throw new ErrorNegocio("No hay stock suficiente de «" + r.getNombre() + "» para reactivar la cita "
						+ "(regla 28 del modelo).");
			}
		}
		c.reprogramar();
		return null;
	}

	// ================================================================ intervenciones

	public static Comando cmdRevision(String citaId, String descripcion, String diagnostico, boolean apto) {
		return new Comando("REVISION", citaId, opc(descripcion), opc(diagnostico), apto);
	}

	public static Comando cmdReparacion(String citaId, String descripcion, String averia, GravedadAveria g,
			String dniSupervisor) {
		return new Comando("REPARACION", citaId, opc(descripcion), opc(averia), g == null ? null : g.name(),
				dniSupervisor);
	}

	public static Comando cmdLavado(String citaId, String descripcion, TipoLavado tipo, boolean encerado,
			boolean ozono) {
		return new Comando("LAVADO", citaId, opc(descripcion), tipo == null ? null : tipo.name(), encerado, ozono);
	}

	public static Comando cmdAsignar(String intId, String dni, double horas, double tarifa, String tarea) {
		return new Comando("ASIGNAR", intId, dni, horas, tarifa, opc(tarea));
	}

	public static Comando cmdDetalle(String repId, String codigo, int cantidad) {
		return new Comando("DETALLE", repId, codigo, cantidad);
	}

	public void anadirIntervencion(String citaId, Comando cmd, String tipoTexto) {
		lote(tipoTexto + " añadida a la cita " + citaId, "intervencion", cmd);
	}

	private Cita citaParaIntervencion(String citaId) {
		Cita c = citaExistente(citaId);
		noCompletada(c, "añadir intervenciones");
		return c;
	}

	private Object hacerRevision(Comando c) {
		Cita cita = citaParaIntervencion(c.s(0));
		req(c.s(1), "Descripción");
		Revision r = new Revision(c.s(1), cita, c.s(2) == null || c.s(2).isBlank() ? "Pendiente de diagnóstico"
				: c.s(2), c.b(3));
		registrarIntervencion(r);
		return t.id(r);
	}

	private Object hacerReparacion(Comando c) {
		Cita cita = citaParaIntervencion(c.s(0));
		req(c.s(1), "Descripción");
		req(c.s(2), "Avería");
		if (c.s(3) == null) {
			throw new ErrorNegocio("Elige la gravedad de la avería.");
		}
		GravedadAveria g = GravedadAveria.valueOf(c.s(3));
		Jefe sup = null;
		if (c.s(4) != null) {
			sup = jefeExistente(c.s(4));
		}
		if (g == GravedadAveria.grave && sup == null) {
			throw new ErrorNegocio("Una reparación grave necesita un jefe de taller como supervisor (regla 21 del "
					+ "modelo).");
		}
		Reparacion r = new Reparacion(c.s(1), cita, c.s(2), g, sup);
		registrarIntervencion(r);
		return t.id(r);
	}

	private Object hacerLavado(Comando c) {
		Cita cita = citaParaIntervencion(c.s(0));
		req(c.s(1), "Descripción");
		if (c.s(2) == null) {
			throw new ErrorNegocio("Elige el tipo de lavado.");
		}
		Lavado l = new Lavado(c.s(1), cita, TipoLavado.valueOf(c.s(2)));
		List<String> ex = new ArrayList<>();
		ComponenteLavado comp = l;
		if (c.b(3)) {
			comp = new Encerado(comp);
			ex.add("Encerado");
		}
		if (c.b(4)) {
			comp = new Ozono(comp);
			ex.add("Ozono");
		}
		t.extras.put(l, ex);
		registrarIntervencion(l);
		return t.id(l);
	}

	public void editarRevision(String intId, String diagnostico, boolean apto) {
		uno("Diagnóstico actualizado en " + intId + (apto ? " (apto)" : " (no apto)"), "intervencion",
				new Comando("REVISION_EDIT", intId, opc(diagnostico), apto));
	}

	private Object hacerRevisionEdit(Comando c) {
		if (!(intervencionExistente(c.s(0)) instanceof Revision r)) {
			throw new ErrorNegocio("La intervención no es una revisión.");
		}
		req(c.s(1), "Diagnóstico");
		boolean apto = c.b(2);
		if (apto && r.getReparacionesDerivadas().hasMoreElements()) {
			throw new ErrorNegocio("No puede quedar apta: ya tiene reparaciones derivadas (regla 19 del modelo).");
		}
		PuenteDominio.setDiagnostico(r, c.s(1));
		PuenteDominio.setApto(r, apto);
		return null;
	}

	public void cambiarSupervisor(String intId, String dniJefe) {
		Jefe j = t.jefe(dniJefe);
		uno(j == null ? "Supervisor retirado de " + intId : Taller.nombre(j) + " supervisa " + intId,
				"intervencion", new Comando("SUPERVISOR", intId, dniJefe));
	}

	private Object hacerSupervisor(String intId, String dni) {
		Intervencion i = intervencionExistente(intId);
		Jefe j = dni == null ? null : jefeExistente(dni);
		if (j == null && i instanceof Reparacion r && r.getGravedad() == GravedadAveria.grave) {
			throw new ErrorNegocio("Una reparación grave no puede quedarse sin supervisor (regla 21 del modelo).");
		}
		i.setSupervisor(j);
		return null;
	}

	public void vincularOrigen(String repId, String revId) {
		uno(revId == null ? "Reparación " + repId + " desvinculada de su revisión"
				: "Reparación " + repId + " vinculada a la revisión " + revId, "intervencion",
				new Comando("ORIGEN", repId, revId));
	}

	private Object hacerOrigen(String repId, String revId) {
		Reparacion r = reparacionExistente(repId);
		if (revId == null) {
			r.setRevisionOrigen(null);
			return null;
		}
		if (!(intervencionExistente(revId) instanceof Revision rev)) {
			throw new ErrorNegocio("La intervención " + revId + " no es una revisión.");
		}
		if (rev.isApto()) {
			throw new ErrorNegocio("Una revisión apta no puede originar reparaciones (regla 19 del modelo).");
		}
		if (rev.getCita().getVehiculo() != r.getCita().getVehiculo()) {
			throw new ErrorNegocio("La revisión debe ser del mismo vehículo (regla 20 del modelo).");
		}
		if (rev.getCita().getInicio() >= r.getCita().getInicio()) {
			throw new ErrorNegocio("La revisión debe ser de una cita anterior (regla 20 del modelo).");
		}
		r.setRevisionOrigen(rev);
		return null;
	}

	public void asignarMecanico(String intId, String dni, double horas, double tarifa, String tarea) {
		Mecanico m = t.mecanico(dni);
		uno(Taller.nombre(m) + " asignado a " + intId, "intervencion", cmdAsignar(intId, dni, horas, tarifa, tarea));
	}

	private Object hacerAsignar(Comando c) {
		Intervencion i = intervencionExistente(c.s(0));
		Mecanico m = mecanicoExistente(c.s(1));
		double horas = c.d(2);
		double tarifa = c.d(3);
		Cita cita = i.getCita();
		noCompletada(cita, "asignar mecánicos");
		if (i.getEstado() == EstadoIntervencion.finalizada) {
			throw new ErrorNegocio("La intervención ya está finalizada.");
		}
		if (m.tieneAsignacionCon(i)) {
			throw new ErrorNegocio(Taller.nombre(m) + " ya está asignado a esta intervención.");
		}
		if (!m.esCompatibleCon(i)) {
			throw new ErrorNegocio(Taller.nombre(m) + " es especialista en "
					+ Taller.nombreTipo(m.getEspecialidad()).toLowerCase() + " y el vehículo es "
					+ Taller.nombreTipo(cita.getVehiculo().getTipo()).toLowerCase() + " (regla 22 del modelo).");
		}
		if (horas < 0) {
			throw new ErrorNegocio("Las horas no pueden ser negativas (regla 25 del modelo).");
		}
		if (tarifa <= 0) {
			throw new ErrorNegocio("La tarifa por hora debe ser mayor que 0 (regla 25 del modelo).");
		}
		if (i.getEstado() == EstadoIntervencion.enCurso) {
			Intervencion otra = t.intervencionEnCurso(m);
			if (otra != null) {
				throw new ErrorNegocio(Taller.nombre(m) + " ya está trabajando en " + t.id(otra)
						+ " (regla 23 del modelo).");
			}
		}
		Cita otra = Reglas.solapeMecanico(t, m, cita);
		if (otra != null) {
			throw new ErrorNegocio(Taller.nombre(m) + " ya tiene la cita " + t.id(otra) + " ("
					+ Fechas.rango(otra.getInicio(), otra.getFinEstimado()) + ") en esas fechas (regla 24 del modelo).");
		}
		new IntervencionMecanico(i, m, horas, tarifa, c.s(4));
		return null;
	}

	public void editarAsignacion(String intId, String dni, double horas, double tarifa, String tarea) {
		uno("Trabajo de " + Taller.nombre(t.usuario(dni)) + " actualizado en " + intId, "intervencion",
				new Comando("ASIGNACION_EDIT", intId, dni, horas, tarifa, opc(tarea)));
	}

	private void validarTrabajo(Intervencion i, double horas, double tarifa) {
		if (horas < 0) {
			throw new ErrorNegocio("Las horas no pueden ser negativas (regla 25 del modelo).");
		}
		if (tarifa <= 0) {
			throw new ErrorNegocio("La tarifa por hora debe ser mayor que 0 (regla 25 del modelo).");
		}
		if (i.getEstado() == EstadoIntervencion.finalizada && horas <= 0) {
			throw new ErrorNegocio("En una intervención finalizada las horas deben ser mayores que 0 (regla 25).");
		}
	}

	private Object hacerAsignacionEdit(Comando c) {
		Intervencion i = intervencionExistente(c.s(0));
		Mecanico m = mecanicoExistente(c.s(1));
		noCompletada(i.getCita(), "modificar el trabajo (ya puede estar facturada)");
		IntervencionMecanico im = asignacion(i, m);
		validarTrabajo(i, c.d(2), c.d(3));
		if (c.d(2) >= im.getHorasTrabajadas()) {
			PuenteDominio.setTarifa(im, c.d(3));
			PuenteDominio.setHoras(im, c.d(2));
		} else {
			PuenteDominio.setHoras(im, c.d(2));
			PuenteDominio.setTarifa(im, c.d(3));
		}
		PuenteDominio.setTarea(im, c.s(4));
		return null;
	}

	public void quitarMecanico(String intId, String dni) {
		uno(Taller.nombre(t.usuario(dni)) + " retirado de " + intId, "intervencion",
				new Comando("DESASIGNAR", intId, dni));
	}

	private Object hacerDesasignar(String intId, String dni) {
		Intervencion i = intervencionExistente(intId);
		Mecanico m = mecanicoExistente(dni);
		noCompletada(i.getCita(), "retirar mecánicos");
		IntervencionMecanico im = asignacion(i, m);
		if (i.getEstado() != EstadoIntervencion.pendiente && t.asignacionesDe(i).size() == 1) {
			throw new ErrorNegocio("Una intervención iniciada necesita al menos un mecánico (regla 18 del modelo).");
		}
		im.eliminar();
		return null;
	}

	public void iniciarIntervencion(String intId) {
		uno("Intervención " + intId + " iniciada", "intervencion", new Comando("INT_INICIAR", intId));
	}

	private Object hacerIntIniciar(String intId) {
		Intervencion i = intervencionExistente(intId);
		if (i.getEstado() != EstadoIntervencion.pendiente) {
			throw new ErrorNegocio("La intervención ya se había iniciado.");
		}
		if (!i.getCita().estaEnCurso()) {
			throw new ErrorNegocio("Inicia primero la cita: una intervención solo puede estar en curso si su cita "
					+ "lo está (regla 17 del modelo).");
		}
		List<IntervencionMecanico> asig = t.asignacionesDe(i);
		if (asig.isEmpty()) {
			throw new ErrorNegocio("Asigna al menos un mecánico antes de iniciarla (regla 18 del modelo).");
		}
		for (IntervencionMecanico im : asig) {
			Intervencion otra = t.intervencionEnCurso(im.getMecanico());
			if (otra != null) {
				throw new ErrorNegocio(Taller.nombre(im.getMecanico()) + " ya está trabajando en " + t.id(otra)
						+ ": finalízala antes (regla 23 del modelo).");
			}
		}
		if (i instanceof Reparacion r) {
			for (DetalleRepuesto d : t.detallesDe(r)) {
				Repuesto rep = d.getRepuesto();
				int otras = rep.getUnidadesComprometidas() - d.getCantidad();
				if (d.getCantidad() > rep.getStock() || otras > rep.getStock() - d.getCantidad()) {
					throw new ErrorNegocio("No hay stock suficiente de «" + rep.getNombre() + "»: hacen falta "
							+ d.getCantidad() + " y hay " + rep.getStock() + ".");
				}
			}
		}
		i.iniciar();
		return null;
	}

	public void finalizarIntervencion(String intId) {
		uno("Intervención " + intId + " finalizada", "intervencion", new Comando("INT_FINALIZAR", intId));
	}

	/** Actualiza las horas de cada mecánico y finaliza, todo en una sola acción. */
	public void finalizarConHoras(String intId, Map<String, double[]> horasYTarifa) {
		List<Comando> cmds = new ArrayList<>();
		Intervencion i = t.intervencion(intId);
		for (IntervencionMecanico im : t.asignacionesDe(i)) {
			double[] ht = horasYTarifa.get(im.getMecanico().getDni());
			if (ht != null && (ht[0] != im.getHorasTrabajadas() || ht[1] != im.getTarifaHora())) {
				cmds.add(new Comando("ASIGNACION_EDIT", intId, im.getMecanico().getDni(), ht[0], ht[1],
						im.getTareaRealizada()));
			}
		}
		cmds.add(new Comando("INT_FINALIZAR", intId));
		lote("Intervención " + intId + " finalizada", "intervencion", cmds.toArray(new Comando[0]));
	}

	private Object hacerIntFinalizar(String intId) {
		Intervencion i = intervencionExistente(intId);
		if (i.getEstado() != EstadoIntervencion.enCurso) {
			throw new ErrorNegocio("Solo se puede finalizar una intervención en curso.");
		}
		for (IntervencionMecanico im : t.asignacionesDe(i)) {
			if (im.getHorasTrabajadas() <= 0) {
				throw new ErrorNegocio("Indica las horas trabajadas por " + Taller.nombre(im.getMecanico())
						+ " (deben ser mayores que 0, regla 25 del modelo).");
			}
		}
		i.finalizar();
		return null;
	}

	// ================================================================ repuestos en reparaciones

	public void anadirRepuesto(String repId, String codigo, int cantidad) {
		Repuesto r = t.repuesto(codigo);
		uno(Fmt.plural(cantidad, "unidad", "unidades") + " de «" + (r == null ? codigo : r.getNombre())
				+ "» en " + repId, "almacen", cmdDetalle(repId, codigo, cantidad));
	}

	private Reparacion reparacionEditable(String repId) {
		Reparacion r = reparacionExistente(repId);
		noCompletada(r.getCita(), "cambiar sus repuestos");
		if (r.getEstado() != EstadoIntervencion.pendiente) {
			throw new ErrorNegocio("Los repuestos solo se pueden cambiar mientras la reparación está pendiente "
					+ "(al iniciarla ya se descuentan del almacén).");
		}
		return r;
	}

	private void comprobarStock(Reparacion r, Repuesto rep, int extra) {
		if (r.getCita().estaCancelada()) {
			return;
		}
		int comprometidas = rep.getUnidadesComprometidas();
		if (comprometidas + extra > rep.getStock()) {
			throw new ErrorNegocio("Solo " + (rep.getStock() - comprometidas == 1 ? "queda 1 unidad libre"
					: "quedan " + Math.max(0, rep.getStock() - comprometidas) + " unidades libres") + " de «" + rep.getNombre() + "» (stock " + rep.getStock() + ", reservadas "
					+ comprometidas + "). Repón stock antes (regla 28 del modelo).");
		}
	}

	private Object hacerDetalle(String repId, String codigo, int cantidad) {
		Reparacion r = reparacionEditable(repId);
		Repuesto rep = repuestoExistente(codigo);
		if (rep.tieneDetallePara(r)) {
			throw new ErrorNegocio("Ese repuesto ya está en la reparación: cambia su cantidad.");
		}
		if (cantidad <= 0) {
			throw new ErrorNegocio("La cantidad debe ser mayor que 0 (regla 29 del modelo).");
		}
		comprobarStock(r, rep, cantidad);
		new DetalleRepuesto(r, rep, cantidad);
		return null;
	}

	public void cambiarCantidad(String repId, String codigo, int cantidad) {
		uno("Cantidad de " + codigo + " en " + repId + " cambiada a " + cantidad, "almacen",
				new Comando("DETALLE_EDIT", repId, codigo, cantidad));
	}

	private Object hacerDetalleEdit(String repId, String codigo, int cantidad) {
		Reparacion r = reparacionEditable(repId);
		Repuesto rep = repuestoExistente(codigo);
		DetalleRepuesto d = detalle(r, rep);
		if (cantidad <= 0) {
			throw new ErrorNegocio("La cantidad debe ser mayor que 0 (regla 29 del modelo).");
		}
		comprobarStock(r, rep, cantidad - d.getCantidad());
		PuenteDominio.setCantidad(d, cantidad);
		return null;
	}

	public void quitarRepuesto(String repId, String codigo) {
		uno("Repuesto " + codigo + " retirado de " + repId, "almacen", new Comando("DETALLE_QUITAR", repId, codigo));
	}

	private Object hacerDetalleQuitar(String repId, String codigo) {
		Reparacion r = reparacionEditable(repId);
		detalle(r, repuestoExistente(codigo)).eliminar();
		return null;
	}

	// ================================================================ almacén

	public void altaRepuesto(String codigo, TipoRepuesto tipo, String nombre, double precio, int stock, int minimo,
			List<String> dnisJefes) {
		String cod = codigo == null ? null : codigo.trim().toUpperCase();
		List<Comando> cmds = new ArrayList<>();
		cmds.add(new Comando("REPUESTO", cod, tipo == null ? null : tipo.name(), opc(nombre), precio, stock,
				minimo));
		for (String dni : dnisJefes) {
			cmds.add(new Comando("SUSCRIBIR", cod, dni));
		}
		lote("Alta del repuesto «" + opc(nombre) + "» (" + cod + ")", "almacen", cmds.toArray(new Comando[0]));
	}

	private Object hacerRepuesto(Comando c) {
		String cod = req(c.s(0), "Código");
		if (t.repuestosPorCodigo.containsKey(cod)) {
			throw new ErrorNegocio("Ya existe un repuesto con el código " + cod + " (regla 26 del modelo).");
		}
		if (c.s(1) == null) {
			throw new ErrorNegocio("Elige el tipo de repuesto.");
		}
		req(c.s(2), "Nombre");
		if (c.d(3) < 0 || c.i(4) < 0 || c.i(5) < 0) {
			throw new ErrorNegocio("Precio, stock y stock mínimo no pueden ser negativos (regla 27 del modelo).");
		}
		Repuesto r = new Repuesto(cod, TipoRepuesto.valueOf(c.s(1)), c.s(2), c.d(3), c.i(4), c.i(5));
		r.suscribir(observadorApp);
		t.repuestos.add(r);
		t.repuestosPorCodigo.put(cod, r);
		t.suscripciones.put(r, new LinkedHashSet<>());
		return cod;
	}

	public void reponer(String codigo, int unidades) {
		Repuesto r = t.repuesto(codigo);
		uno("Entrada de " + Fmt.plural(unidades, "unidad", "unidades") + " de «" + r.getNombre() + "»", "almacen",
				new Comando("REPONER", codigo, unidades));
	}

	private Object hacerReponer(String codigo, int unidades) {
		Repuesto r = repuestoExistente(codigo);
		if (unidades <= 0) {
			throw new ErrorNegocio("Indica cuántas unidades entran (mayor que 0).");
		}
		r.reponerStock(unidades);
		return null;
	}

	public void editarRepuesto(String codigo, double precio, int minimo) {
		uno("Precio y mínimo de " + codigo + " actualizados", "almacen",
				new Comando("REPUESTO_EDIT", codigo, precio, minimo));
	}

	private Object hacerRepuestoEdit(String codigo, double precio, int minimo) {
		Repuesto r = repuestoExistente(codigo);
		if (precio < 0 || minimo < 0) {
			throw new ErrorNegocio("Precio y stock mínimo no pueden ser negativos (regla 27 del modelo).");
		}
		PuenteDominio.setPrecio(r, precio);
		PuenteDominio.setStockMinimo(r, minimo);
		return null;
	}

	public void suscribir(String codigo, String dni, boolean si) {
		Jefe j = t.jefe(dni);
		uno(Taller.nombre(j) + (si ? " recibirá" : " ya no recibirá") + " alertas de " + codigo, "almacen",
				new Comando(si ? "SUSCRIBIR" : "DESUSCRIBIR", codigo, dni));
	}

	private Object hacerSuscribir(String codigo, String dni, boolean si) {
		Repuesto r = repuestoExistente(codigo);
		Jefe j = jefeExistente(dni);
		LinkedHashSet<Jefe> set = t.suscripciones.computeIfAbsent(r, k -> new LinkedHashSet<>());
		if (si) {
			if (set.contains(j)) {
				throw new ErrorNegocio("Ya estaba suscrito.");
			}
			r.suscribir(j);
			set.add(j);
		} else {
			if (!set.contains(j)) {
				throw new ErrorNegocio("No estaba suscrito.");
			}
			r.desuscribir(j);
			set.remove(j);
		}
		return null;
	}

	// ================================================================ facturación

	public String emitirFactura(String citaId, double iva) {
		String num = siguienteNumeroFactura();
		uno("Factura " + num + " emitida para la cita " + citaId, "factura",
				new Comando("FACTURA", citaId, num, t.hoy(), iva));
		return num;
	}

	private Object hacerFactura(String citaId, String numero, int fecha, double iva) {
		Cita c = citaExistente(citaId);
		if (!c.estaCompletada()) {
			throw new ErrorNegocio("Solo se pueden facturar citas completadas (regla 14 del modelo).");
		}
		if (c.getFactura() != null) {
			throw new ErrorNegocio("La cita ya tiene la factura " + c.getFactura().getNumero() + ".");
		}
		if (t.facturasPorNumero.containsKey(numero)) {
			throw new ErrorNegocio("Ya existe la factura " + numero + " (regla 30 del modelo).");
		}
		if (iva < 0 || iva > 100) {
			throw new ErrorNegocio("El IVA debe estar entre 0 y 100 % (regla 32 del modelo).");
		}
		if (fecha <= c.getFinEstimado()) {
			throw new ErrorNegocio("La factura debe emitirse después de la salida estimada ("
					+ Fechas.corta(c.getFinEstimado()) + "). Avanza el reloj al menos hasta "
					+ Fechas.corta(c.getFinEstimado() + 1) + " (regla 31 del modelo).");
		}
		Factura f = new Factura(numero, fecha, iva, c);
		t.facturas.add(f);
		t.facturasPorNumero.put(numero, f);
		return numero;
	}

	public void registrarPago(String numero, double importe, MetodoPago metodo) {
		uno("Pago de " + Fmt.eur(importe) + " (" + Taller.nombre(metodo).toLowerCase() + ") en " + numero, "pago",
				new Comando("PAGO", numero, t.hoy(), importe, metodo.name()));
	}

	private Object hacerPago(String numero, int fecha, double importe, MetodoPago metodo) {
		Factura f = t.factura(numero);
		if (f == null) {
			throw new ErrorNegocio("No existe la factura " + numero + ".");
		}
		if (f.getEstadoPago() == EstadoPago.pagada) {
			throw new ErrorNegocio("La factura ya está pagada.");
		}
		if (importe <= 0) {
			throw new ErrorNegocio("El importe debe ser mayor que 0 (regla 34 del modelo).");
		}
		double pend = t.pendiente(f);
		if (importe > pend + 0.005) {
			throw new ErrorNegocio("El importe supera lo pendiente (" + Fmt.eur(pend) + ") (regla 33 del modelo).");
		}
		if (fecha < f.getFechaEmision()) {
			throw new ErrorNegocio("La fecha del pago no puede ser anterior a la factura (regla 35 del modelo).");
		}
		new Pago(fecha, importe, metodo, f);
		return null;
	}
}
