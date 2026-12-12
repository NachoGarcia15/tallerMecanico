package taller.ui.vistas;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

import taller.modelo.ErrorNegocio;
import taller.modelo.Fechas;
import taller.modelo.Fmt;
import taller.modelo.Reglas;
import taller.modelo.Taller;
import taller.ui.AgendaGantt;
import taller.ui.Boton;
import taller.ui.Campo;
import taller.ui.Ctx;
import taller.ui.Desplegable;
import taller.ui.Dialogo;
import taller.ui.EstadoVacio;
import taller.ui.Etiqueta;
import taller.ui.Form;
import taller.ui.Interruptor;
import taller.ui.Segmentado;
import taller.ui.Tarjeta;
import taller.ui.Tema;
import taller.ui.UI;
import taller.ui.Vista;
import tallermecanico.Vehiculo;
import tallermecanico.ZonaTrabajo;

/** RF26 · Agenda visual por zonas y días; RF30 · búsqueda de huecos. */
public class VistaAgenda extends Vista {

	private int desde = -1;
	private int dias = 14;
	private boolean canceladas;
	private final String zonaFoco;

	public VistaAgenda() {
		this(null);
	}

	public VistaAgenda(String zonaFoco) {
		this.zonaFoco = zonaFoco;
	}

	@Override
	public String titulo() {
		return zonaFoco == null ? "Agenda" : "Agenda de " + zonaFoco;
	}

	@Override
	public String seccion() {
		return zonaFoco == null ? "agenda" : "zonas";
	}

	@Override
	protected void construir() {
		Taller t = Comun.t();
		if (desde < 0) {
			desde = Math.max(0, t.hoy() - 2);
		}
		Boton hueco = Boton.secundario("Buscar hueco", "buscar");
		hueco.alClic(() -> dialogoHueco(null, null));
		Boton nueva = Boton.primario("Nueva cita", "calendarioMas");
		nueva.alClic(() -> AsistenteCita.abrir(null, zonaFoco, null));
		String rango = Fechas.reales()
				? Fmt.capitalizar(Fechas.media(desde)) + " – " + Fechas.media(desde + dias - 1)
				: "Días " + desde + " a " + (desde + dias - 1);
		cuerpo.add(cabecera(titulo(), rango + ". Pulsa un hueco libre para dar una cita.", hueco, nueva));

		Boton ant = Boton.icono("chevronIzq", "Anterior");
		ant.alClic(() -> {
			desde = Math.max(0, desde - 7);
			refrescar();
		});
		Boton sig = Boton.icono("chevronDer", "Siguiente");
		sig.alClic(() -> {
			desde += 7;
			refrescar();
		});
		Boton hoyB = Boton.secundario("Hoy", null).pequeno();
		hoyB.alClic(() -> {
			desde = Math.max(0, t.hoy() - 2);
			refrescar();
		});
		Segmentado escala = new Segmentado("2 semanas", "4 semanas");
		escala.seleccionar(dias == 14 ? 0 : 1, false);
		escala.alCambiar(i -> {
			dias = i == 0 ? 14 : 28;
			refrescar();
		});
		Interruptor ic = new Interruptor(canceladas);
		ic.alCambiar(b -> {
			canceladas = b;
			refrescar();
		});
		JPanel barra = UI.fila(8, ant, hoyB, sig, UI.espacio(8, 1), escala, UI.hueco(),
				Etiqueta.de("Mostrar canceladas", Etiqueta.Estilo.SEC), ic);
		cuerpo.add(barra);

		List<ZonaTrabajo> zonas = new ArrayList<>();
		for (ZonaTrabajo z : t.zonas()) {
			if (zonaFoco == null || z.getCodigo().equals(zonaFoco)) {
				zonas.add(z);
			}
		}
		Tarjeta tarjeta = new Tarjeta(new BorderLayout());
		tarjeta.padding(10, 0, 4, 0);
		if (zonas.isEmpty()) {
			Boton b = Boton.suave("Crear una zona", "mas");
			b.alClic(VistaZonas::dialogoAlta);
			tarjeta.add(new EstadoVacio("zonas", "Sin zonas de trabajo", "Crea una zona para empezar a programar citas.", b));
		} else {
			AgendaGantt g = new AgendaGantt(t, zonas, desde, dias, canceladas, true);
			g.alClicCita(c -> Ctx.nav.abrir(new DetalleCita(t.id(c))));
			g.alClicVacio((z, d) -> AsistenteCita.abrir(null, z.getCodigo(), d));
			tarjeta.add(g);
		}
		cuerpo.add(tarjeta);
		cuerpo.add(leyenda());
	}

