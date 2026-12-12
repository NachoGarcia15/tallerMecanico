package taller.pruebas;

import java.nio.file.Files;
import java.nio.file.Path;

import tallermecanico.*;
import taller.modelo.*;

/** Pruebas de la capa de servicio (ejecutar con -ea). */
public class PruebasModelo {

	static int fallos = 0;

	static void ok(boolean c, String m) {
		if (!c) {
			fallos++;
			System.out.println("  FALLO: " + m);
		} else {
			System.out.println("  ok: " + m);
		}
	}

	static void debeFallar(Runnable r, String m) {
		try {
			r.run();
			ok(false, m + " (no falló)");
		} catch (ErrorNegocio e) {
			ok(true, m + " -> " + e.getMessage());
		}
	}

	static String resumen(Taller t) {
		StringBuilder sb = new StringBuilder();
		sb.append("hoy=").append(t.hoy()).append(" clientes=").append(t.clientes().size()).append(" citas=")
				.append(t.citas().size()).append(" int=").append(t.intervenciones().size()).append(" fact=")
				.append(t.facturas().size()).append(" alertas=").append(t.alertas().size()).append(" hist=")
				.append(t.historial().size());
		for (Cita c : t.citas()) {
			sb.append(' ').append(t.id(c)).append(':').append(Taller.estado(c));
		}
		for (Factura f : t.facturas()) {
			sb.append(' ').append(f.getNumero()).append('=').append(Fmt.eur(f.getImporteTotal())).append('/')
					.append(f.getEstadoPago());
		}
		for (Repuesto r : t.repuestos()) {
			sb.append(' ').append(r.getCodigoReferencia()).append('=').append(r.getStock());
		}
		return sb.toString();
	}

