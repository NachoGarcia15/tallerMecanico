package taller.ui;

import java.awt.BorderLayout;
import java.util.ArrayList;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

import javax.swing.JPanel;

/** Navegación por secciones y fichas apiladas, con transición de entrada. */
public class Navegador {

	private final JPanel host = UI.panel(new BorderLayout());
	private final Deque<Vista> pila = new LinkedList<>();
	private final Map<String, Supplier<Vista>> secciones = new LinkedHashMap<>();
	private final List<Runnable> oyentes = new ArrayList<>();
	private String seccionActual;

	public JPanel host() {
		return host;
	}

	public void registrar(String clave, Supplier<Vista> fabrica) {
		secciones.put(clave, fabrica);
	}

	public void alCambiar(Runnable r) {
		oyentes.add(r);
	}

	public String seccionActual() {
		return seccionActual;
	}

	public void seccion(String clave) {
		Supplier<Vista> f = secciones.get(clave);
		if (f == null) {
			return;
		}
		Capa.cerrarSuperiorSiPopover();
		pila.clear();
		seccionActual = clave;
		Vista v = f.get();
		pila.push(v);
		mostrar(v, true);
	}

	public void abrir(Vista v) {
		pila.push(v);
		seccionActual = v.seccion();
		mostrar(v, true);
	}

	public void atras() {
		if (pila.size() > 1) {
			pila.pop();
			Vista v = pila.peek();
			mostrar(v, false);
		}
	}

	public boolean puedeVolver() {
		return pila.size() > 1;
	}

	public Vista actual() {
		return pila.peek();
	}

	/** Vistas apiladas de la más antigua a la actual. */
	public List<Vista> migas() {
		List<Vista> l = new ArrayList<>(pila);
		java.util.Collections.reverse(l);
		return l;
	}

	public void refrescar() {
		Vista v = pila.peek();
		if (v == null) {
			return;
		}
		if (!v.sigueValida()) {
			while (pila.size() > 1 && !pila.peek().sigueValida()) {
				pila.pop();
			}
			Vista base = pila.peek();
			if (!base.sigueValida()) {
				seccion(seccionActual == null ? "inicio" : seccionActual);
				return;
			}
			mostrar(base, false);
			return;
		}
		v.refrescar();
		avisar();
	}

	private void mostrar(Vista v, boolean adelante) {
		v.refrescar();
		host.removeAll();
		host.add(v);
		host.revalidate();
		host.repaint();
		Anim.animar(adelante ? 300 : 240, t -> v.estado((float) Math.min(1, t * 1.25), 0,
				(1 - t) * (adelante ? 14 : -10), 1), () -> v.estado(1f, 0, 0, 1));
		avisar();
	}

	private void avisar() {
		for (Runnable r : oyentes) {
			r.run();
		}
	}
}
