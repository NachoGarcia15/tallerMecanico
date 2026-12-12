package taller.ui.vistas;

import java.awt.CardLayout;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JComponent;
import javax.swing.JPanel;

import taller.modelo.Comando;
import taller.modelo.ErrorNegocio;
import taller.modelo.Fmt;
import taller.modelo.Servicio;
import taller.modelo.Taller;
import taller.ui.Campo;
import taller.ui.Desplegable;
import taller.ui.Etiqueta;
import taller.ui.Form;
import taller.ui.Interruptor;
import taller.ui.Segmentado;
import taller.ui.Tarjeta;
import taller.ui.Tema;
import taller.ui.UI;
import tallermecanico.ComponenteLavado;
import tallermecanico.Encerado;
import tallermecanico.GravedadAveria;
import tallermecanico.Jefe;
import tallermecanico.Ozono;
import tallermecanico.TipoLavado;

/** Formulario para una intervención nueva: revisión (RF31), reparación (RF33) o lavado con extras (RF35). */
public class FormIntervencion {

	private final Segmentado tipo = new Segmentado("Revisión", "Reparación", "Lavado").iconos("revision", "llave", "gota");
	private final Campo descripcion = new Campo("Descripción breve del trabajo");
	// revisión
	private final Campo diagnostico = new Campo("Diagnóstico (opcional; se puede completar después)");
	private final Interruptor apto = new Interruptor(true);
	// reparación
	private final Campo averia = new Campo("Qué avería tiene el vehículo");
	private final Segmentado gravedad = new Segmentado("Leve", "Media", "Grave");
	private final Desplegable<Jefe> supervisor;
	private final Etiqueta notaGrave = Etiqueta.de("Las averías graves deben estar supervisadas por un jefe de taller.",
			Etiqueta.Estilo.PEQUENA);
	// lavado
	private final Segmentado tipoLavado = new Segmentado("Interior", "Exterior", "Ambos");
	private final Interruptor encerado = new Interruptor(false);
	private final Interruptor ozono = new Interruptor(false);
	private final Etiqueta precio = Etiqueta.de("", Etiqueta.Estilo.NUMERO);
	private final Etiqueta desglose = Etiqueta.de("", Etiqueta.Estilo.SEC);
	private final JPanel panel;
	private Runnable alCambiarTipo;

	public void alCambiarTipo(Runnable r) {
		this.alCambiarTipo = r;
	}

	public FormIntervencion() {
		List<Jefe> jefes = new ArrayList<>();
		jefes.add(null);
		jefes.addAll(Comun.t().jefes());
		supervisor = new Desplegable<>(jefes, j -> j == null ? "Sin supervisor" : Taller.nombre(j));
		gravedad.seleccionar(1, false);
		tipoLavado.seleccionar(2, false);

		JPanel rev = UI.pila(14, Form.campo("Diagnóstico", diagnostico),
				UI.fila(10, apto, Etiqueta.de("El vehículo es apto (ha pasado la revisión)", Etiqueta.Estilo.CUERPO)));
		JPanel rep = UI.pila(14, Form.campo("Avería", averia),
				UI.rejilla(2, 14, Form.campo("Gravedad", gravedad), Form.campo("Jefe supervisor", supervisor)), notaGrave);
		Tarjeta caja = new Tarjeta(new taller.ui.Disposicion.Pila(2));
		caja.padding(14, 16, 14, 16).fondo(() -> Tema.p().acentoSuave);
		caja.add(Etiqueta.de("Precio del lavado", Etiqueta.Estilo.MAYUS));
		caja.add(precio);
		caja.add(desglose);
		JPanel lav = UI.pila(14, Form.campo("Tipo de lavado", tipoLavado),
				UI.rejilla(2, 14, UI.fila(10, encerado, Etiqueta.de("Encerado (+10 €)", Etiqueta.Estilo.CUERPO)),
						UI.fila(10, ozono, Etiqueta.de("Tratamiento de ozono (+15 €)", Etiqueta.Estilo.CUERPO))),
				caja);
		JPanel cartas = new JPanel(new CardLayout()) {
			@Override
			public java.awt.Dimension getPreferredSize() {
				for (java.awt.Component c : getComponents()) {
					if (c.isVisible()) {
						return c.getPreferredSize();
					}
				}
				return super.getPreferredSize();
			}
		};
		cartas.setOpaque(false);
		cartas.add(rev, "0");
		cartas.add(rep, "1");
		cartas.add(lav, "2");
		tipo.alCambiar(i -> {
			((CardLayout) cartas.getLayout()).show(cartas, Integer.toString(i));
			cartas.revalidate();
			if (alCambiarTipo != null) {
				alCambiarTipo.run();
			}
		});
		gravedad.alCambiar(i -> actualizarNota());
		supervisor.alCambiar(this::actualizarNota);
		tipoLavado.alCambiar(i -> actualizarPrecio());
		encerado.alCambiar(b -> actualizarPrecio());
		ozono.alCambiar(b -> actualizarPrecio());
		actualizarPrecio();
		actualizarNota();
		panel = UI.pila(14, Form.campo("Tipo de intervención", tipo), Form.campo("Descripción", descripcion), cartas);
	}

