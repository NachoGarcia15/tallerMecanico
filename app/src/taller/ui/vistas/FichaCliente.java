package taller.ui.vistas;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import javax.swing.JPanel;

import taller.modelo.Fechas;
import taller.modelo.Fmt;
import taller.modelo.Taller;
import taller.ui.Boton;
import taller.ui.Campo;
import taller.ui.Chip;
import taller.ui.Ctx;
import taller.ui.Desplegable;
import taller.ui.Dialogo;
import taller.ui.Disposicion;
import taller.ui.Etiqueta;
import taller.ui.FilaLista;
import taller.ui.Form;
import taller.ui.Iconos;
import taller.ui.Kpi;
import taller.ui.Tabla;
import taller.ui.Tarjeta;
import taller.ui.Tema;
import taller.ui.Toasts;
import taller.ui.UI;
import taller.ui.Vista;
import tallermecanico.Cita;
import tallermecanico.Cliente;
import tallermecanico.Factura;
import tallermecanico.TipoVehiculo;
import tallermecanico.Vehiculo;

/** RF12 · RF13 · RF14 · Ficha del cliente. */
public class FichaCliente extends Vista {

	private final String dni;

	public FichaCliente(String dni) {
		this.dni = dni;
	}

	@Override
	public String titulo() {
		Cliente c = Comun.t().cliente(dni);
		return c == null ? "Cliente" : Taller.nombre(c);
	}

	@Override
	public String seccion() {
		return "clientes";
	}

	@Override
	public boolean sigueValida() {
		return Comun.t().cliente(dni) != null;
	}

	@Override
	protected void construir() {
		Taller t = Comun.t();
		Cliente c = t.cliente(dni);
		if (c == null) {
			return;
		}
		Boton editar = Boton.secundario("Editar contacto", "editar");
		editar.alClic(() -> dialogoEditar(c));
		Boton veh = Boton.secundario("Añadir vehículo", "mas");
		veh.alClic(() -> dialogoVehiculo(c));
		Boton cita = Boton.primario("Nueva cita", "calendarioMas");
		cita.alClic(() -> AsistenteCita.abrir(t.vehiculosDe(c).get(0).getMatricula(), null, null));
		cuerpo.add(cabecera(Taller.nombre(c), "Cliente · DNI " + c.getDni(), editar, veh, cita));

		double facturado = 0;
		for (Factura f : t.facturasDe(c)) {
			facturado += f.getImporteTotal();
		}
		boolean anim = primeraVez;
		cuerpo.add(UI.rejilla(4, 16,
				new Kpi("Vehículos", t.vehiculosDe(c).size(), v -> Fmt.ent(Math.round(v)), "coche", Tema.Tono.INFO, null)
						.animar(anim),
				new Kpi("Citas", t.citasDe(c).size(), v -> Fmt.ent(Math.round(v)), "citas", Tema.Tono.ACENTO, null)
						.animar(anim),
				new Kpi("Facturado", facturado, Fmt::eur, "facturas", Tema.Tono.VIOLETA, null).animar(anim),
				new Kpi("Pendiente de pago", t.pendienteDe(c), Fmt::eur, "euro",
						c.isMoroso() ? Tema.Tono.PELIGRO : Tema.Tono.EXITO, c.isMoroso() ? "Cliente moroso" : null)
						.animar(anim)));

		// datos y vehículos
		Tarjeta datos = new Tarjeta();
		datos.add(titulo("Datos de contacto", c.isMoroso() ? new Chip("Moroso", Tema.Tono.PELIGRO) : null));
		datos.add(UI.rejilla(2, 16, Comun.dato("Teléfono", c.getTelefono()),
				Comun.dato("Correo", c.getCorreoElectronico())));
		datos.add(Comun.dato("Dirección", c.getDireccion()));

		Tarjeta vehs = new Tarjeta();
		vehs.add(titulo("Vehículos"));
		for (Vehiculo v : t.vehiculosDe(c)) {
			Cita enCurso = t.citaEnCurso(v);
			FilaLista f = new FilaLista("#INFO:" + Iconos.deTipo(v.getTipo()), v.getMatricula() + " · " + Taller.modelo(v),
					Taller.nombreTipo(v.getTipo()) + " · " + v.getAnio() + " · " + Fmt.km(v.getKilometraje()),
					enCurso != null ? new Chip("En el taller", Tema.Tono.ACENTO) : null);
			f.alClic(() -> Ctx.nav.abrir(new FichaVehiculo(v.getMatricula())));
			vehs.add(f);
		}
		cuerpo.add(UI.rejilla(2, 18, datos, vehs));

		// facturas pendientes (patrón Iterator)
		Tarjeta pend = new Tarjeta(new Disposicion.Pila(8));
		List<Factura> fp = t.facturasPendientesDe(c);
		pend.add(titulo("Facturas pendientes · " + fp.size()));
		pend.add(Etiqueta.de("Recorridas con el iterador de facturas pendientes del cliente.", Etiqueta.Estilo.PEQUENA));
		if (fp.isEmpty()) {
			pend.add(Etiqueta.de("No tiene facturas pendientes de pago.", Etiqueta.Estilo.SEC));
		}
		for (Factura f : fp) {
			FilaLista fl = new FilaLista("#" + Comun.tono(f).name() + ":facturas", f.getNumero(),
					"Emitida " + Fechas.corta(f.getFechaEmision()) + " · " + Fechas.relativa(f.getFechaEmision(), t.hoy())
							+ " · cita " + t.id(f.getCita()),
					UI.fila(12, FilaLista.valor(Fmt.eur(t.pendiente(f)), "de " + Fmt.eur(f.getImporteTotal())),
							new Chip(Comun.chip(f))));
			fl.alClic(() -> Ctx.nav.abrir(new DetalleFactura(f.getNumero())));
			pend.add(fl);
		}
		cuerpo.add(pend);

		// historial de citas
		List<Cita> citas = new ArrayList<>(t.citasDe(c));
		citas.sort(Comparator.comparingInt(Cita::getInicio).reversed());
		Tabla<Cita> tabla = new Tabla<Cita>()
				.col("Cita", 0, Tabla.Tipo.DOBLE, x -> new String[] { t.id(x),
						x.getMotivo() == null || x.getMotivo().isEmpty() ? "Sin motivo" : x.getMotivo() })
				.col("Vehículo", 200, Tabla.Tipo.DOBLE,
						x -> new String[] { x.getVehiculo().getMatricula(), Taller.modelo(x.getVehiculo()) })
				.col("Fechas", 200, Tabla.Tipo.TEXTO, Comun::rango)
				.col("Estado", 130, Tabla.Tipo.CHIP, Comun::chip)
				.col("Factura", 130, Tabla.Tipo.TEXTO, x -> x.getFactura() == null ? "—" : x.getFactura().getNumero())
				.alClic(x -> Ctx.nav.abrir(new DetalleCita(t.id(x))))
				.vacio("Sin citas", "Este cliente todavía no ha traído su vehículo.");
		tabla.datos(citas);
		cuerpo.add(titulo("Historial de citas"));
		cuerpo.add(enTarjeta(tabla));
	}

