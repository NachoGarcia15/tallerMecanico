package taller.modelo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import tallermecanico.Cita;
import tallermecanico.Cliente;
import tallermecanico.Clock;
import tallermecanico.DetalleRepuesto;
import tallermecanico.Empleado;
import tallermecanico.EstadoIntervencion;
import tallermecanico.EstadoPago;
import tallermecanico.Factura;
import tallermecanico.Intervencion;
import tallermecanico.IntervencionMecanico;
import tallermecanico.Iterador;
import tallermecanico.Jefe;
import tallermecanico.Lavado;
import tallermecanico.Mecanico;
import tallermecanico.Pago;
import tallermecanico.Reparacion;
import tallermecanico.Repuesto;
import tallermecanico.Revision;
import tallermecanico.Usuario;
import tallermecanico.Vehiculo;
import tallermecanico.ZonaTrabajo;

/**
 * Estado del taller: índices de los objetos del dominio y consultas que necesita
 * la interfaz. Solo el {@link Servicio} lo modifica.
 */
public final class Taller {

	final List<Cliente> clientes = new ArrayList<>();
	final List<Mecanico> mecanicos = new ArrayList<>();
	final List<Jefe> jefes = new ArrayList<>();
	final List<ZonaTrabajo> zonas = new ArrayList<>();
	final List<Repuesto> repuestos = new ArrayList<>();
	final List<Cita> citas = new ArrayList<>();
	final List<Intervencion> intervenciones = new ArrayList<>();
	final List<Factura> facturas = new ArrayList<>();

	final Map<String, Usuario> usuarios = new HashMap<>();
	final Map<String, Vehiculo> vehiculos = new LinkedHashMap<>();
	final Map<String, ZonaTrabajo> zonasPorCodigo = new HashMap<>();
	final Map<String, Repuesto> repuestosPorCodigo = new HashMap<>();
	final Map<String, Factura> facturasPorNumero = new HashMap<>();
	final Map<String, Cita> citasPorId = new HashMap<>();
	final Map<String, Intervencion> intervencionesPorId = new HashMap<>();
	final Map<Object, String> ids = new IdentityHashMap<>();
	final Map<Repuesto, LinkedHashSet<Jefe>> suscripciones = new IdentityHashMap<>();
	final Map<Lavado, List<String>> extras = new IdentityHashMap<>();
	final List<AlertaStock> alertas = new ArrayList<>();
	final List<Entrada> historial = new ArrayList<>();

	void vaciar() {
		clientes.clear();
		mecanicos.clear();
		jefes.clear();
		zonas.clear();
		repuestos.clear();
		citas.clear();
		intervenciones.clear();
		facturas.clear();
		usuarios.clear();
		vehiculos.clear();
		zonasPorCodigo.clear();
		repuestosPorCodigo.clear();
		facturasPorNumero.clear();
		citasPorId.clear();
		intervencionesPorId.clear();
		ids.clear();
		suscripciones.clear();
		extras.clear();
		alertas.clear();
		historial.clear();
	}

	// ------------------------------------------------------------------ listas

	public List<Cliente> clientes() {
		return Collections.unmodifiableList(clientes);
	}

	public List<Mecanico> mecanicos() {
		return Collections.unmodifiableList(mecanicos);
	}

	public List<Jefe> jefes() {
		return Collections.unmodifiableList(jefes);
	}

	public List<Empleado> empleados() {
		List<Empleado> res = new ArrayList<>(mecanicos);
		res.addAll(jefes);
		return res;
	}

	public List<ZonaTrabajo> zonas() {
		return Collections.unmodifiableList(zonas);
	}

	public List<Repuesto> repuestos() {
		return Collections.unmodifiableList(repuestos);
	}

	public List<Cita> citas() {
		return Collections.unmodifiableList(citas);
	}

	public List<Intervencion> intervenciones() {
		return Collections.unmodifiableList(intervenciones);
	}

	public List<Factura> facturas() {
		return Collections.unmodifiableList(facturas);
	}

