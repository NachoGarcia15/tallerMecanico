package taller.ui;

import taller.modelo.ErrorNegocio;
import taller.modelo.Servicio;
import taller.modelo.Taller;

/** Acceso global a los servicios de la aplicación (una sola ventana). */
public final class Ctx {

	public static Servicio servicio;
	public static Taller taller;
	public static Navegador nav;
	public static Ventana ventana;

	private Ctx() {
	}

	/** Ejecuta una operación mostrando un aviso de éxito o el motivo del error. */
	public static boolean hacer(Runnable op, String exito) {
		try {
			op.run();
			if (exito != null) {
				Toasts.exito(exito, null);
			}
			return true;
		} catch (ErrorNegocio e) {
			Toasts.error("No se ha podido completar", e.getMessage());
			return false;
		}
	}
}
