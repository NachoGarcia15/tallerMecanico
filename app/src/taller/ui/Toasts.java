package taller.ui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;


import javax.swing.JLayeredPane;
import javax.swing.JPanel;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;

/** Avisos emergentes que entran deslizándose por la esquina inferior derecha. */
public final class Toasts {

	private static JLayeredPane raiz;
	private static final List<PanelAnimado> activos = new ArrayList<>();
	private static final int ANCHO = 370;

	private Toasts() {
	}

	public static void instalar(JLayeredPane lp) {
		raiz = lp;
		lp.addComponentListener(new java.awt.event.ComponentAdapter() {
			@Override
			public void componentResized(java.awt.event.ComponentEvent e) {
				recolocar();
			}
		});
	}

	public static void exito(String titulo, String mensaje) {
		mostrar(Tema.Tono.EXITO, "checkCirculo", titulo, mensaje, null, null);
	}

	public static void error(String titulo, String mensaje) {
		mostrar(Tema.Tono.PELIGRO, "alerta", titulo, mensaje, null, null);
	}

	public static void aviso(String titulo, String mensaje, String accion, Runnable r) {
		mostrar(Tema.Tono.AVISO, "alerta", titulo, mensaje, accion, r);
	}

	public static void info(String titulo, String mensaje) {
		mostrar(Tema.Tono.INFO, "info", titulo, mensaje, null, null);
	}

	public static void mostrar(Tema.Tono tono, String icono, String titulo, String mensaje, String textoAccion,
			Runnable accion) {
		if (raiz == null) {
			return;
		}
		PanelAnimado t = new PanelAnimado(new BorderLayout(12, 0)) {
			@Override
			protected void paintComponent(Graphics g0) {
				Graphics2D g = Tema.g2(g0);
				Tema.Paleta p = Tema.p();
				for (int i = 4; i >= 1; i--) {
					g.setColor(Tema.alfa(java.awt.Color.BLACK, p.oscuro ? 18 / i : 10 / i));
					g.fill(new RoundRectangle2D.Double(4 - i, 6 - i + 3, getWidth() - 8 + 2 * i, getHeight() - 10 + 2 * i,
							16 + i, 16 + i));
				}
				RoundRectangle2D.Double f = new RoundRectangle2D.Double(4.5, 4.5, getWidth() - 9, getHeight() - 11, 14, 14);
				g.setColor(p.oscuro ? p.superficieHover : p.superficie);
				g.fill(f);
				g.setColor(p.borde);
				g.draw(f);
				g.setColor(tono.suave());
				g.fill(new RoundRectangle2D.Double(18, 18, 32, 32, 10, 10));
				Iconos.pintar(g, icono, 25, 25, 18, tono.fuerte());
				g.dispose();
			}
		};
		t.setBorder(new EmptyBorder(17, 62, 19, 14));
		JPanel textos = UI.pila(3);
		textos.add(Etiqueta.de(titulo, Etiqueta.Estilo.DESTACADO));
		if (mensaje != null && !mensaje.isEmpty()) {
			TextoAjustado tx = new TextoAjustado(mensaje, Tema.f(12.8f), () -> Tema.p().textoSec);
			tx.setSize(ANCHO - 120, 10);
			textos.add(tx);
		}
		if (textoAccion != null) {
			Boton b = Boton.suave(textoAccion, "flecha").pequeno();
			b.alClic(() -> {
				accion.run();
				cerrar(t);
			});
			JPanel f = UI.fila(0, b);
			f.setBorder(new EmptyBorder(6, 0, 0, 0));
			textos.add(f);
		}
		t.add(textos, BorderLayout.CENTER);
		Boton x = Boton.icono("cerrar", null).pequeno();
		x.alClic(() -> cerrar(t));
		JPanel w = UI.panel(new BorderLayout());
		w.add(x, BorderLayout.NORTH);
		t.add(w, BorderLayout.EAST);
		t.setSize(ANCHO, 10);
		textos.setSize(ANCHO - 120, 10);
		Dimension pref = t.getPreferredSize();
		t.setSize(ANCHO, pref.height);
		raiz.add(t, JLayeredPane.POPUP_LAYER);
		activos.add(0, t);
		recolocar();
		Anim.animar(320, tt -> t.estado((float) tt, (1 - tt) * 60, 0, 1), null);
		Timer timer = new Timer(textoAccion != null ? 7000 : 4600, e -> cerrar(t));
		timer.setRepeats(false);
		timer.start();
	}

	private static void cerrar(PanelAnimado t) {
		if (!activos.contains(t)) {
			return;
		}
		Anim.animar(220, 0, tt -> t.estado((float) (1 - tt), tt * 40, 0, 1), () -> {
			activos.remove(t);
			raiz.remove(t);
			raiz.repaint();
			recolocar();
		}, Anim::lineal);
	}

	private static void recolocar() {
		int y = raiz.getHeight() - 16;
		for (PanelAnimado t : activos) {
			y -= t.getHeight();
			t.setLocation(raiz.getWidth() - ANCHO - 16, y);
			y -= 4;
		}
		raiz.repaint();
	}

}
