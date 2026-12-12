package taller.modelo;

import java.util.List;

import tallermecanico.GravedadAveria;
import tallermecanico.MetodoPago;
import tallermecanico.TipoLavado;
import tallermecanico.TipoRepuesto;
import tallermecanico.TipoVehiculo;

/**
 * Datos de demostración: dos meses de actividad de un taller, construidos con las
 * mismas operaciones que usa la interfaz (todo queda en el diario y respeta todas
 * las reglas del modelo). Se inspira en los escenarios del Main de pruebas.
 */
public final class DatosDemo {

	private final Servicio s;
	private final Taller t;

	private DatosDemo(Servicio s) {
		this.s = s;
		this.t = s.taller();
	}

	public static void cargar(Servicio s) {
		new DatosDemo(s).construir();
	}

	private void hasta(int dia) {
		if (dia > t.hoy()) {
			s.avanzarReloj(dia - t.hoy());
		}
	}

	private String cita(String mat, String zona, int ini, int fin, String motivo) {
		return s.crearCita("Nueva cita para " + mat + ": " + motivo, Servicio.cmdCita(mat, zona, ini, fin, motivo));
	}

	private String revision(String cita, String desc, String diag, boolean apto) {
		String id = t.siguienteIdIntervencion(0);
		s.anadirIntervencion(cita, Servicio.cmdRevision(cita, desc, diag, apto), "Revisión");
		return id;
	}

	private String reparacion(String cita, String desc, String averia, GravedadAveria g, String jefe) {
		String id = t.siguienteIdIntervencion(0);
		s.anadirIntervencion(cita, Servicio.cmdReparacion(cita, desc, averia, g, jefe), "Reparación");
		return id;
	}

	private String lavado(String cita, String desc, TipoLavado tipo, boolean encerado, boolean ozono) {
		String id = t.siguienteIdIntervencion(0);
		s.anadirIntervencion(cita, Servicio.cmdLavado(cita, desc, tipo, encerado, ozono), "Lavado");
		return id;
	}

	private void hacer(String intId) {
		s.iniciarIntervencion(intId);
		s.finalizarIntervencion(intId);
	}

	private void pagarTodo(String num, MetodoPago m) {
		s.registrarPago(num, t.pendiente(t.factura(num)), m);
	}

