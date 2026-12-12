package taller.ui.vistas;

import java.util.ArrayList;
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
import taller.ui.Etiqueta;
import taller.ui.Form;
import taller.ui.Interruptor;
import taller.ui.Segmentado;
import taller.ui.Tabla;
import taller.ui.Tema;
import taller.ui.Toasts;
import taller.ui.UI;
import taller.ui.Vista;
import tallermecanico.Empleado;
import tallermecanico.Intervencion;
import tallermecanico.Jefe;
import tallermecanico.Mecanico;
import tallermecanico.TipoVehiculo;

/** RF17 · RF18 · Personal: mecánicos y jefes de taller. */
public class VistaPersonal extends Vista {

	private final Campo busca = new Campo("Buscar por nombre o DNI").icono("buscar");
	private final Segmentado filtro = new Segmentado("Todos", "Mecánicos", "Jefes");
	private final Desplegable<TipoVehiculo> especialidad;
	private final Tabla<Empleado> tabla = new Tabla<>();

	public VistaPersonal() {
		Taller t = Comun.t();
		List<TipoVehiculo> tipos = new ArrayList<>();
		tipos.add(null);
		tipos.addAll(List.of(TipoVehiculo.coche, TipoVehiculo.moto, TipoVehiculo.furgoneta, TipoVehiculo.camion,
				TipoVehiculo.avion));
		especialidad = new Desplegable<>(tipos, x -> x == null ? "Todas las especialidades" : Taller.nombreTipo(x));
		tabla.col("Empleado", 0, Tabla.Tipo.AVATAR, e -> new Tabla.Avatar(Taller.iniciales(e), Taller.nombre(e), e.getDni()))
				.col("Puesto", 200, Tabla.Tipo.DOBLE, e -> new String[] { Taller.rol(e),
						e instanceof Mecanico m ? "Especialista en " + Taller.nombreTipo(m.getEspecialidad()).toLowerCase()
								: "Supervisa " + Fmt.plural(t.supervisadasPor((Jefe) e).size(), "reparación", "reparaciones") })
				.col("Antigüedad", 110, Tabla.Tipo.TEXTO, e -> Fmt.plural(e.getAntiguedad(), "año", "años"))
				.col("Salario", 120, Tabla.Tipo.MONEDA, Empleado::getSalario)
				.col("Horas trabajadas", 190, Tabla.Tipo.BARRA, e -> {
					if (!(e instanceof Mecanico m)) {
						return null;
					}
					double max = 1;
					for (Mecanico x : t.mecanicos()) {
						max = Math.max(max, t.horasDe(x));
					}
					return new Tabla.Barra(t.horasDe(m) / max, Fmt.horas(t.horasDe(m)), Tema.Tono.ACENTO);
				})
				.col("Estado", 175, Tabla.Tipo.CHIP, e -> {
					if (e instanceof Mecanico m) {
						Intervencion i = t.intervencionEnCurso(m);
						return i != null ? new Chip.Spec("Trabajando en " + t.id(i), Tema.Tono.SENAL)
								: new Chip.Spec("Disponible", Tema.Tono.EXITO);
					}
					int n = ((Jefe) e).getAlertasStock().size();
					return n > 0 ? new Chip.Spec(Fmt.plural(n, "alerta", "alertas"), Tema.Tono.AVISO)
							: new Chip.Spec("Sin alertas", Tema.Tono.NEUTRO);
				})
				.alClic(e -> Ctx.nav.abrir(new FichaEmpleado(e.getDni())))
				.vacio("No hay personal", "Da de alta mecánicos y jefes de taller.");
		busca.alCambiar(this::filtrar);
		filtro.alCambiar(i -> {
			especialidad.setVisible(i != 2);
			filtrar();
		});
		especialidad.alCambiar(this::filtrar);
	}

	@Override
	public String titulo() {
		return "Personal";
	}

	@Override
	public String seccion() {
		return "personal";
	}

	@Override
	protected void construir() {
		Taller t = Comun.t();
		Boton csv = Boton.secundario("Exportar CSV", "descargar");
		csv.alClic(this::exportar);
		Boton jefe = Boton.secundario("Nuevo jefe", "escudo");
		jefe.alClic(VistaPersonal::dialogoJefe);
		Boton mec = Boton.primario("Nuevo mecánico", "personaMas");
		mec.alClic(VistaPersonal::dialogoMecanico);
		filtro.setOpciones("Todos · " + t.empleados().size(), "Mecánicos · " + t.mecanicos().size(),
				"Jefes · " + t.jefes().size());
		cuerpo.add(cabecera("Personal", "Mecánicos y jefes de taller.", csv, jefe, mec));
		cuerpo.add(UI.fila(14, UI.anchoFijo(busca, 320), UI.anchoFijo(especialidad, 230), UI.hueco(), filtro));
		cuerpo.add(enTarjeta(tabla));
		filtrar();
	}

