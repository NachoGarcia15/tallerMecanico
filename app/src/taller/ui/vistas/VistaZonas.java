package taller.ui.vistas;

import java.util.List;

import javax.swing.JPanel;

import taller.modelo.Fmt;
import taller.modelo.Taller;
import taller.ui.Boton;
import taller.ui.Campo;
import taller.ui.Ctx;
import taller.ui.Desplegable;
import taller.ui.Dialogo;
import taller.ui.Disposicion;
import taller.ui.EstadoVacio;
import taller.ui.Etiqueta;
import taller.ui.Form;
import taller.ui.Graficos;
import taller.ui.Iconos;
import taller.ui.Tarjeta;
import taller.ui.Tema;
import taller.ui.Toasts;
import taller.ui.UI;
import taller.ui.Vista;
import tallermecanico.Cita;
import tallermecanico.TipoVehiculo;
import tallermecanico.ZonaTrabajo;

/** RF22 · RF23 · RF24 · Zonas de trabajo con su ocupación. */
public class VistaZonas extends Vista {

	@Override
	public String titulo() {
		return "Zonas de trabajo";
	}

	@Override
	public String seccion() {
		return "zonas";
	}

	@Override
	protected void construir() {
		Taller t = Comun.t();
		Boton hueco = Boton.secundario("Buscar hueco", "buscar");
		hueco.alClic(() -> VistaAgenda.dialogoHueco(null, null));
		Boton nueva = Boton.primario("Nueva zona", "mas");
		nueva.alClic(VistaZonas::dialogoAlta);
		cuerpo.add(cabecera("Zonas de trabajo", "Cada zona admite un tipo de vehículo y un número máximo a la vez.", hueco,
				nueva));
		if (t.zonas().isEmpty()) {
			Boton b = Boton.suave("Crear la primera zona", "mas");
			b.alClic(VistaZonas::dialogoAlta);
			cuerpo.add(enTarjeta(new EstadoVacio("zonas", "Sin zonas", "Crea zonas para poder programar citas.", b)));
			return;
		}
		JPanel rej = UI.rejilla(3, 18);
		int hoy = t.hoy();
		for (ZonaTrabajo z : t.zonas()) {
			int ocupadas = t.activasEnZona(z, hoy);
			double frac = ocupadas / (double) z.getMaxVehiculos();
			Tema.Tono tono = frac >= 1 ? Tema.Tono.PELIGRO : frac > 0 ? Tema.Tono.ACENTO : Tema.Tono.EXITO;
			List<Cita> cs = t.citasDe(z);
			long prox = cs.stream().filter(c -> c.estaProgramada()).count();
			long curso = cs.stream().filter(Cita::estaEnCurso).count();
			Tarjeta tar = new Tarjeta(new Disposicion.Pila(14));
			tar.add(UI.fila(12, DetalleCita.cuadroIcono(Iconos.deTipo(z.getTipoAdmitido()), Tema.Tono.INFO),
					UI.expandir(UI.pila(2, Etiqueta.de(z.getCodigo(), Etiqueta.Estilo.SUBTITULO),
							Etiqueta.de(Taller.nombreTipo(z.getTipoAdmitido()), Etiqueta.Estilo.SEC)))));
			JPanel centro = UI.fila(18, new Graficos.Anillo(frac, ocupadas + "/" + z.getMaxVehiculos(), tono, 84),
					UI.expandir(UI.pila(8, Comun.dato("Ocupación hoy", ocupadas == 0 ? "Libre"
							: frac >= 1 ? "Completa" : Fmt.plural(ocupadas, "vehículo", "vehículos")),
							UI.rejilla(2, 10, Comun.dato("En curso", Long.toString(curso)),
									Comun.dato("Programadas", Long.toString(prox))))));
			tar.add(centro);
			Boton cap = Boton.fantasma("Capacidad", "editar").pequeno();
			cap.alClic(() -> dialogoCapacidad(z));
			Boton ag = Boton.fantasma("Agenda", "agenda").pequeno();
			ag.alClic(() -> Ctx.nav.abrir(new VistaAgenda(z.getCodigo())));
			Boton cita = Boton.icono("calendarioMas", "Nueva cita en " + z.getCodigo());
			cita.alClic(() -> AsistenteCita.abrir(null, z.getCodigo(), null));
			tar.add(UI.fila(6, cap, ag, UI.hueco(), cita));
			rej.add(tar);
		}
		cuerpo.add(rej);
	}

	/** RF22 · Alta de zona. */
	public static void dialogoAlta() {
		Campo cod = new Campo("Z-COCHE-03");
		Desplegable<TipoVehiculo> tipo = VistaClientes.desplegableTipo();
		Campo max = new Campo("1", "1").sufijo("vehículos");
		JPanel cuerpo = UI.pila(14, UI.rejilla(2, 14, Form.campo("Código", cod), Form.campo("Tipo de vehículo", tipo)),
				UI.anchoFijo(Form.campo("Capacidad máxima", max), 220));
		Dialogo.nuevo("Nueva zona de trabajo", "Define dónde se atienden los vehículos y cuántos caben a la vez.")
				.icono("zonas", Tema.Tono.ACENTO).contenido(cuerpo).ancho(560).secundario("Cancelar")
				.primario("Crear zona", "check", () -> {
					Ctx.servicio.altaZona(cod.valor(), Form.eleccion(tipo, "el tipo de vehículo"),
							Form.entero(max, "Capacidad"));
					Toasts.exito("Zona creada", cod.valor().toUpperCase());
				}).mostrar();
	}

	/** RF24 · Cambiar la capacidad (sin dejar citas fuera). */
	static void dialogoCapacidad(ZonaTrabajo z) {
		Campo max = new Campo("Capacidad", Integer.toString(z.getMaxVehiculos())).sufijo("vehículos");
		Dialogo.nuevo("Capacidad de " + z.getCodigo(), "Número máximo de vehículos atendidos a la vez.")
				.icono("zonas", Tema.Tono.INFO)
				.contenido(UI.pila(12, UI.anchoFijo(Form.campo("Capacidad máxima", max), 220),
						Form.nota("No se puede reducir por debajo de las citas activas que coinciden en el tiempo.")))
				.ancho(480).secundario("Cancelar").primario("Guardar", "check", () -> {
					Ctx.servicio.cambiarCapacidad(z.getCodigo(), Form.entero(max, "Capacidad"));
					Toasts.exito("Capacidad actualizada", z.getCodigo());
				}).mostrar();
	}
}