	public List<Vehiculo> vehiculos() {
		return new ArrayList<>(vehiculos.values());
	}

	public List<AlertaStock> alertas() {
		return Collections.unmodifiableList(alertas);
	}

	public List<Entrada> historial() {
		return Collections.unmodifiableList(historial);
	}

	public boolean vacio() {
		return clientes.isEmpty() && mecanicos.isEmpty() && jefes.isEmpty() && zonas.isEmpty() && repuestos.isEmpty();
	}

	// ------------------------------------------------------------- búsquedas

	public int hoy() {
		return Clock.ejemplar().getNow();
	}

	public String id(Object o) {
		return ids.get(o);
	}

	public Cita cita(String id) {
		return citasPorId.get(id);
	}

	public Intervencion intervencion(String id) {
		return intervencionesPorId.get(id);
	}

	public Usuario usuario(String dni) {
		return dni == null ? null : usuarios.get(dni);
	}

	public Cliente cliente(String dni) {
		return usuario(dni) instanceof Cliente c ? c : null;
	}

	public Mecanico mecanico(String dni) {
		return usuario(dni) instanceof Mecanico m ? m : null;
	}

	public Jefe jefe(String dni) {
		return usuario(dni) instanceof Jefe j ? j : null;
	}

	public Vehiculo vehiculo(String matricula) {
		return matricula == null ? null : vehiculos.get(matricula);
	}

	public ZonaTrabajo zona(String codigo) {
		return codigo == null ? null : zonasPorCodigo.get(codigo);
	}

	public Repuesto repuesto(String codigo) {
		return codigo == null ? null : repuestosPorCodigo.get(codigo);
	}

	public Factura factura(String numero) {
		return numero == null ? null : facturasPorNumero.get(numero);
	}

	public String siguienteIdCita() {
		return String.format("C-%03d", citas.size() + 1);
	}

	public String siguienteIdIntervencion(int desplazamiento) {
		return String.format("I-%03d", intervenciones.size() + 1 + desplazamiento);
	}

	// -------------------------------------------------------- navegación

	public static <T> List<T> lista(Enumeration<T> e) {
		return Collections.list(e);
	}

	public List<Vehiculo> vehiculosDe(Cliente c) {
		return lista(c.getVehiculos());
	}

	public List<Cita> citasDe(Vehiculo v) {
		List<Cita> res = lista(v.getCitas());
		res.sort(Comparator.comparingInt(Cita::getInicio));
		return res;
	}

	public List<Cita> citasDe(Cliente c) {
		List<Cita> res = new ArrayList<>();
		for (Vehiculo v : vehiculosDe(c)) {
			res.addAll(lista(v.getCitas()));
		}
		res.sort(Comparator.comparingInt(Cita::getInicio));
		return res;
	}

	public List<Cita> citasDe(ZonaTrabajo z) {
		return lista(z.getCitas());
	}

	public List<Intervencion> intervencionesDe(Cita c) {
		return lista(c.getIntervenciones());
	}

	public List<IntervencionMecanico> asignacionesDe(Intervencion i) {
		return lista(i.getAsignaciones());
	}

	public List<IntervencionMecanico> asignacionesDe(Mecanico m) {
		return lista(m.getAsignaciones());
	}

	public List<Cita> citasDe(Mecanico m) {
		LinkedHashSet<Cita> set = new LinkedHashSet<>();
		for (IntervencionMecanico im : asignacionesDe(m)) {
			set.add(im.getIntervencion().getCita());
		}
		List<Cita> res = new ArrayList<>(set);
		res.sort(Comparator.comparingInt(Cita::getInicio));
		return res;
	}

	public List<DetalleRepuesto> detallesDe(Reparacion r) {
		return lista(r.getDetalles());
	}

	public List<DetalleRepuesto> detallesDe(Repuesto r) {
		return lista(r.getDetalles());
	}

	public List<Pago> pagosDe(Factura f) {
		return lista(f.getPagos());
	}