	private void actualizarNota() {
		boolean grave = gravedad.sel() == 2;
		notaGrave.setVisible(grave);
		notaGrave.color(() -> grave && supervisor.sel() == null ? Tema.p().peligro : Tema.p().textoTer);
		notaGrave.repaint();
	}

	private void actualizarPrecio() {
		Object[] r = precioLavado(tipoLavado(), encerado.activo(), ozono.activo());
		precio.setText(Fmt.eur((Double) r[0]));
		desglose.setText((String) r[1]);
	}

	private TipoLavado tipoLavado() {
		return switch (tipoLavado.sel()) {
			case 0 -> TipoLavado.interior;
			case 1 -> TipoLavado.exterior;
			default -> TipoLavado.ambos;
		};
	}

	/** Calcula el precio aplicando los decoradores reales del dominio (patrón Decorator). */
	public static Object[] precioLavado(TipoLavado t, boolean enc, boolean ozo) {
		double base = precioBase(t);
		ComponenteLavado c = new ComponenteLavado() {
			@Override
			public double getCoste() {
				return base;
			}

			@Override
			public String getDescripcion() {
				return "Lavado " + Taller.nombreTipo(t).toLowerCase();
			}
		};
		if (enc) {
			c = new Encerado(c);
		}
		if (ozo) {
			c = new Ozono(c);
		}
		return new Object[] { c.getCoste(), c.getDescripcion() };
	}

	private static double precioBase(TipoLavado t) {
		String campo = switch (t) {
			case interior -> "PRECIO_INTERIOR";
			case exterior -> "PRECIO_EXTERIOR";
			case ambos -> "PRECIO_AMBOS";
		};
		try {
			java.lang.reflect.Field f = tallermecanico.Lavado.class.getDeclaredField(campo);
			f.setAccessible(true);
			return f.getDouble(null);
		} catch (ReflectiveOperationException | RuntimeException e) {
			return switch (t) {
				case interior -> 15;
				case exterior -> 12;
				case ambos -> 22;
			};
		}
	}

	public JComponent panel() {
		return panel;
	}

	public void fijarTipo(int i) {
		tipo.seleccionar(i, true);
	}

	public String tipoTexto() {
		return switch (tipo.sel()) {
			case 0 -> "Revisión";
			case 1 -> "Reparación";
			default -> "Lavado";
		};
	}

	public Comando comando(String citaId) {
		String d = descripcion.valor();
		if (d.isEmpty()) {
			descripcion.setError(true);
			throw new ErrorNegocio("Escribe una descripción para la intervención.");
		}
		return switch (tipo.sel()) {
			case 0 -> Servicio.cmdRevision(citaId, d, diagnostico.valor(), apto.activo());
			case 1 -> {
				if (averia.valor().isEmpty()) {
					averia.setError(true);
					throw new ErrorNegocio("Describe la avería de la reparación.");
				}
				GravedadAveria g = switch (gravedad.sel()) {
					case 0 -> GravedadAveria.leve;
					case 1 -> GravedadAveria.media;
					default -> GravedadAveria.grave;
				};
				Jefe j = supervisor.sel();
				yield Servicio.cmdReparacion(citaId, d, averia.valor(), g, j == null ? null : j.getDni());
			}
			default -> Servicio.cmdLavado(citaId, d, tipoLavado(), encerado.activo(), ozono.activo());
		};
	}
}