	public static void main(String[] args) throws Exception {
		boolean ea = false;
		assert ea = true;
		System.out.println("Asserts activos: " + ea);
		Path dir = Files.createTempDirectory("taller-prueba");
		Ajustes.cargar(dir);
		Taller t = new Taller();
		Servicio s = new Servicio(t, new Diario(dir.resolve("diario.txt")));
		long t0 = System.currentTimeMillis();
		s.reiniciar(true);
		System.out.println("Demo cargada en " + (System.currentTimeMillis() - t0) + " ms");
		String r1 = resumen(t);
		System.out.println(r1);

		ok(t.hoy() == 40, "reloj en el día 40");
		ok(t.morosos().size() == 2, "dos clientes morosos: " + t.morosos().size());
		ok(!t.alertas().isEmpty(), "hay alertas de stock: " + t.alertas());
		ok(t.jefe("55555555E").getAlertasStock().size() == 1, "el jefe recibió la alerta (Observer)");
		ok(Math.abs(t.factura("FAC-2026-0001").getImporteTotal() - 111.32) < 0.001, "FAC 1 = 111,32");
		ok(t.factura("FAC-2026-0002").getEstadoPago() == EstadoPago.parcial, "FAC 2 parcial");
		ok(t.citasSinFacturar().isEmpty(), "todas las completadas facturadas");
		for (Factura f : t.facturas()) {
			double suma = 0;
			for (LineasFactura.Linea l : LineasFactura.de(t, f.getCita())) {
				suma += l.importe();
			}
			ok(Math.abs(suma - f.getBaseImponible()) < 0.001, "líneas de " + f.getNumero() + " suman la base");
		}

		System.out.println("-- errores de negocio");
		int citas = t.citas().size();
		debeFallar(() -> s.crearCita("x", Servicio.cmdCita("1234ABC", "Z-COCHE-01", 40, 42, "Solape")),
				"solape de vehículo");
		debeFallar(() -> s.crearCita("x", Servicio.cmdCita("5678DEF", "Z-COCHE-01", 50, 52, "Zona")),
				"zona incompatible");
		debeFallar(() -> s.crearCita("x", Servicio.cmdCita("4321JKL", "Z-COCHE-01", 40, 41, "Capacidad")),
				"capacidad de zona");
		String id = t.siguienteIdCita();
		debeFallar(() -> s.crearCita("x", Servicio.cmdCita("4321JKL", "Z-COCHE-01", 60, 61, "Lote"),
				Servicio.cmdLavado(id, "Lavado", TipoLavado.interior, false, false),
				Servicio.cmdAsignar(t.siguienteIdIntervencion(0), "44444444D", 1, 20, "x")), "lote con mecánico moto");
		ok(t.citas().size() == citas, "el lote fallido no deja rastro (" + t.citas().size() + ")");
		ok(resumen(t).equals(r1), "estado idéntico tras errores");
		debeFallar(() -> s.completarCita("C-012"), "completar con intervenciones abiertas");
		debeFallar(() -> s.iniciarIntervencion(t.id(t.intervencionesDe(t.cita("C-013")).get(0))), "iniciar intervención con cita programada");
		debeFallar(() -> s.finalizarIntervencion(t.id(t.intervencionesDe(t.cita("C-012")).get(0))),
				"finalizar sin horas");
		debeFallar(() -> s.registrarPago("FAC-2026-0002", 9999, MetodoPago.efectivo), "sobrepago");
		debeFallar(() -> s.emitirFactura("C-012", 21), "factura de cita no completada");
		debeFallar(() -> s.altaCliente("11111111A", "A", "B", "600000000", "", "", "9999ZZZ", "M", "M", 2020, 0,
				TipoVehiculo.coche), "DNI repetido");
		debeFallar(() -> s.cambiarCapacidad("Z-COCHE-01", 1), "bajar capacidad con dos citas a la vez");
		debeFallar(() -> s.anadirRepuesto("I-017", "REF-BAT-009", 5), "stock insuficiente");
		debeFallar(() -> s.cambiarSupervisor(t.id(t.intervencionesDe(t.cita("C-017")).get(0)), null),
				"grave sin supervisor");
		ok(resumen(t).equals(r1), "estado idéntico tras todos los errores");

		System.out.println("-- flujo completo de la cita C-012");
		String rev = t.id(t.intervencionesDe(t.cita("C-012")).get(0));
		s.finalizarConHoras(rev, java.util.Map.of("33333333C", new double[] { 1.5, 40 }));
		s.editarRevision(rev, "Silentblock delantero roto", false);
		s.completarCita("C-012");
		debeFallar(() -> s.emitirFactura("C-012", 21), "factura antes de la salida");
		s.avanzarReloj(2);
		String num = s.emitirFactura("C-012", 21);
		ok(Math.abs(t.factura(num).getImporteTotal() - 72.6) < 0.001, "factura 1,5h x 40 + IVA = 72,60");
		s.registrarPago(num, 72.6, MetodoPago.tarjeta);
		ok(t.factura(num).getEstadoPago() == EstadoPago.pagada, "pagada");

		System.out.println("-- alerta Observer al iniciar C-017 (embrague 2 -> 1 < 2)");
		int[] avisos = { 0 };
		s.alAlertaStock(a -> avisos[0]++);
		s.iniciarCita("C-017");
		s.iniciarIntervencion(t.id(t.intervencionesDe(t.cita("C-017")).get(0)));
		ok(avisos[0] == 1, "embrague bajo mínimos notificado: " + avisos[0]);

		System.out.println("-- cancelar y reprogramar");
		s.cancelarCita("C-016");
		s.reprogramarCita("C-016");
		ok(t.cita("C-016").estaProgramada(), "C-016 vuelve a programada");

		System.out.println("-- persistencia");
		String antes = resumen(t);
		Taller t2 = new Taller();
		Servicio s2 = new Servicio(t2, new Diario(dir.resolve("diario.txt")));
		String aviso = s2.cargar();
		ok(aviso == null, "diario cargado sin avisos " + aviso);
		ok(resumen(t2).equals(antes), "estado reconstruido idéntico");
		if (!resumen(t2).equals(antes)) {
			System.out.println(antes);
			System.out.println(resumen(t2));
		}
		System.out.println(fallos == 0 ? "TODAS LAS PRUEBAS OK" : fallos + " FALLOS");
		System.exit(fallos == 0 ? 0 : 1);
	}
}