	public List<Factura> facturasDe(Cliente c) {
		List<Factura> res = new ArrayList<>();
		for (Cita ci : citasDe(c)) {
			if (ci.getFactura() != null) {
				res.add(ci.getFactura());
			}
		}
		return res;
	}

	/** Facturas no pagadas del todo, recorridas con el Iterador del dominio. */
	public List<Factura> facturasPendientesDe(Cliente c) {
		List<Factura> res = new ArrayList<>();
		Iterador<Factura> it = c.crearIterador();
		while (it.hayMas()) {
			res.add(it.siguiente());
		}
		return res;
	}

	public List<Cliente> morosos() {
		List<Cliente> res = new ArrayList<>();
		for (Cliente c : clientes) {
			if (c.isMoroso()) {
				res.add(c);
			}
		}
		return res;
	}

	public double pendiente(Factura f) {
		if (f.getEstadoPago() == EstadoPago.pagada) {
			return 0.0;
		}
		return Math.max(0.0, Fmt.redondear(f.getImporteTotal() - f.getTotalPagado()));
	}

	public double pendienteDe(Cliente c) {
		double s = 0;
		for (Factura f : facturasPendientesDe(c)) {
			s += pendiente(f);
		}
		return s;
	}

	public boolean vencida(Factura f) {
		return f.getEstadoPago() != EstadoPago.pagada && hoy() - f.getFechaEmision() > 30;
	}

	public List<Intervencion> supervisadasPor(Jefe j) {
		List<Intervencion> res = new ArrayList<>();
		for (Intervencion i : intervenciones) {
			if (i.getSupervisor() == j) {
				res.add(i);
			}
		}
		return res;
	}

	public Set<Jefe> suscriptores(Repuesto r) {
		LinkedHashSet<Jefe> s = suscripciones.get(r);
		return s == null ? Set.of() : Collections.unmodifiableSet(s);
	}

	public List<Repuesto> suscritosDe(Jefe j) {
		List<Repuesto> res = new ArrayList<>();
		for (Repuesto r : repuestos) {
			if (suscriptores(r).contains(j)) {
				res.add(r);
			}
		}
		return res;
	}

	public List<String> extrasDe(Lavado l) {
		List<String> e = extras.get(l);
		return e == null ? List.of() : Collections.unmodifiableList(e);
	}

	public List<Cita> citasSinFacturar() {
		List<Cita> res = new ArrayList<>();
		for (Cita c : citas) {
			if (c.estaCompletada() && c.getFactura() == null) {
				res.add(c);
			}
		}
		return res;
	}

	public Cita citaEnCurso(Vehiculo v) {
		for (Cita c : lista(v.getCitas())) {
			if (c.estaEnCurso()) {
				return c;
			}
		}
		return null;
	}

	public Intervencion intervencionEnCurso(Mecanico m) {
		for (IntervencionMecanico im : asignacionesDe(m)) {
			if (im.getIntervencion().getEstado() == EstadoIntervencion.enCurso) {
				return im.getIntervencion();
			}
		}
		return null;
	}

	/** Citas activas de la zona que ocupan el día indicado. */
	public int activasEnZona(ZonaTrabajo z, int dia) {
		int n = 0;
		for (Cita c : citasDe(z)) {
			if (c.esActiva() && c.getInicio() <= dia && dia < c.getFinEstimado()) {
				n++;
			}
		}
		return n;
	}

	public List<Revision> revisionesCandidatas(Reparacion r) {
		List<Revision> res = new ArrayList<>();
		Cita cr = r.getCita();
		for (Intervencion i : intervenciones) {
			if (i instanceof Revision rev && !rev.isApto() && rev.getCita().getVehiculo() == cr.getVehiculo()
					&& rev.getCita().getInicio() < cr.getInicio()) {
				res.add(rev);
			}
		}
		return res;
	}

	// ------------------------------------------------------------ importes