	private List<Empleado> visibles() {
		List<Empleado> r = new ArrayList<>();
		for (Empleado e : Comun.t().empleados()) {
			if (filtro.sel() == 1 && !(e instanceof Mecanico)) {
				continue;
			}
			if (filtro.sel() == 2 && !(e instanceof Jefe)) {
				continue;
			}
			TipoVehiculo esp = especialidad.sel();
			if (esp != null && filtro.sel() != 2 && !(e instanceof Mecanico m && m.getEspecialidad() == esp)) {
				continue;
			}
			if (Comun.coincide(busca.valor(), Taller.nombre(e), e.getDni(), Taller.rol(e))) {
				r.add(e);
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
		filas.add(new String[] { "DNI", "Nombre", "Apellidos", "Puesto", "Especialidad", "Teléfono", "Correo",
				"Antigüedad (años)", "Salario (€)", "Horas trabajadas" });
		for (Empleado e : visibles()) {
			filas.add(new String[] { e.getDni(), e.getNombre(), e.getApellidos(), Taller.rol(e),
					e instanceof Mecanico m ? Taller.nombreTipo(m.getEspecialidad()) : "", e.getTelefono(),
					e.getCorreoElectronico(), Integer.toString(e.getAntiguedad()), Archivos.num(e.getSalario()),
					e instanceof Mecanico m ? Archivos.num(t.horasDe(m)) : "" });
		}
		Archivos.exportarCsv("personal", filas);
	}

	private static Campo[] camposPersona(JPanel cuerpo) {
		Campo dni = new Campo("12345678Z");
		Campo nombre = new Campo("Nombre");
		Campo apellidos = new Campo("Apellidos");
		Campo tel = new Campo("600 123 456");
		Campo correo = new Campo("nombre@taller.es");
		Campo antig = new Campo("0", "0").sufijo("años");
		Campo salario = new Campo("1.500", "1500").sufijo("€");
		cuerpo.add(UI.rejilla(3, 14, Form.campo("DNI", dni), Form.campo("Nombre", nombre),
				Form.campo("Apellidos", apellidos)));
		cuerpo.add(UI.rejilla(2, 14, Form.campo("Teléfono", tel), Form.campo("Correo (opcional)", correo)));
		cuerpo.add(UI.rejilla(2, 14, Form.campo("Antigüedad", antig), Form.campo("Salario bruto mensual", salario)));
		return new Campo[] { dni, nombre, apellidos, tel, correo, antig, salario };
	}

	/** RF17 · Alta de mecánico con su especialidad. */
	public static void dialogoMecanico() {
		JPanel cuerpo = UI.pila(14);
		Campo[] c = camposPersona(cuerpo);
		Desplegable<TipoVehiculo> esp = VistaClientes.desplegableTipo();
		cuerpo.add(Form.campo("Especialidad", esp, "Solo podrá trabajar en vehículos de este tipo (regla 22 del modelo)."));
		Dialogo.nuevo("Nuevo mecánico", "Alta de un mecánico en la plantilla.").icono("personaMas", Tema.Tono.ACENTO)
				.contenido(cuerpo).ancho(680).secundario("Cancelar").primario("Dar de alta", "check", () -> {
					Ctx.servicio.altaMecanico(c[0].valor(), Form.texto(c[1], "Nombre", true),
							Form.texto(c[2], "Apellidos", true), c[3].valor(), c[4].valor(), Form.entero(c[5], "Antigüedad"),
							Form.decimal(c[6], "Salario"), Form.eleccion(esp, "la especialidad"));
					Toasts.exito("Mecánico dado de alta", c[1].valor() + " " + c[2].valor());
				}).mostrar();
	}

	/** RF17 · Alta de jefe de taller (opcionalmente suscrito a todas las alertas de stock). */
	public static void dialogoJefe() {
		JPanel cuerpo = UI.pila(14);
		Campo[] c = camposPersona(cuerpo);
		Interruptor sus = new Interruptor(true);
		cuerpo.add(UI.fila(10, sus, Etiqueta.de("Recibir las alertas de stock de todos los repuestos",
				Etiqueta.Estilo.CUERPO)));
		Dialogo.nuevo("Nuevo jefe de taller", "Los jefes supervisan reparaciones graves y reciben alertas de stock.")
				.icono("escudo", Tema.Tono.ACENTO).contenido(cuerpo).ancho(680).secundario("Cancelar")
				.primario("Dar de alta", "check", () -> {
					Ctx.servicio.altaJefe(c[0].valor(), Form.texto(c[1], "Nombre", true),
							Form.texto(c[2], "Apellidos", true), c[3].valor(), c[4].valor(), Form.entero(c[5], "Antigüedad"),
							Form.decimal(c[6], "Salario"), sus.activo());
					Toasts.exito("Jefe de taller dado de alta", c[1].valor() + " " + c[2].valor());
				}).mostrar();
	}
}
