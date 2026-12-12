package taller.ui.vistas;

import java.util.Enumeration;
import java.util.List;

import javax.swing.JComponent;
import javax.swing.JPanel;

import taller.modelo.Fechas;
import taller.modelo.Fmt;
import taller.modelo.Taller;
import taller.ui.Chip;
import taller.ui.Ctx;
import taller.ui.Etiqueta;
import taller.ui.Tema;
import taller.ui.UI;
import tallermecanico.Cita;
import tallermecanico.EstadoIntervencion;
import tallermecanico.EstadoPago;
import tallermecanico.Factura;
import tallermecanico.Intervencion;
import tallermecanico.Repuesto;

/** Utilidades compartidas por las pantallas. */
public final class Comun {

	private Comun() {
	}

	public static Taller t() {
		return Ctx.taller;
	}

	public static int hoy() {
		return Ctx.taller.hoy();
	}

	public static <T> List<T> lista(Enumeration<T> e) {
		return Taller.lista(e);
	}

	public static Tema.Tono tono(Cita c) {
		if (c.estaProgramada()) {
			return Tema.Tono.INFO;
		}
		if (c.estaEnCurso()) {
			return Tema.Tono.ACENTO;
		}
		if (c.estaCompletada()) {
			return Tema.Tono.EXITO;
		}
		return Tema.Tono.NEUTRO;
	}

	public static Chip.Spec chip(Cita c) {
		return new Chip.Spec(Taller.estado(c), tono(c));
	}

	public static Tema.Tono tono(Factura f) {
		if (f.getEstadoPago() == EstadoPago.pagada) {
			return Tema.Tono.EXITO;
		}
		if (Ctx.taller.vencida(f)) {
			return Tema.Tono.PELIGRO;
		}
		return f.getEstadoPago() == EstadoPago.parcial ? Tema.Tono.AVISO : Tema.Tono.INFO;
	}

	public static Chip.Spec chip(Factura f) {
		String s = Taller.nombre(f.getEstadoPago());
		if (f.getEstadoPago() != EstadoPago.pagada && Ctx.taller.vencida(f)) {
			s = "Vencida · " + s.toLowerCase();
		}
		return new Chip.Spec(s, tono(f));
	}

	public static Chip.Spec chip(Intervencion i) {
		EstadoIntervencion e = i.getEstado();
		Tema.Tono t = e == EstadoIntervencion.pendiente ? Tema.Tono.NEUTRO
				: e == EstadoIntervencion.enCurso ? Tema.Tono.ACENTO : Tema.Tono.EXITO;
		return new Chip.Spec(Taller.nombre(e), t);
	}

	public static Chip.Spec chipStock(Repuesto r) {
		if (r.getStock() == 0) {
			return new Chip.Spec("Agotado", Tema.Tono.PELIGRO);
		}
		if (r.isBajoMinimos()) {
			return new Chip.Spec("Bajo mínimos", Tema.Tono.AVISO);
		}
		return new Chip.Spec("Correcto", Tema.Tono.EXITO);
	}

	public static String rango(Cita c) {
		return Fechas.rango(c.getInicio(), c.getFinEstimado());
	}

	public static String cuando(Cita c) {
		int h = hoy();
		if (c.estaEnCurso()) {
			return "En curso · termina " + Fechas.relativa(c.getFinEstimado(), h);
		}
		if (c.estaProgramada()) {
			return "Empieza " + Fechas.relativa(c.getInicio(), h);
		}
		return Fechas.media(c.getInicio());
	}

	public static String vehiculo(Cita c) {
		return c.getVehiculo().getMatricula() + " · " + Taller.modelo(c.getVehiculo());
	}

	/** Bloque de dato: etiqueta pequeña en mayúsculas y valor. */
	public static JComponent dato(String etiqueta, String valor) {
		JPanel p = UI.pila(4);
		p.add(Etiqueta.de(etiqueta, Etiqueta.Estilo.MAYUS));
		p.add(Etiqueta.de(valor == null || valor.isEmpty() ? "—" : valor, Etiqueta.Estilo.CUERPO));
		return p;
	}

	public static JComponent dato(String etiqueta, JComponent valor) {
		JPanel p = UI.pila(5);
		p.add(Etiqueta.de(etiqueta, Etiqueta.Estilo.MAYUS));
		p.add(UI.fila(0, valor));
		return p;
	}

	public static String eur(double v) {
		return Fmt.eur(v);
	}

	public static String normalizar(String s) {
		if (s == null) {
			return "";
		}
		String n = java.text.Normalizer.normalize(s, java.text.Normalizer.Form.NFD);
		return n.replaceAll("\\p{M}", "").toLowerCase();
	}

	/** True si todas las palabras de la consulta aparecen en alguno de los textos. */
	public static boolean coincide(String consulta, String... textos) {
		String q = normalizar(consulta).trim();
		if (q.isEmpty()) {
			return true;
		}
		StringBuilder sb = new StringBuilder();
		for (String t : textos) {
			if (t != null) {
				sb.append(normalizar(t)).append(' ');
			}
		}
		String h = sb.toString();
		for (String p : q.split("\\s+")) {
			if (!h.contains(p)) {
				return false;
			}
		}
		return true;
	}
}