	/** RF13 · Editar teléfono, correo y dirección. */
	static void dialogoEditar(Cliente c) {
		Campo tel = new Campo("Teléfono", c.getTelefono());
		Campo correo = new Campo("Correo", c.getCorreoElectronico() == null ? "" : c.getCorreoElectronico());
		Campo dir = new Campo("Dirección", c.getDireccion() == null ? "" : c.getDireccion());
		JPanel cuerpo = UI.pila(14, UI.rejilla(2, 14, Form.campo("Teléfono", tel), Form.campo("Correo", correo)),
				Form.campo("Dirección", dir));
		Dialogo.nuevo("Editar contacto", Taller.nombre(c)).icono("editar", Tema.Tono.INFO).contenido(cuerpo).ancho(560)
				.secundario("Cancelar").primario("Guardar", "check", () -> {
					Ctx.servicio.editarCliente(c.getDni(), tel.valor(), correo.valor(), dir.valor());
					Toasts.exito("Datos actualizados", null);
				}).mostrar();
	}

	/** RF14 · Añadir otro vehículo al cliente. */
	static void dialogoVehiculo(Cliente c) {
		Campo mat = new Campo("1234ABC");
		Desplegable<TipoVehiculo> tipo = VistaClientes.desplegableTipo();
		Campo marca = new Campo("Marca");
		Campo modelo = new Campo("Modelo");
		Campo anio = new Campo("2020");
		Campo km = new Campo("0", "0").sufijo("km");
		JPanel cuerpo = UI.pila(14,
				UI.rejilla(3, 14, Form.campo("Matrícula", mat), Form.campo("Tipo", tipo), Form.campo("Año", anio)),
				UI.rejilla(3, 14, Form.campo("Marca", marca), Form.campo("Modelo", modelo), Form.campo("Kilómetros", km)));
		Dialogo.nuevo("Añadir vehículo", "Nuevo vehículo de " + Taller.nombre(c)).icono("coche", Tema.Tono.ACENTO)
				.contenido(cuerpo).ancho(640).secundario("Cancelar").primario("Añadir", "check", () -> {
					Ctx.servicio.altaVehiculo(c.getDni(), mat.valor(), Form.texto(marca, "Marca", true),
							Form.texto(modelo, "Modelo", true), Form.entero(anio, "Año"), Form.entero(km, "Kilómetros"),
							Form.eleccion(tipo, "el tipo"));
					Toasts.exito("Vehículo añadido", mat.valor().toUpperCase());
				}).mostrar();
	}
}