	private static JComponent leyenda() {
		JPanel f = UI.fila(18);
		Object[][] items = { { "Programada", Tema.Tono.INFO }, { "En curso", Tema.Tono.SENAL },
				{ "Completada", Tema.Tono.EXITO }, { "Cancelada", Tema.Tono.NEUTRO } };
		for (Object[] it : items) {
			Tema.Tono tono = (Tema.Tono) it[1];
			JComponent m = new JComponent() {
				@Override
				public Dimension getPreferredSize() {
					return new Dimension(22, 14);
				}

				@Override
				protected void paintComponent(Graphics g0) {
					Graphics2D g = Tema.g2(g0);
					Tema.Paleta p = Tema.p();
					RoundRectangle2D.Double f = new RoundRectangle2D.Double(0.8, 1.8, 20, 11, 5, 5);
					if (tono != Tema.Tono.NEUTRO) {
						g.setColor(tono == Tema.Tono.SENAL ? p.senal : tono == Tema.Tono.INFO ? p.superficie : p.borde);
						g.fill(f);
					}
					if (tono == Tema.Tono.INFO || tono == Tema.Tono.NEUTRO) {
						g.setColor(tono == Tema.Tono.INFO ? p.acento : p.textoTer);
						g.draw(f);
					}
					g.dispose();
				}
			};
			f.add(UI.fila(7, m, Etiqueta.de((String) it[0], Etiqueta.Estilo.SEC)));
		}
		f.setBorder(new EmptyBorder(0, 4, 0, 4));
		return f;
	}

