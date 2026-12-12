package taller.ui.vistas;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import javax.swing.JPanel;

import taller.modelo.Fmt;
import taller.modelo.Taller;
import taller.ui.Archivos;
import taller.ui.Boton;
import taller.ui.Campo;
import taller.ui.Chip;
import taller.ui.Ctx;
import taller.ui.Desplegable;
import taller.ui.Dialogo;
import taller.ui.Form;
import taller.ui.Iconos;
import taller.ui.Segmentado;
import taller.ui.Tabla;
import taller.ui.Tema;
import taller.ui.Toasts;
import taller.ui.UI;
import taller.ui.Vista;
import tallermecanico.Cliente;
import tallermecanico.TipoVehiculo;
import tallermecanico.Vehiculo;

/** RF10 · RF11 · Clientes: listado con búsqueda, morosos y alta. */
public class VistaClientes extends Vista {

	private final Campo busca = new Campo("Buscar por nombre, DNI, teléfono o matrícula").icono("buscar");
	private final Segmentado filtro = new Segmentado("Todos", "Morosos");
	private final Tabla<Cliente> tabla = new Tabla<>();

	public VistaClientes() {
		Taller t = Comun.t();
		tabla.col("Cliente", 0, Tabla.Tipo.AVATAR,
				c -> new Tabla.Avatar(Taller.iniciales(c), Taller.nombre(c), c.getDni()))
				.col("Contacto", 0, Tabla.Tipo.DOBLE, c -> new String[] { c.getTelefono(),
						c.getCorreoElectronico() == null || c.getCorreoElectronico().isEmpty() ? "Sin correo"
								: c.getCorreoElectronico() })
				.col("Vehículos", 0, Tabla.Tipo.DOBLE, c -> {
					List<Vehiculo> vs = t.vehiculosDe(c);
					StringBuilder sb = new StringBuilder();
					for (Vehiculo v : vs) {
						sb.append(sb.length() > 0 ? ", " : "").append(v.getMatricula());
					}
					return new String[] { Fmt.plural(vs.size(), "vehículo", "vehículos"), sb.toString() };
				})
				.col("Citas", 80, Tabla.Tipo.NUMERO, c -> Integer.toString(t.citasDe(c).size()))
				.col("Pendiente", 120, Tabla.Tipo.MONEDA, t::pendienteDe)
				.col("Estado", 150, Tabla.Tipo.CHIP, c -> c.isMoroso() ? new Chip.Spec("Moroso", Tema.Tono.PELIGRO)
						: t.pendienteDe(c) > 0.004 ? new Chip.Spec("Con pendiente", Tema.Tono.AVISO)
								: new Chip.Spec("Al corriente", Tema.Tono.EXITO))
				.alClic(c -> Ctx.nav.abrir(new FichaCliente(c.getDni())))
				.vacio("No hay clientes", "Da de alta un cliente o cambia la búsqueda.");
		busca.alCambiar(this::filtrar);
		filtro.alCambiar(i -> filtrar());
	}

	@Override
	public String titulo() {
		return "Clientes";
	}

	@Override
	public String seccion() {
		return "clientes";
	}

	@Override
	protected void construir() {
		Taller t = Comun.t();
		Boton csv = Boton.secundario("Exportar CSV", "descargar");
		csv.alClic(this::exportar);
		Boton nuevo = Boton.primario("Nuevo cliente", "personaMas");
		nuevo.alClic(VistaClientes::dialogoAlta);
		filtro.setOpciones("Todos · " + t.clientes().size(), "Morosos · " + t.morosos().size());
		cuerpo.add(cabecera("Clientes", Fmt.plural(t.clientes().size(), "cliente", "clientes") + " y "
				+ Fmt.plural(t.vehiculos().size(), "vehículo", "vehículos") + " registrados.", csv, nuevo));
		cuerpo.add(UI.fila(14, UI.anchoFijo(busca, 380), UI.hueco(), filtro));
		cuerpo.add(enTarjeta(tabla));
		filtrar();
	}

