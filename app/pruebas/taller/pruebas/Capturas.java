package taller.pruebas;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import javax.imageio.ImageIO;
import javax.swing.SwingUtilities;

import taller.App;
import taller.ui.Capa;
import taller.ui.Ctx;
import taller.ui.Vista;
import taller.ui.vistas.*;

/** Abre la aplicación con datos de prueba y guarda una captura de cada pantalla. */
public class Capturas {

	interface Paso {
		void run() throws Exception;
	}

	static File salida;

	public static void main(String[] args) throws Exception {
		salida = new File(args.length > 0 ? args[0] : "capturas");
		salida.mkdirs();
		Path dir = Files.createTempDirectory("taller-capturas");
		System.setProperty("taller.datos", dir.toString());
		System.setProperty("taller.sinIntro", "1");
		String solo = args.length > 1 ? args[1] : null;
		App.main(new String[0]);
		while (Ctx.ventana == null || !Ctx.ventana.isShowing()) {
			Thread.sleep(100);
		}
		ejecutar(() -> Ctx.ventana.setSize(1400, 880));
		Thread.sleep(400);
		List<Object[]> pasos = new ArrayList<>();
		String[] secciones = { "inicio", "agenda", "citas", "clientes", "personal", "zonas", "almacen", "facturacion",
				"informes", "actividad", "ajustes" };
		for (String s : secciones) {
			pasos.add(new Object[] { s, (Paso) () -> Ctx.nav.seccion(s) });
		}
		pasos.add(new Object[] { "cita-C-012", (Paso) () -> Ctx.nav.abrir(new DetalleCita("C-012")) });
		pasos.add(new Object[] { "cita-C-013", (Paso) () -> Ctx.nav.abrir(new DetalleCita("C-013")) });
		pasos.add(new Object[] { "cita-C-003", (Paso) () -> Ctx.nav.abrir(new DetalleCita("C-003")) });
		pasos.add(new Object[] { "cita-C-010", (Paso) () -> Ctx.nav.abrir(new DetalleCita("C-010")) });
		pasos.add(new Object[] { "cliente", (Paso) () -> Ctx.nav.abrir(new FichaCliente("11111111A")) });
		pasos.add(new Object[] { "vehiculo", (Paso) () -> Ctx.nav.abrir(new FichaVehiculo("1234ABC")) });
		pasos.add(new Object[] { "mecanico", (Paso) () -> Ctx.nav.abrir(new FichaEmpleado("33333333C")) });
		pasos.add(new Object[] { "jefe", (Paso) () -> Ctx.nav.abrir(new FichaEmpleado("55555555E")) });
		pasos.add(new Object[] { "repuesto", (Paso) () -> Ctx.nav.abrir(new FichaRepuesto("REF-NEU-006")) });
		pasos.add(new Object[] { "factura", (Paso) () -> Ctx.nav.abrir(new DetalleFactura("FAC-2026-0002")) });
		pasos.add(new Object[] { "dlg-asistente", (Paso) () -> AsistenteCita.abrir("1234ABC", null, null) });
		pasos.add(new Object[] { "dlg-cliente", (Paso) VistaClientes::dialogoAlta });
		pasos.add(new Object[] { "dlg-paleta", (Paso) () -> {
			taller.ui.PaletaComandos.abrir();
		} });
		pasos.add(new Object[] { "oscuro-inicio", (Paso) () -> {
			Ctx.ventana.alternarTema();
			Ctx.nav.seccion("inicio");
		} });
		pasos.add(new Object[] { "oscuro-cita", (Paso) () -> Ctx.nav.abrir(new DetalleCita("C-012")) });
		pasos.add(new Object[] { "oscuro-agenda", (Paso) () -> Ctx.nav.seccion("agenda") });
		pasos.add(new Object[] { "oscuro-informes", (Paso) () -> Ctx.nav.seccion("informes") });
		pasos.add(new Object[] { "oscuro-dlg", (Paso) () -> AsistenteCita.abrir("1234ABC", null, null) });
		for (Object[] p : pasos) {
			String nombre = (String) p[0];
			if (solo != null && !nombre.startsWith(solo)) {
				continue;
			}
			ejecutar(() -> {
				while (Capa.hayAbiertas()) {
					Capa.cerrarSuperior();
				}
			});
			Thread.sleep(350);
			ejecutar((Paso) p[1]);
			Thread.sleep(1300);
			capturar(nombre);
		}
		List<Throwable> errores = ERRORES;
		System.out.println("Errores EDT: " + errores.size());
		for (Throwable t : errores) {
			t.printStackTrace(System.out);
		}
		System.exit(0);
	}

	static final List<Throwable> ERRORES = new ArrayList<>();

	static {
		Thread.setDefaultUncaughtExceptionHandler((t, e) -> {
			synchronized (ERRORES) {
				ERRORES.add(e);
			}
		});
	}

	static void ejecutar(Paso p) throws Exception {
		Exception[] ex = new Exception[1];
		SwingUtilities.invokeAndWait(() -> {
			try {
				p.run();
			} catch (Exception e) {
				ex[0] = e;
			} catch (Throwable e) {
				ERRORES.add(e);
			}
		});
		if (ex[0] != null) {
			ERRORES.add(ex[0]);
		}
	}

	static void capturar(String nombre) throws Exception {
		BufferedImage[] img = new BufferedImage[1];
		SwingUtilities.invokeAndWait(() -> {
			var rp = Ctx.ventana.getRootPane();
			BufferedImage b = new BufferedImage(rp.getWidth(), rp.getHeight(), BufferedImage.TYPE_INT_RGB);
			Graphics2D g = b.createGraphics();
			rp.paint(g);
			g.dispose();
			img[0] = b;
		});
		ImageIO.write(img[0], "png", new File(salida, nombre + ".png"));
		System.out.println("captura " + nombre);
	}

	static Vista nada() {
		return null;
	}
}
