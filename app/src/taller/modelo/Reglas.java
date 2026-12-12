package taller.modelo;

import java.util.ArrayList;
import java.util.List;

import tallermecanico.Cita;
import tallermecanico.Intervencion;
import tallermecanico.IntervencionMecanico;
import tallermecanico.Mecanico;
import tallermecanico.Repuesto;
import tallermecanico.Vehiculo;
import tallermecanico.ZonaTrabajo;

/**
 * Reglas de agenda del modelo (invariantes 7, 11 y 24) reproducidas para poder
 * comprobarlas ANTES de tocar el dominio y para sugerir huecos libres.
 */
public final class Reglas {

	public enum Ocupacion {
		LIBRE, PARCIAL, OCUPADO
	}

	private Reglas() {
	}

	public static boolean solapan(int i1, int f1, int i2, int f2) {
		return i1 < f2 && i2 < f1;
	}

	/** Misma comprobación que ZonaTrabajo.noSuperarCapacidadZona(). */
	public static boolean capacidadOk(List<int[]> activas, int max) {
		for (int[] c : activas) {
			int simultaneas = 0;
			for (int[] otra : activas) {
				if (otra[0] <= c[0] && c[0] < otra[1]) {
					simultaneas++;
				}
			}
			if (simultaneas > max) {
				return false;
			}
		}
		return true;
	}

	public static List<int[]> intervalosActivos(Taller t, ZonaTrabajo z, Cita excluir) {
		List<int[]> res = new ArrayList<>();
		for (Cita c : t.citasDe(z)) {
			if (c != excluir && c.esActiva()) {
				res.add(new int[] { c.getInicio(), c.getFinEstimado() });
			}
		}
		return res;
	}

	public static Cita solapeVehiculo(Taller t, Vehiculo v, int inicio, int fin, Cita excluir) {
		for (Cita c : t.citasDe(v)) {
			if (c != excluir && c.esActiva() && solapan(inicio, fin, c.getInicio(), c.getFinEstimado())) {
				return c;
			}
		}
		return null;
	}

	public static boolean zonaAdmite(Taller t, ZonaTrabajo z, int inicio, int fin, Cita excluir, int max) {
		List<int[]> act = intervalosActivos(t, z, excluir);
		act.add(new int[] { inicio, fin });
		return capacidadOk(act, max);
	}

	/** Conflictos de agenda de una cita nueva (o reactivada) con explicación. */
	public static List<String> conflictosCita(Taller t, Vehiculo v, ZonaTrabajo z, int inicio, int fin, Cita excluir) {
		List<String> res = new ArrayList<>();
		if (v != null) {
			Cita c = solapeVehiculo(t, v, inicio, fin, excluir);
			if (c != null) {
				res.add("El vehículo " + v.getMatricula() + " ya tiene la cita " + t.id(c) + " ("
						+ Fechas.rango(c.getInicio(), c.getFinEstimado()) + ") en esas fechas.");
			}
		}
		if (z != null && !zonaAdmite(t, z, inicio, fin, excluir, z.getMaxVehiculos())) {
			res.add("La zona " + z.getCodigo() + " está completa en esas fechas (capacidad: "
					+ Fmt.plural(z.getMaxVehiculos(), "vehículo", "vehículos") + ").");
		}
		return res;
	}

	public static Ocupacion ocupacion(Taller t, Vehiculo v, ZonaTrabajo z, int inicio, int duracion) {
		int fin = inicio + duracion;
		if (!conflictosCita(t, v, z, inicio, fin, null).isEmpty()) {
			return Ocupacion.OCUPADO;
		}
		if (z != null) {
			for (int d = inicio; d < fin; d++) {
				if (t.activasEnZona(z, d) > 0) {
					return Ocupacion.PARCIAL;
				}
			}
		}
		return Ocupacion.LIBRE;
	}

	/** Primer día libre a partir de 'desde' para una cita de 'duracion' días (o -1). */
	public static int primerHueco(Taller t, Vehiculo v, ZonaTrabajo z, int desde, int duracion) {
		for (int d = Math.max(0, desde); d < desde + 730; d++) {
			if (conflictosCita(t, v, z, d, d + duracion, null).isEmpty()) {
				return d;
			}
		}
		return -1;
	}

	/** Otra cita activa del mecánico que se solaparía con la cita dada (inv. 24). */
	public static Cita solapeMecanico(Taller t, Mecanico m, Cita cita) {
		if (!cita.esActiva()) {
			return null;
		}
		for (IntervencionMecanico im : t.asignacionesDe(m)) {
			Cita otra = im.getIntervencion().getCita();
			if (otra != cita && otra.esActiva()
					&& solapan(cita.getInicio(), cita.getFinEstimado(), otra.getInicio(), otra.getFinEstimado())) {
				return otra;
			}
		}
		return null;
	}

	/** Para reprogramar: solapes como si la cita ya estuviera activa. */
	public static Cita solapeMecanicoReactivando(Taller t, Mecanico m, Cita cita) {
		for (IntervencionMecanico im : t.asignacionesDe(m)) {
			Cita otra = im.getIntervencion().getCita();
			if (otra != cita && otra.esActiva()
					&& solapan(cita.getInicio(), cita.getFinEstimado(), otra.getInicio(), otra.getFinEstimado())) {
				return otra;
			}
		}
		return null;
	}

	public static int disponibles(Repuesto r) {
		return r.getStock() - r.getUnidadesComprometidas();
	}

	public static List<Mecanico> mecanicosCompatibles(Taller t, Intervencion i) {
		List<Mecanico> res = new ArrayList<>();
		for (Mecanico m : t.mecanicos()) {
			if (m.esCompatibleCon(i) && !m.tieneAsignacionCon(i)) {
				res.add(m);
			}
		}
		return res;
	}
}