	public double manoObra(Cita c) {
		double s = 0;
		for (Intervencion i : intervencionesDe(c)) {
			s += i.getCosteManoObra();
		}
		return s;
	}

	public double importeRepuestos(Cita c) {
		double s = 0;
		for (Intervencion i : intervencionesDe(c)) {
			if (i instanceof Reparacion r) {
				for (DetalleRepuesto d : detallesDe(r)) {
					s += d.getSubtotal();
				}
			}
		}
		return s;
	}

	public double importeLavados(Cita c) {
		double s = 0;
		for (Intervencion i : intervencionesDe(c)) {
			if (i instanceof Lavado l) {
				s += l.getCosteTotal();
			}
		}
		return s;
	}

	/** Misma fórmula que Factura.getBaseImponible(), para mostrarla antes de facturar. */
	public double baseEstimada(Cita c) {
		return c.getFactura() != null ? c.getFactura().getBaseImponible()
				: manoObra(c) + importeRepuestos(c) + importeLavados(c);
	}

	public double horasDe(Mecanico m) {
		double h = 0;
		for (IntervencionMecanico im : asignacionesDe(m)) {
			h += im.getHorasTrabajadas();
		}
		return h;
	}

	// ------------------------------------------------------------ textos

	public static String nombre(Usuario u) {
		return u == null ? "—" : u.getNombre() + " " + u.getApellidos();
	}

	public static String iniciales(Usuario u) {
		String a = u.getNombre().isEmpty() ? "" : u.getNombre().substring(0, 1);
		String b = u.getApellidos().isEmpty() ? "" : u.getApellidos().substring(0, 1);
		return (a + b).toUpperCase();
	}

	public static String tipo(Intervencion i) {
		if (i instanceof Revision) {
			return "Revisión";
		}
		if (i instanceof Reparacion) {
			return "Reparación";
		}
		return "Lavado";
	}

	public static String modelo(Vehiculo v) {
		return v.getMarca() + " " + v.getModelo();
	}

	public static String rol(Empleado e) {
		return e instanceof Jefe ? "Jefe de taller" : "Mecánico";
	}

	public static String nombreTipo(tallermecanico.TipoVehiculo t) {
		return switch (t) {
			case moto -> "Moto";
			case coche -> "Coche";
			case furgoneta -> "Furgoneta";
			case avion -> "Avión";
			case camion -> "Camión";
		};
	}

	public static String nombreTipo(tallermecanico.TipoRepuesto t) {
		return switch (t) {
			case filtroAceite -> "Filtro de aceite";
			case piezaMotor -> "Pieza de motor";
			case neumatico -> "Neumático";
			case bateria -> "Batería";
			case otro -> "Otro";
		};
	}

	public static String nombreTipo(tallermecanico.TipoLavado t) {
		return switch (t) {
			case interior -> "Interior";
			case exterior -> "Exterior";
			case ambos -> "Interior y exterior";
		};
	}

	public static String nombre(tallermecanico.GravedadAveria g) {
		return switch (g) {
			case leve -> "Leve";
			case media -> "Media";
			case grave -> "Grave";
		};
	}

	public static String nombre(tallermecanico.MetodoPago m) {
		return switch (m) {
			case efectivo -> "Efectivo";
			case tarjeta -> "Tarjeta";
			case transferencia -> "Transferencia";
		};
	}

	public static String nombre(EstadoIntervencion e) {
		return switch (e) {
			case pendiente -> "Pendiente";
			case enCurso -> "En curso";
			case finalizada -> "Finalizada";
		};
	}

	public static String nombre(EstadoPago e) {
		return switch (e) {
			case pendiente -> "Pendiente";
			case parcial -> "Pago parcial";
			case pagada -> "Pagada";
		};
	}

	public static String estado(Cita c) {
		if (c.estaProgramada()) {
			return "Programada";
		}
		if (c.estaEnCurso()) {
			return "En curso";
		}
		if (c.estaCompletada()) {
			return "Completada";
		}
		return "Cancelada";
	}
}
