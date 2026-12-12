package taller.ui.vistas;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

import taller.modelo.Entrada;
import taller.modelo.Fechas;
import taller.modelo.Fmt;
import taller.ui.Boton;
import taller.ui.Campo;
import taller.ui.Disposicion;
import taller.ui.Etiqueta;
import taller.ui.EstadoVacio;
import taller.ui.FilaLista;
import taller.ui.Segmentado;
import taller.ui.Tarjeta;
import taller.ui.UI;
import taller.ui.Vista;

/** RF09 · Registro de actividad: todo lo que se ha hecho en el taller, agrupado por día. */
public class VistaActividad extends Vista {

	private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("d MMM yyyy, HH:mm", Fechas.ES);
	private final Campo busca = new Campo("Buscar en la actividad").icono("buscar");
	private final Segmentado filtro = new Segmentado("Todo", "Citas", "Clientes", "Personal", "Almacén", "Facturación");
	private int limite = 150;

	public VistaActividad() {
		busca.alCambiar(this::refrescarLista);
		filtro.alCambiar(i -> refrescarLista());
	}

	@Override
	public String titulo() {
		return "Actividad";
	}

	@Override
	public String seccion() {
		return "actividad";
	}

	private void refrescarLista() {
		limite = 150;
		refrescar();
	}

	private boolean pasa(Entrada e) {
		String c = e.categoria() == null ? "" : e.categoria();
		boolean ok = switch (filtro.sel()) {
			case 1 -> c.equals("cita") || c.equals("intervencion") || c.equals("reloj");
			case 2 -> c.equals("cliente") || c.equals("vehiculo");
			case 3 -> c.equals("personal");
			case 4 -> c.equals("almacen");
			case 5 -> c.equals("factura") || c.equals("pago");
			default -> true;
		};
		return ok && Comun.coincide(busca.valor(), e.descripcion());
	}

	static String icono(String cat) {
		return switch (cat == null ? "" : cat) {
			case "cita" -> "#ACENTO:citas";
			case "intervencion" -> "#ACENTO:llave";
			case "reloj" -> "#INFO:reloj";
			case "cliente" -> "#INFO:clientes";
			case "vehiculo" -> "#INFO:coche";
			case "personal" -> "#VIOLETA:personal";
			case "zona" -> "#VIOLETA:zonas";
			case "almacen" -> "#AVISO:caja";
			case "factura" -> "#EXITO:facturas";
			case "pago" -> "#EXITO:dinero";
			default -> "#NEUTRO:actividad";
		};
	}

	@Override
	protected void construir() {
		List<Entrada> todas = Comun.t().historial();
		cuerpo.add(cabecera("Actividad", Fmt.plural(todas.size(), "operación registrada", "operaciones registradas")
				+ ". Se guardan automáticamente al momento."));
		cuerpo.add(UI.fila(14, UI.anchoFijo(busca, 340), UI.hueco(), filtro));
		List<Entrada> lista = new ArrayList<>();
		for (int i = todas.size() - 1; i >= 0; i--) {
			if (pasa(todas.get(i))) {
				lista.add(todas.get(i));
			}
		}
		if (lista.isEmpty()) {
			cuerpo.add(enTarjeta(new EstadoVacio("actividad", "Sin actividad", "No hay operaciones que coincidan.")));
			return;
		}
		Tarjeta tar = null;
		int dia = Integer.MIN_VALUE;
		int n = 0;
		for (Entrada e : lista) {
			if (n++ >= limite) {
				break;
			}
			if (e.dia() != dia) {
				dia = e.dia();
				tar = new Tarjeta(new Disposicion.Pila(0));
				tar.padding(8, 14, 8, 14);
				JPanel fecha = UI.pila(0, Etiqueta.de(Fmt.capitalizar(Fechas.corta(dia)), Etiqueta.Estilo.TITULO),
						Etiqueta.de("Día " + dia + " del taller", Etiqueta.Estilo.SEC));
				fecha.setBorder(new EmptyBorder(14, 0, 0, 0));
				fecha.setPreferredSize(new Dimension(150, 60));
				JPanel bloque = UI.panel(new BorderLayout());
				bloque.add(fecha, BorderLayout.WEST);
				bloque.add(tar, BorderLayout.CENTER);
				cuerpo.add(bloque);
			}
			String hora = HORA.format(Instant.ofEpochMilli(e.instante()).atZone(ZoneId.systemDefault()));
			tar.add(new FilaLista(icono(e.categoria()), e.descripcion(), null, Etiqueta.de(hora, Etiqueta.Estilo.PEQUENA)));
		}
		if (lista.size() > limite) {
			Boton mas = Boton.secundario("Mostrar más", "chevronAbajo");
			mas.alClic(() -> {
				limite += 150;
				refrescar();
			});
			cuerpo.add(UI.fila(0, UI.hueco(), mas, UI.hueco()));
		}
	}
}
