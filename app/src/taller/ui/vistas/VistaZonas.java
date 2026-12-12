package taller.ui.vistas;

import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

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
import taller.ui.Iconos;
import taller.ui.Ocupacion;
import taller.ui.Tarjeta;
import taller.ui.Tema;
import taller.ui.Toasts;
import taller.ui.UI;
import taller.ui.Vista;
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
		cuerpo.add(cabecera("Zonas de trabajo", "Plazas ocupadas en los próximos 14 días. Cada zona admite un solo tipo de vehículo.", hueco,
				nueva));
		if (t.zonas().isEmpty()) {
			Boton b = Boton.suave("Crear la primera zona", "mas");
			b.alClic(VistaZonas::dialogoAlta);
			cuerpo.add(enTarjeta(new EstadoVacio("zonas", "Sin zonas", "Crea zonas para poder programar citas.", b)));
			return;
		}
		Tarjeta lista = new Tarjeta(new Disposicion.Pila(0));
		lista.padding(8, 22, 8, 16);
		int hoy = t.hoy();
		for (ZonaTrabajo z : t.zonas()) {
			int ocupadas = t.activasEnZona(z, hoy);
			Boton cap = Boton.fantasma("Capacidad", null).pequeno();
			cap.alClic(() -> dialogoCapacidad(z));
			Boton ag = Boton.fantasma("Agenda", null).pequeno();
			ag.alClic(() -> Ctx.nav.abrir(new VistaAgenda(z.getCodigo())));
			Boton cita = Boton.icono("calendarioMas", "Nueva cita en " + z.getCodigo());
			cita.alClic(() -> AsistenteCita.abrir(null, z.getCodigo(), null));
			JPanel nombre = UI.pila(2, Etiqueta.de(z.getCodigo(), Etiqueta.Estilo.TITULO).fuente(Tema.titular(16f)),
					Etiqueta.de(Taller.nombreTipo(z.getTipoAdmitido()), Etiqueta.Estilo.SEC));
			JPanel estado = UI.pila(2,
					Etiqueta.de(ocupadas == 0 ? "Libre" : ocupadas >= z.getMaxVehiculos() ? "Completa" : "Quedan plazas",
							Etiqueta.Estilo.DESTACADO),
					Etiqueta.de(ocupadas + " de " + z.getMaxVehiculos() + " hoy", Etiqueta.Estilo.SEC));
			JPanel fila = UI.fila(14, DetalleCita.cuadroIcono(Iconos.deTipo(z.getTipoAdmitido()), Tema.Tono.NEUTRO),
					UI.expandir(nombre), UI.anchoFijo(estado, 104), new Ocupacion(t, z),
					UI.fila(2, cap, ag, cita));
			fila.setBorder(new EmptyBorder(18, 0, 14, 0));
			lista.add(fila);
		}
		cuerpo.add(lista);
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
