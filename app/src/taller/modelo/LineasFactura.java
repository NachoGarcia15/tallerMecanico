package taller.modelo;

import java.util.ArrayList;
import java.util.List;

import tallermecanico.Cita;
import tallermecanico.DetalleRepuesto;
import tallermecanico.Intervencion;
import tallermecanico.IntervencionMecanico;
import tallermecanico.Lavado;
import tallermecanico.Reparacion;

/**
 * Desglose de una cita en líneas de factura. La suma de los importes coincide con
 * Factura.getBaseImponible() del dominio.
 */
public final class LineasFactura {

	public record Linea(String categoria, String concepto, String detalle, double cantidad, String unidad,
			double precio, double importe) {
	}

	private LineasFactura() {
	}

	public static List<Linea> de(Taller t, Cita c) {
		List<Linea> res = new ArrayList<>();
		for (Intervencion i : t.intervencionesDe(c)) {
			String tipo = Taller.tipo(i);
			for (IntervencionMecanico im : t.asignacionesDe(i)) {
				String tarea = im.getTareaRealizada() == null || im.getTareaRealizada().isBlank()
						? i.getDescripcion()
						: im.getTareaRealizada();
				res.add(new Linea("Mano de obra", tipo + " · " + tarea, Taller.nombre(im.getMecanico()),
						im.getHorasTrabajadas(), "h", im.getTarifaHora(), im.getSubtotal()));
			}
			if (i instanceof Reparacion r) {
				for (DetalleRepuesto d : t.detallesDe(r)) {
					res.add(new Linea("Repuestos", d.getRepuesto().getNombre(), d.getRepuesto().getCodigoReferencia(),
							d.getCantidad(), "ud", d.getPrecioUnitarioAplicado(), d.getSubtotal()));
				}
			}
			if (i instanceof Lavado l) {
				res.add(new Linea("Lavado", "Lavado " + Taller.nombreTipo(l.getTipoLavado()).toLowerCase(),
						l.getDescripcionTotal(), 1, "ud", l.getCosteTotal(), l.getCosteTotal()));
			}
		}
		return res;
	}
}
