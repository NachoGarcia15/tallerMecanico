package taller;

import java.awt.Font;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import taller.modelo.Ajustes;
import taller.modelo.Diario;
import taller.modelo.Servicio;
import taller.modelo.Taller;
import taller.ui.Ctx;
import taller.ui.Tema;
import taller.ui.Intro;
import taller.ui.Zoom;
import taller.ui.Toasts;
import taller.ui.Ventana;

/** Punto de entrada de Rodaje, la aplicación de gestión del taller mecánico. */
public final class App {

	private App() {
	}

	public static Path directorioDatos() {
		String p = System.getProperty("taller.datos");
		if (p != null && !p.isBlank()) {
			return Paths.get(p);
		}
		return Paths.get(System.getProperty("user.home"), ".taller-mecanico");
	}

	public static void main(String[] args) {
		String seccionInicial = null;
		for (String a : args) {
			if (a.equals("--sin-intro")) {
				System.setProperty("taller.sinIntro", "1");
			} else if (a.startsWith("--seccion=")) {
				seccionInicial = a.substring("--seccion=".length());
			}
		}
		final String seccion = seccionInicial;
		// el zoom se fija antes de crear ninguna ventana
		try {
			Ajustes.cargar(directorioDatos());
			Zoom.aplicarAlArrancar();
		} catch (RuntimeException e) {
			// se arranca con el tamaño normal
		}
		System.setProperty("awt.useSystemAAFontSettings", "lcd");
		System.setProperty("swing.aatext", "true");
		boolean ea = false;
		assert ea = true;
		final boolean asertos = ea;
		SwingUtilities.invokeLater(() -> {
			try {
				UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
				UIManager.put("swing.boldMetal", Boolean.FALSE);
			} catch (Exception e) {
				// se mantiene el aspecto por defecto
			}
			Path dir = directorioDatos();
			try {
				Files.createDirectories(dir);
			} catch (Exception e) {
				JOptionPane.showMessageDialog(null, "No se puede crear la carpeta de datos:\n" + dir, "Rodaje",
						JOptionPane.ERROR_MESSAGE);
				return;
			}
			Ajustes.cargar(dir);
			Tema.setOscuro(Ajustes.temaOscuro());
			Tema.aplicarUIManager();
			UIManager.put("ToolTip.font", Tema.f(12.5f).deriveFont(Font.PLAIN));
			Taller taller = new Taller();
			Servicio servicio = new Servicio(taller, new Diario(dir.resolve("diario.txt")));
			Ctx.taller = taller;
			Ctx.servicio = servicio;
			String aviso = null;
			if (servicio.diario().existe()) {
				aviso = servicio.cargar();
			} else {
				servicio.reiniciar(true);
			}
			Ventana v = new Ventana();
			if (seccion != null) {
				try {
					Ctx.nav.seccion(seccion);
				} catch (RuntimeException e) {
					// sección desconocida: se queda en inicio
				}
			}
			Intro.mostrar(v.getLayeredPane());
			v.setVisible(true);
			Zoom.medirSistema();
			if (aviso != null) {
				final String a = aviso;
				SwingUtilities.invokeLater(() -> Toasts.aviso("Datos recuperados con un aviso", a, null, null));
			}
			if (!asertos) {
				System.err.println("Aviso: las aserciones del modelo están desactivadas (ejecute con -ea).");
			}
		});
	}
}
