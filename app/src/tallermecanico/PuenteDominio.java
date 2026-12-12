package tallermecanico;

import java.lang.reflect.Field;
import java.util.List;

/**
 * Puente entre la aplicación y el dominio.
 *
 * Es la única clase NUEVA dentro del paquete del dominio (el resto de ficheros de
 * este paquete son una copia idéntica de java/andamiaje/src/tallermecanico).
 * Vive en el mismo paquete para poder usar los setters "protected" del modelo
 * sin modificar ni una línea del código original.
 */
public final class PuenteDominio {

	private PuenteDominio() {
	}

	public static void setTelefono(Usuario u, String telefono) {
		u.setTelefono(telefono);
	}

	public static void setCorreo(Usuario u, String correo) {
		u.setCorreoElectronico(correo);
	}

	public static void setDireccion(Cliente c, String direccion) {
		c.setDireccion(direccion);
	}

	public static void setKilometraje(Vehiculo v, int km) {
		v.setKilometraje(km);
	}

	public static void setAntiguedad(Empleado e, int antiguedad) {
		e.setAntiguedad(antiguedad);
	}

	public static void setSalario(Empleado e, double salario) {
		e.setSalario(salario);
	}

	public static void setMaxVehiculos(ZonaTrabajo z, int max) {
		z.setMaxVehiculos(max);
	}

	public static void setHoras(IntervencionMecanico im, double horas) {
		im.setHorasTrabajadas(horas);
	}

	public static void setTarifa(IntervencionMecanico im, double tarifa) {
		im.setTarifaHora(tarifa);
	}

	public static void setTarea(IntervencionMecanico im, String tarea) {
		im.setTareaRealizada(tarea);
	}

	public static void setDiagnostico(Revision r, String diagnostico) {
		r.setDiagnostico(diagnostico);
	}

	public static void setApto(Revision r, boolean apto) {
		r.setApto(apto);
	}

	public static void setCantidad(DetalleRepuesto d, int cantidad) {
		d.setCantidad(cantidad);
	}

	public static void setPrecio(Repuesto r, double precio) {
		r.setPrecioUnitario(precio);
	}

	public static void setStockMinimo(Repuesto r, int minimo) {
		r.setStockMinimo(minimo);
	}

	/**
	 * Vacía los registros estáticos del dominio (allInstances) y el ejemplar del
	 * reloj. La aplicación lo usa para reconstruir el estado desde su diario de
	 * operaciones (persistencia y "deshacer" ante un error).
	 */
	public static void reiniciarRegistros() {
		vaciar(Usuario.class);
		vaciar(Vehiculo.class);
		vaciar(ZonaTrabajo.class);
		vaciar(Repuesto.class);
		vaciar(Factura.class);
		try {
			Field f = Clock.class.getDeclaredField("ejemplar");
			f.setAccessible(true);
			f.set(null, null);
		} catch (ReflectiveOperationException e) {
			throw new IllegalStateException("No se pudo reiniciar el reloj", e);
		}
	}

	private static void vaciar(Class<?> clase) {
		try {
			Field f = clase.getDeclaredField("instancias");
			f.setAccessible(true);
			((List<?>) f.get(null)).clear();
		} catch (ReflectiveOperationException e) {
			throw new IllegalStateException("No se pudo reiniciar " + clase.getSimpleName(), e);
		}
	}
}