	/** RF30 · Comprueba disponibilidad y sugiere el primer hueco libre. */
	public static void dialogoHueco(String zonaInicial, String matriculaInicial) {
		Taller t = Comun.t();
		List<ZonaTrabajo> zonas = new ArrayList<>(t.zonas());
		Desplegable<ZonaTrabajo> zona = new Desplegable<>(zonas,
				z -> z.getCodigo() + " · " + Taller.nombreTipo(z.getTipoAdmitido()) + " · " + z.getMaxVehiculos() + " plazas");
		zona.iconos(z -> taller.ui.Iconos.deTipo(z.getTipoAdmitido()));
		zona.placeholder("Elige una zona");
		List<Vehiculo> vs = new ArrayList<>();
		vs.add(null);
		vs.addAll(t.vehiculos());
		Desplegable<Vehiculo> veh = new Desplegable<>(vs,
				v -> v == null ? "Cualquier vehículo (solo capacidad de la zona)"
						: v.getMatricula() + " · " + Taller.modelo(v) + " · " + Taller.nombre(v.getPropietario()));
		Campo dur = new Campo("Días", "1").sufijo("días");
		Campo desdeC = new Campo("Desde el día", Integer.toString(t.hoy()));
		desdeC.sufijo(Fechas.reales() ? "nº de día" : "día");
		Etiqueta desdeTxt = Etiqueta.de(Fechas.larga(t.hoy()), Etiqueta.Estilo.PEQUENA);
		desdeC.alCambiar(() -> {
			try {
				desdeTxt.setText(Fechas.larga(Integer.parseInt(desdeC.valor())));
			} catch (RuntimeException e) {
				desdeTxt.setText("Escribe un número de día");
			}
		});
		if (zonaInicial != null) {
			for (ZonaTrabajo z : zonas) {
				if (z.getCodigo().equals(zonaInicial)) {
					zona.setSelectedItem(z);
				}
			}
		}
		if (matriculaInicial != null) {
			veh.setSelectedItem(t.vehiculo(matriculaInicial));
		}
		Etiqueta resultado = Etiqueta.de(" ", Etiqueta.Estilo.SUBTITULO);
		Etiqueta detalle = Etiqueta.de(" ", Etiqueta.Estilo.SEC);
		Tarjeta res = new Tarjeta(new taller.ui.Disposicion.Pila(4));
		res.padding(14, 16, 14, 16).fondo(() -> Tema.p().acentoSuave);
		res.add(resultado);
		res.add(detalle);
		res.setVisible(false);
		JPanel cuerpo = UI.pila(14, Form.campo("Zona de trabajo", zona), Form.campo("Vehículo", veh),
				UI.rejilla(2, 14, Form.campo("Duración", dur), UI.pila(6, Form.campo("Buscar desde el día", desdeC), desdeTxt)),
				res);
		int[] encontrado = { -1 };
		Dialogo d = Dialogo.nuevo("Buscar hueco libre",
				"Comprueba la disponibilidad de una zona (y del vehículo) y te sugiere el primer intervalo libre.")
				.icono("buscar", Tema.Tono.INFO).contenido(cuerpo).ancho(560);
		Boton crear = Boton.secundario("Crear cita ahí", "calendarioMas");
		crear.setVisible(false);
		crear.alClic(() -> {
			d.cerrar();
			Vehiculo v = veh.sel();
			AsistenteCita.abrirCon(v == null ? null : v.getMatricula(), zona.sel().getCodigo(), encontrado[0],
					Integer.parseInt(dur.valor()));
		});
		d.secundario("Cerrar");
		d.boton(crear);
		d.primario("Buscar", "buscar", () -> {
			ZonaTrabajo z = Form.eleccion(zona, "una zona");
			int n = Form.entero(dur, "Duración");
			int desde = Form.entero(desdeC, "Desde el día");
			if (n < 1 || n > 365) {
				throw new ErrorNegocio("La duración debe estar entre 1 y 365 días.");
			}
			Vehiculo v = veh.sel();
			if (v != null && v.getTipo() != z.getTipoAdmitido()) {
				throw new ErrorNegocio("La zona " + z.getCodigo() + " solo admite vehículos de tipo "
						+ Taller.nombreTipo(z.getTipoAdmitido()).toLowerCase() + " (regla 12 del modelo).");
			}
			int ini = Math.max(desde, t.hoy());
			Reglas.Ocupacion o = Reglas.ocupacion(t, v, z, ini, n);
			int h = Reglas.primerHueco(t, v, z, ini, n);
			res.setVisible(true);
			if (h < 0) {
				resultado.setText("No hay huecos en los próximos dos años");
				detalle.setText("Prueba con otra zona o una duración menor.");
				crear.setVisible(false);
			} else {
				encontrado[0] = h;
				String est = o == Reglas.Ocupacion.OCUPADO ? "El día pedido está completo. " : "";
				resultado.setText(h == ini ? "Libre: puedes empezar " + Fechas.relativa(h, t.hoy())
						: "Primer hueco: " + Fechas.larga(h));
				detalle.setText(est + "Intervalo " + Fechas.rango(h, h + n) + " en " + z.getCodigo()
						+ (o == Reglas.Ocupacion.PARCIAL && h == ini ? " (la zona ya tiene otras citas esos días)" : "")
						+ ".");
				crear.setVisible(true);
			}
			d.limpiarError();
			throw new Dialogo.SinCerrar();
		});
		d.mostrar();
	}
}
