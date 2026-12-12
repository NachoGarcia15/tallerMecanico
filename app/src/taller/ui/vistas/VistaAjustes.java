package taller.ui.vistas;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

import taller.modelo.Ajustes;
import taller.modelo.Fechas;
import taller.modelo.Fmt;
import taller.ui.Boton;
import taller.ui.Campo;
import taller.ui.Ctx;
import taller.ui.Dialogo;
import taller.ui.Disposicion;
import taller.ui.Etiqueta;
import taller.ui.Form;
import taller.ui.Interruptor;
import taller.ui.Segmentado;
import taller.ui.Tarjeta;
import taller.ui.Tema;
import taller.ui.Toasts;
import taller.ui.UI;
import taller.ui.Vista;

/** RF03 · RF04 · RF05 · RF07 · Ajustes de la aplicación y gestión de los datos. */
public class VistaAjustes extends Vista {

	private static final DateTimeFormatter DMY = DateTimeFormatter.ofPattern("dd/MM/yyyy");

	@Override
	public String titulo() {
		return "Ajustes";
	}

	@Override
	public String seccion() {
		return "ajustes";
	}

	@Override
	protected void construir() {
		cuerpo.add(cabecera("Ajustes", "Apariencia, calendario y datos del taller."));

		// apariencia
		Tarjeta ap = new Tarjeta(new Disposicion.Pila(12));
		ap.add(titulo("Apariencia"));
		Segmentado tema = new Segmentado("Claro", "Oscuro").iconos("sol", "luna");
		tema.seleccionar(Tema.oscuro() ? 1 : 0, false);
		tema.alCambiar(i -> {
			if ((i == 1) != Tema.oscuro()) {
				Ctx.ventana.alternarTema();
			}
		});
		ap.add(fila("Tema", "Elige entre el modo claro y el oscuro. También desde la barra lateral.", tema));
		java.util.List<Double> niveles = taller.ui.Zoom.permitidos();
		String[] etiquetas = new String[niveles.size()];
		int sel = 0;
		for (int i = 0; i < niveles.size(); i++) {
			etiquetas[i] = taller.ui.Zoom.texto(niveles.get(i));
			if (Math.abs(niveles.get(i) - taller.ui.Zoom.actual()) < 0.001) {
				sel = i;
			}
		}
		Segmentado zoom = new Segmentado(etiquetas);
		zoom.seleccionar(sel, false);
		zoom.alCambiar(i -> taller.ui.Zoom.cambiar(niveles.get(i)));
		ap.add(fila("Tamaño de la interfaz (zoom)", "Agranda o reduce todos los elementos. También con Ctrl + y Ctrl − "
				+ "(Ctrl 0 vuelve al 100 %). La aplicación se reabre al momento para aplicarlo.", zoom));
		cuerpo.add(ap);

		// calendario
		Tarjeta cal = new Tarjeta(new Disposicion.Pila(12));
		cal.add(titulo("Calendario"));
		Interruptor reales = new Interruptor(Ajustes.fechasReales());
		reales.alCambiar(b -> {
			Ajustes.setFechasReales(b);
			Ctx.ventana.preferenciasCambiadas();
		});
		cal.add(fila("Mostrar fechas reales", "El modelo cuenta el tiempo en días (día 0, 1, 2…). Con esta opción se "
				+ "muestran como fechas del calendario; sin ella, como «Día N».", reales));
		Campo base = new Campo("dd/mm/aaaa", Ajustes.fechaBase().format(DMY));
		Boton guardar = Boton.secundario("Aplicar", "check").pequeno();
		guardar.alClic(() -> {
			try {
				LocalDate f = LocalDate.parse(base.valor(), DMY);
				Ajustes.setFechaBase(f);
				Ctx.ventana.preferenciasCambiadas();
				Toasts.exito("Fecha base actualizada", "El día 0 es ahora el " + Fechas.larga(0)
						+ "; hoy es el " + Fechas.larga(Comun.hoy()) + ".");
			} catch (DateTimeParseException e) {
				base.setError(true);
				Toasts.error("Fecha no válida", "Escríbela como dd/mm/aaaa, por ejemplo 02/11/2026.");
			}
		});
		cal.add(fila("Fecha del día 0", "Fecha real que corresponde al día 0 del reloj del taller. Hoy es el día "
				+ Comun.hoy() + " (" + Fechas.larga(Comun.hoy()) + ").", UI.fila(8, UI.anchoFijo(base, 140), guardar)));
		cuerpo.add(cal);

		// datos
		Tarjeta datos = new Tarjeta(new Disposicion.Pila(12));
		datos.add(titulo("Datos"));
		datos.add(fila("Guardado automático", "Cada operación se guarda al instante en el diario del taller ("
				+ Fmt.plural(Comun.t().historial().size(), "operación", "operaciones") + "). Al abrir la aplicación se "
				+ "reconstruye todo a partir de él.", Etiqueta.de("Activo", Etiqueta.Estilo.DESTACADO)
						.color(() -> Tema.p().exito)));
		datos.add(fila("Ubicación", Ctx.servicio.diario().getFichero().toAbsolutePath().toString(), null));
		Boton demo = Boton.secundario("Restablecer demostración", "refrescar");
		demo.alClic(() -> Dialogo.confirmar("¿Restablecer los datos de demostración?",
				"Se borrarán todos los datos actuales del taller y se cargará de nuevo el taller de ejemplo. "
						+ "Esta acción no se puede deshacer.",
				"Restablecer", true, () -> {
					Ctx.servicio.reiniciar(true);
					Ajustes.setAlertasVistas(Comun.t().alertas().size());
					Ajustes.setFechaBase(LocalDate.of(2026, 11, 2));
					Ctx.nav.seccion("inicio");
					Toasts.exito("Demostración cargada", "Taller de ejemplo listo.");
				}));
		Boton vacio = Boton.peligro("Empezar vacío", "basura");
		vacio.alClic(() -> Dialogo.confirmar("¿Empezar con el taller vacío?",
				"Se borrarán todos los clientes, citas, facturas, personal, zonas y repuestos. "
						+ "Esta acción no se puede deshacer.",
				"Borrar todo", true, () -> {
					Ctx.servicio.reiniciar(false);
					Ajustes.setAlertasVistas(0);
					Ctx.nav.seccion("inicio");
					Toasts.exito("Taller vacío", "Empieza dando de alta zonas, personal y clientes.");
				}));
		datos.add(fila("Restablecer", "Vuelve a cargar el taller de ejemplo o empieza desde cero.",
				UI.fila(8, demo, vacio)));
		cuerpo.add(datos);

		// acerca de
		Tarjeta acerca = new Tarjeta(new Disposicion.Pila(8));
		acerca.add(titulo("Acerca de Rodaje"));
		acerca.add(Form.nota("Aplicación de escritorio para la gestión de un taller mecánico construida sobre el modelo "
				+ "de dominio del proyecto (paquete tallermecanico), que se usa sin modificar. Pone en práctica sus "
				+ "patrones: State (estados de la cita), Observer (alertas de stock a los jefes), Decorator (extras del "
				+ "lavado), Iterator (facturas pendientes del cliente) y Singleton (reloj del taller)."));
		acerca.add(Etiqueta.de("Atajos: Ctrl+K buscar · Ctrl +/− zoom · Alt+← volver · Esc cerrar · Intro confirmar",
				Etiqueta.Estilo.PEQUENA));
		cuerpo.add(acerca);
	}

	private static javax.swing.JComponent fila(String titulo, String texto, javax.swing.JComponent control) {
		javax.swing.JPanel f = UI.fila(24);
		javax.swing.JPanel t = UI.pila(3, Etiqueta.de(titulo, Etiqueta.Estilo.DESTACADO), Form.nota(texto));
		f.add(UI.expandir(t));
		if (control != null) {
			f.add(control);
		}
		return f;
	}
}