	private void construir() {
		final String antonio = "33333333C", sofia = "66666666F", irene = "44444444D", david = "88888888H",
				miguel = "99999999J", javier = "55555555E", elena = "99887766X";

		// ---------------- Día 0: el taller abre
		s.altaZona("Z-COCHE-01", TipoVehiculo.coche, 2);
		s.altaZona("Z-COCHE-02", TipoVehiculo.coche, 1);
		s.altaZona("Z-MOTO-01", TipoVehiculo.moto, 2);
		s.altaZona("Z-FURGO-01", TipoVehiculo.furgoneta, 1);
		s.altaZona("Z-PESADO-01", TipoVehiculo.camion, 1);

		s.altaJefe(javier, "Javier", "Ortega Campos", "600 999 000", "javier.ortega@rodaje.es", 12, 2600, false);
		s.altaJefe(elena, "Elena", "Martín Gómez", "600 333 444", "elena.martin@rodaje.es", 10, 2500, false);
		s.altaMecanico(antonio, "Antonio", "López García", "600 555 666", "antonio.lopez@rodaje.es", 7, 1800,
				TipoVehiculo.coche);
		s.altaMecanico(sofia, "Sofía", "Romero Díaz", "600 121 314", "sofia.romero@rodaje.es", 3, 1650,
				TipoVehiculo.coche);
		s.altaMecanico(irene, "Irene", "Ruiz Mendoza", "600 777 888", "irene.ruiz@rodaje.es", 4, 1650,
				TipoVehiculo.moto);
		s.altaMecanico(david, "David", "Torres Ruiz", "600 666 777", "david.torres@rodaje.es", 5, 1700,
				TipoVehiculo.furgoneta);
		s.altaMecanico(miguel, "Miguel Ángel", "Prieto Sanz", "600 454 545", "miguel.prieto@rodaje.es", 9, 1950,
				TipoVehiculo.camion);

		List<String> jefes = List.of(javier, elena);
		s.altaRepuesto("REF-FIL-001", TipoRepuesto.filtroAceite, "Filtro de aceite Bosch", 20, 14, 4, jefes);
		s.altaRepuesto("REF-MOT-002", TipoRepuesto.piezaMotor, "Kit de embrague bimasa", 180, 3, 2, jefes);
		s.altaRepuesto("REF-NEU-003", TipoRepuesto.neumatico, "Neumático Michelin Primacy 4", 95, 12, 4, jefes);
		s.altaRepuesto("REF-BAT-004", TipoRepuesto.bateria, "Batería Varta 70 Ah", 110, 5, 2, jefes);
		s.altaRepuesto("REF-PAS-005", TipoRepuesto.otro, "Pastillas de freno delanteras", 42, 10, 4, jefes);
		s.altaRepuesto("REF-NEU-006", TipoRepuesto.neumatico, "Neumático moto Pirelli Diablo", 120, 3, 3, jefes);
		s.altaRepuesto("REF-FIL-007", TipoRepuesto.filtroAceite, "Filtro de aire", 18, 2, 3, jefes);
		s.altaRepuesto("REF-MOT-008", TipoRepuesto.piezaMotor, "Correa de distribución", 75, 6, 2, jefes);
		s.altaRepuesto("REF-BAT-009", TipoRepuesto.bateria, "Batería industrial 180 Ah", 260, 2, 1, jefes);
		s.altaRepuesto("REF-MOT-010", TipoRepuesto.piezaMotor, "Kit de transmisión moto", 140, 3, 1, jefes);

		s.altaCliente("11111111A", "Carlos", "Gómez Pérez", "600 111 222", "carlos.gomez@email.com",
				"Avda. de Andalucía 12, Málaga", "1234ABC", "Seat", "León", 2019, 78000, TipoVehiculo.coche);
		s.altaVehiculo("11111111A", "4455HJK", "Ford", "Transit", 2017, 145000, TipoVehiculo.furgoneta);
		s.altaCliente("22222222B", "Elena", "Navarro Soler", "600 333 555", "elena.navarro@email.com",
				"Calle Alcazabilla 8, Málaga", "5678DEF", "Yamaha", "MT-07", 2021, 19500, TipoVehiculo.moto);
		s.altaCliente("12345678Z", "Lucía", "Martín Ruiz", "600 111 333", "lucia.martin@email.com",
				"Calle Larios 5, Málaga", "9012GHI", "Volkswagen", "Golf", 2018, 85000, TipoVehiculo.coche);
		s.altaCliente("77777777G", "Marta", "Sanz Vidal", "600 444 555", "marta.sanz@email.com",
				"Paseo del Parque 10, Málaga", "4321JKL", "Toyota", "Corolla", 2022, 32000, TipoVehiculo.coche);
		s.altaCliente("30303030C", "Javier", "Ruiz Torres", "611 222 333", "javier.ruiz@email.com",
				"Calle Granada 21, Málaga", "7788LMN", "Renault", "Kangoo", 2020, 61000, TipoVehiculo.furgoneta);
		s.altaCliente("40404040D", "Ana Belén", "Castro Moreno", "622 333 444", "anabelen.castro@email.com",
				"Calle Victoria 3, Málaga", "3344PQR", "Honda", "CB500F", 2019, 27000, TipoVehiculo.moto);
		s.altaCliente("50505050E", "Pablo", "Herrera Gil", "633 444 555", "pablo.herrera@email.com",
				"Avda. Juan XXIII 40, Málaga", "2468STV", "Tesla", "Model 3", 2023, 15000, TipoVehiculo.coche);
		s.altaCliente("60606060F", "Rocío", "Fernández Vega", "644 555 666", "rocio@costasoltransportes.es",
				"Polígono Guadalhorce, nave 7, Málaga", "1357XYZ", "Mercedes-Benz", "Actros", 2018, 410000,
				TipoVehiculo.camion);

		String c1 = cita("1234ABC", "Z-COCHE-01", 2, 4, "Revisión pre-ITV y limpieza");
		String rev1 = revision(c1, "Inspección general de seguridad y transmisión",
				"Desgaste severo en el embrague; requiere sustitución", false);
		s.asignarMecanico(rev1, antonio, 1.0, 40, "Diagnóstico completo en elevador");
		String lav1 = lavado(c1, "Limpieza interior y exterior tras la revisión", TipoLavado.ambos, true, false);
		s.asignarMecanico(lav1, sofia, 1.0, 20, "Lavado de carrocería y aspirado");

		String c2 = cita("1234ABC", "Z-COCHE-01", 5, 8, "Sustitución del embrague");
		String rep2 = reparacion(c2, "Sustitución completa del kit de embrague", "Embrague patinando en marchas largas",
				GravedadAveria.grave, javier);
		s.vincularOrigen(rep2, rev1);
		s.asignarMecanico(rep2, antonio, 3.0, 50, "Desmontaje de la caja de cambios y montaje del kit");
		s.anadirRepuesto(rep2, "REF-MOT-002", 1);
		s.anadirRepuesto(rep2, "REF-FIL-001", 1);

		String c3 = cita("5678DEF", "Z-MOTO-01", 6, 8, "Revisión de los 20.000 km");
		String rev3 = revision(c3, "Revisión de niveles, frenos y cadena", "Moto en perfecto estado mecánico", true);
		s.asignarMecanico(rev3, irene, 1.0, 30, "Revisión general y tensado de cadena");

		// ---------------- Días 2 a 9
		hasta(2);
		s.actualizarKm("1234ABC", 79250);
		s.iniciarCita(c1);
		hacer(rev1);
		hacer(lav1);
		hasta(4);
		s.completarCita(c1);
		hasta(5);
		String f1 = s.emitirFactura(c1, 21);
		pagarTodo(f1, MetodoPago.tarjeta);
		s.iniciarCita(c2);
		hacer(rep2);
		hasta(6);
		s.iniciarCita(c3);
		hacer(rev3);
		hasta(8);
		s.completarCita(c2);
		s.completarCita(c3);
		hasta(9);
		String f2 = s.emitirFactura(c2, 21);
		s.emitirFactura(c3, 21);

		String c4 = cita("9012GHI", "Z-COCHE-02", 12, 14, "Cambio de neumáticos y frenos");
		String rep4 = reparacion(c4, "Cambio de neumáticos delanteros y pastillas",
				"Neumáticos al límite y frenada deficiente", GravedadAveria.media, null);
		s.asignarMecanico(rep4, sofia, 2.0, 45, "Montaje, equilibrado y cambio de pastillas");
		s.anadirRepuesto(rep4, "REF-NEU-003", 2);
		s.anadirRepuesto(rep4, "REF-PAS-005", 1);

		// ---------------- Días 11 a 20
		hasta(11);
		s.registrarPago(f2, 200, MetodoPago.transferencia);
		hasta(12);
		s.iniciarCita(c4);
		hacer(rep4);
		hasta(14);
		s.completarCita(c4);
		String c5 = cita("4455HJK", "Z-FURGO-01", 14, 17, "Cambio de la distribución");
		String rep5 = reparacion(c5, "Sustitución de correa de distribución y filtro",
				"Correa con grietas; kilometraje de cambio superado", GravedadAveria.media, null);
		s.asignarMecanico(rep5, david, 4.0, 45, "Cambio del kit de distribución");
		s.anadirRepuesto(rep5, "REF-MOT-008", 1);
		s.anadirRepuesto(rep5, "REF-FIL-001", 1);
		s.iniciarCita(c5);
		s.iniciarIntervencion(rep5);
		hasta(15);
		String f4 = s.emitirFactura(c4, 21);
		s.registrarPago(f4, 150, MetodoPago.efectivo);
		hasta(17);
		s.finalizarIntervencion(rep5);
		s.completarCita(c5);
		hasta(18);
		s.emitirFactura(c5, 21);
		String c6 = cita("7788LMN", "Z-FURGO-01", 20, 22, "Lavado completo con ozono");
		String lav6 = lavado(c6, "Lavado integral", TipoLavado.ambos, false, true);
		s.asignarMecanico(lav6, david, 1.0, 20, "Lavado completo y ozonización");
		String c7 = cita("3344PQR", "Z-MOTO-01", 22, 25, "Cambio de neumático trasero");
		String rep7 = reparacion(c7, "Sustitución del neumático trasero", "Neumático trasero desgastado",
				GravedadAveria.leve, null);
		s.asignarMecanico(rep7, irene, 1.5, 35, "Desmontaje y montaje de la rueda trasera");
		s.anadirRepuesto(rep7, "REF-NEU-006", 1);
		hasta(20);
		pagarTodo(f4, MetodoPago.tarjeta);
		s.iniciarCita(c6);
		hacer(lav6);

		// ---------------- Días 22 a 34
		hasta(22);
		s.completarCita(c6);
		s.iniciarCita(c7);
		s.iniciarIntervencion(rep7); // el neumático de moto queda bajo mínimos: alerta a los jefes
		hasta(23);
		String f6 = s.emitirFactura(c6, 21);
		pagarTodo(f6, MetodoPago.efectivo);
		String c8 = cita("1357XYZ", "Z-PESADO-01", 24, 28, "Revisión de frenos y batería");
		String rev8 = revision(c8, "Revisión del sistema de frenos y eléctrico",
				"Batería al final de su vida útil; frenos correctos", false);
		s.asignarMecanico(rev8, miguel, 2.0, 55, "Diagnóstico eléctrico y prueba de frenos");
		hasta(24);
		s.finalizarIntervencion(rep7);
		s.iniciarCita(c8);
		hacer(rev8);
		hasta(25);
		s.completarCita(c7);
		hasta(26);
		String f7 = s.emitirFactura(c7, 21);
		hasta(28);
		s.completarCita(c8);
		hasta(29);
		s.emitirFactura(c8, 21);
		String c9 = cita("2468STV", "Z-COCHE-01", 30, 32, "Revisión y rotación de neumáticos");
		String rev9 = revision(c9, "Revisión general de los 15.000 km", "Vehículo en buen estado", true);
		s.asignarMecanico(rev9, antonio, 1.5, 40, "Revisión general y rotación de ruedas");
		String lav9 = lavado(c9, "Lavado exterior", TipoLavado.exterior, false, false);
		s.asignarMecanico(lav9, sofia, 0.5, 20, "Lavado exterior a mano");
		hasta(30);
		pagarTodo(f7, MetodoPago.transferencia);
		s.iniciarCita(c9);
		hacer(rev9);
		hacer(lav9);
		hasta(32);
		s.completarCita(c9);
		hasta(33);
		String f9 = s.emitirFactura(c9, 21);
		s.registrarPago(f9, 30, MetodoPago.tarjeta);
		String c10 = cita("4321JKL", "Z-COCHE-02", 35, 37, "Lavado interior");
		String lav10 = lavado(c10, "Lavado interior completo", TipoLavado.interior, false, false);
		s.asignarMecanico(lav10, sofia, 1.0, 20, "Aspirado y limpieza de tapicería");
		hasta(34);
		s.cancelarCita(c10);

		// ---------------- Días 37 a 40: lo que está pasando ahora
		hasta(37);
		String c11 = cita("1357XYZ", "Z-PESADO-01", 38, 42, "Sustitución de batería");
		String rep11 = reparacion(c11, "Sustitución de la batería principal", "Batería sin capacidad de carga",
				GravedadAveria.media, elena);
		s.vincularOrigen(rep11, rev8);
		s.asignarMecanico(rep11, miguel, 2.0, 55, "Desmontaje y montaje de batería");
		s.anadirRepuesto(rep11, "REF-BAT-009", 1);

		String c12 = cita("1234ABC", "Z-COCHE-01", 39, 41, "Ruido en la suspensión delantera");
		String rev12 = revision(c12, "Diagnóstico de ruido en la suspensión", "", false);
		s.asignarMecanico(rev12, antonio, 0, 40, "Diagnóstico en elevador");

		String c13 = cita("9012GHI", "Z-COCHE-01", 40, 41, "Cambio de aceite y filtros");
		String rep13 = reparacion(c13, "Cambio de aceite, filtro de aceite y filtro de aire", "Mantenimiento periódico",
				GravedadAveria.leve, null);
		s.asignarMecanico(rep13, sofia, 1.0, 40, "Cambio de aceite y filtros");
		s.anadirRepuesto(rep13, "REF-FIL-001", 1);
		s.anadirRepuesto(rep13, "REF-FIL-007", 1);

		String c14 = cita("4321JKL", "Z-COCHE-02", 42, 43, "Lavado premium");
		String lav14 = lavado(c14, "Lavado premium con tratamientos", TipoLavado.ambos, true, true);
		s.asignarMecanico(lav14, sofia, 1.5, 20, "Lavado, encerado y ozono");

		String c15 = cita("5678DEF", "Z-MOTO-01", 43, 45, "Cambio del kit de transmisión");
		String rep15 = reparacion(c15, "Sustitución del kit de transmisión", "Cadena estirada y piñón desgastado",
				GravedadAveria.media, null);
		s.asignarMecanico(rep15, irene, 2.0, 35, "Cambio del kit de arrastre");
		s.anadirRepuesto(rep15, "REF-MOT-010", 1);

		String c16 = cita("2468STV", "Z-COCHE-01", 45, 47, "Revisión anual");
		String rev16 = revision(c16, "Revisión anual completa", "", false);
		s.asignarMecanico(rev16, antonio, 1.0, 40, "Revisión anual");

		String c17 = cita("7788LMN", "Z-FURGO-01", 41, 44, "Sustitución del embrague");
		String rep17 = reparacion(c17, "Sustitución del embrague", "Pedal de embrague duro y patina",
				GravedadAveria.grave, javier);
		s.asignarMecanico(rep17, david, 3.5, 50, "Cambio de embrague");
		s.anadirRepuesto(rep17, "REF-MOT-002", 1);

		hasta(38);
		s.iniciarCita(c11);
		s.iniciarIntervencion(rep11);
		hasta(39);
		s.iniciarCita(c12);
		s.iniciarIntervencion(rev12);
		hasta(40);
	}
}