	private List<Cliente> visibles() {
		Taller t = Comun.t();
		List<Cliente> r = new ArrayList<>();
		for (Cliente c : t.clientes()) {
			if (filtro.sel() == 1 && !c.isMoroso()) {
				continue;
			}
			StringBuilder mats = new StringBuilder();
			for (Vehiculo v : t.vehiculosDe(c)) {
				mats.append(v.getMatricula()).append(' ').append(Taller.modelo(v)).append(' ');
			}
			if (Comun.coincide(busca.valor(), Taller.nombre(c), c.getDni(), c.getTelefono(), c.getCorreoElectronico(),
					mats.toString())) {
				r.add(c);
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
		Taller t = Comun.t();
		List<String[]> filas = new ArrayList<>();
		filas.add(new String[] { "DNI", "Nombre", "Apellidos", "Teléfono", "Correo", "Dirección", "Vehículos",
				"Citas", "Pendiente (€)", "Moroso" });
		for (Cliente c : visibles()) {
			StringBuilder mats = new StringBuilder();
			for (Vehiculo v : t.vehiculosDe(c)) {
				mats.append(mats.length() > 0 ? ", " : "").append(v.getMatricula());
			}
			filas.add(new String[] { c.getDni(), c.getNombre(), c.getApellidos(), c.getTelefono(),
					c.getCorreoElectronico(), c.getDireccion(), mats.toString(), Integer.toString(t.citasDe(c).size()),
					Archivos.num(t.pendienteDe(c)), c.isMoroso() ? "Sí" : "No" });
		}
		Archivos.exportarCsv("clientes", filas);
	}

	static Desplegable<TipoVehiculo> desplegableTipo() {
		Desplegable<TipoVehiculo> d = new Desplegable<>(Arrays.asList(TipoVehiculo.coche, TipoVehiculo.moto,
				TipoVehiculo.furgoneta, TipoVehiculo.camion, TipoVehiculo.avion), Taller::nombreTipo);
		d.iconos(Iconos::deTipo);
		return d;
	}

	/** RF10 · Alta de cliente con su primer vehículo. */
	public static void dialogoAlta() {
		Campo dni = new Campo("12345678Z");
		Campo nombre = new Campo("Nombre");
		Campo apellidos = new Campo("Apellidos");
		Campo tel = new Campo("600 123 456");
		Campo correo = new Campo("nombre@correo.es");
		Campo dir = new Campo("Calle, número, ciudad");
		Campo mat = new Campo("1234ABC");
		Desplegable<TipoVehiculo> tipo = desplegableTipo();
		Campo marca = new Campo("Marca");
		Campo modelo = new Campo("Modelo");
		Campo anio = new Campo("2020");
		Campo km = new Campo("0", "0").sufijo("km");
		JPanel cuerpo = UI.pila(14, Form.seccion("Datos del cliente"),
				UI.rejilla(3, 14, Form.campo("DNI", dni), Form.campo("Nombre", nombre), Form.campo("Apellidos", apellidos)),
				UI.rejilla(3, 14, Form.campo("Teléfono", tel), Form.campo("Correo (opcional)", correo),
						Form.campo("Dirección (opcional)", dir)),
				Form.seccion("Primer vehículo"),
				UI.rejilla(3, 14, Form.campo("Matrícula", mat), Form.campo("Tipo", tipo), Form.campo("Año", anio)),
				UI.rejilla(3, 14, Form.campo("Marca", marca), Form.campo("Modelo", modelo), Form.campo("Kilómetros", km)),
				Form.nota("Todo cliente tiene al menos un vehículo. Podrás añadir más desde su ficha."));
		Dialogo.nuevo("Nuevo cliente", "Registra al cliente junto con su primer vehículo.")
				.icono("personaMas", Tema.Tono.ACENTO).contenido(cuerpo).ancho(720).secundario("Cancelar")
				.primario("Dar de alta", "check", () -> {
					Ctx.servicio.altaCliente(dni.valor(), Form.texto(nombre, "Nombre", true),
							Form.texto(apellidos, "Apellidos", true), tel.valor(), correo.valor(), dir.valor(), mat.valor(),
							Form.texto(marca, "Marca", true), Form.texto(modelo, "Modelo", true),
							Form.entero(anio, "Año"), Form.entero(km, "Kilómetros"), Form.eleccion(tipo, "el tipo de vehículo"));
					String d = taller.modelo.Servicio.normalizarDni(dni.valor());
					Toasts.exito("Cliente dado de alta", nombre.valor() + " " + apellidos.valor());
					javax.swing.SwingUtilities.invokeLater(() -> {
						if (Comun.t().cliente(d) != null) {
							Ctx.nav.abrir(new FichaCliente(d));
						}
					});
				}).mostrar();
	}
}
