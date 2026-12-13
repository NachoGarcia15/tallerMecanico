package pruebas;

import tallermecanico.*;

// ++++ COMIENZO DE BLOQUE DE CÓDIGO REVISADO POR IA MODIFIADO++++

public class Main {

        public static void main(String[] args) {
                System.out.println("=== INICIO DE PRUEBAS DE INTEGRACIÓN (-ea) ===");

                // Se obtiene el único ejemplar del reloj del sistema con Clock.ejemplar()
                // (Singular).
                // Solo avanza: el ciclo de citas va de t = 1 a t = 4 y el escenario
                // completo de t = 5 a t = 50, por eso se ejecuta primero el ciclo de citas.
                Clock reloj = Clock.ejemplar();

                escenarioCicloCitas(reloj);
                escenarioValidoCompleto(reloj);
                escenarioObserverKitEmbrague();
                escenarioDecoratorLavado();
                escenarioViolacionInvariante();

                System.out.println("=== TODAS LAS PRUEBAS FINALIZADAS CORRECTAMENTE ===");
        }

        // Mueve el reloj hacia delante hasta el instante t
        private static void avanzarHasta(Clock reloj, int t) {
                assert t >= reloj.getNow() : "El reloj no puede retroceder";
                reloj.avanzar(t - reloj.getNow());
                System.out.println("reloj.avanzar() -> now = " + reloj.getNow());
        }

        private static boolean iguales(double a, double b) {
                return Math.abs(a - b) < 0.001;
        }

        // 1. Reproducción de escenario_ciclo_citas.soil
        private static void escenarioCicloCitas(Clock reloj) {
                System.out.println("\n=== Escenario 1: escenario_ciclo_citas ===");

                // 1. Estado inicial
                avanzarHasta(reloj, 1);

                // Los registros de unicidad (DniUnico, MatriculaUnica, CodigoZonaUnico) son
                // estáticos y duran toda la ejecución. En el .soil el mecánico tiene el DNI
                // 22222222B, el coche la matrícula 1234ABC y la zona el código Z-COCHE-01, que
                // también usa escenario_valido_completo; aquí se cambian por 66666666F, 9012GHI
                // y Z-COCHE-02 para que los dos escenarios puedan ejecutarse en el mismo Main.
                Cliente cliente1 = new Cliente("12345678A", "Lucia", "Martin Ruiz", "600111222",
                                "lucia.martin@email.com", "Calle Larios 5, Malaga",
                                "9012GHI", "Seat", "Leon", 2018, 85000, TipoVehiculo.coche);
                Vehiculo coche1 = cliente1.getVehiculos().nextElement();
                System.out.println("new Cliente(" + cliente1.getDni() + ") con su vehículo " + coche1.getMatricula());

                ZonaTrabajo zonaCoches = new ZonaTrabajo("Z-COCHE-02", TipoVehiculo.coche, 2);
                System.out.println("new ZonaTrabajo(" + zonaCoches.getCodigo() + ")");

                Mecanico mecCoches = new Mecanico("66666666F", "Antonio", "Lopez Garcia", "600333444",
                                "antonio.lopez@taller.com", 6, 1650.0, TipoVehiculo.coche);
                System.out.println("new Mecanico(" + mecCoches.getDni() + ")");

                Cita cita1 = new Cita(2, 4, "Testigo de bateria encendido", coche1, zonaCoches);
                System.out.println("new Cita(cita1) [2, 4) -> " + cita1.getEstado());

                Reparacion repBateria = new Reparacion("Diagnostico y sustitucion de la bateria", cita1,
                                "Bateria descargada", GravedadAveria.leve, null);
                System.out.println("new Reparacion(repBateria) -> " + repBateria.getEstado());

                Repuesto bateriaCoche = new Repuesto("BatCoche-001", TipoRepuesto.bateria,
                                "Bateria de coche generica", 100.0, 5, 5);
                System.out.println("new Repuesto(" + bateriaCoche.getCodigoReferencia() + ") stock = "
                                + bateriaCoche.getStock());

                new DetalleRepuesto(repBateria, bateriaCoche, 1);
                System.out.println("new DetalleRepuesto(repBateria, bateriaCoche) cantidad = 1");

                // En el .soil se crea con 0 horas y luego se pasan a 1.5 con !set; en Java
                // setHorasTrabajadas() es protected, así que se crea con las horas definitivas.
                IntervencionMecanico imBateria = new IntervencionMecanico(repBateria, mecCoches, 1.5, 30.0,
                                "Comprobacion del circuito de carga");
                System.out.println("new IntervencionMecanico(repBateria, mecCoches) horas = "
                                + imBateria.getHorasTrabajadas());

                Cita cita2 = new Cita(5, 6, "Revision ITV", coche1, zonaCoches);
                System.out.println("new Cita(cita2) [5, 6) -> " + cita2.getEstado());

                Revision revisionITV = new Revision("Revision PRE-ITV", cita2, "POR DETERMINAR", false);
                System.out.println("new Revision(revisionITV) -> " + revisionITV.getEstado());

                // 2. Comprobación del estado inicial
                assert cita1.estaProgramada() : "cita1 debe estar programada";
                assert cita2.estaProgramada() : "cita2 debe estar programada";
                assert repBateria.getEstado() == EstadoIntervencion.pendiente : "repBateria debe estar pendiente";
                assert revisionITV.getEstado() == EstadoIntervencion.pendiente : "revisionITV debe estar pendiente";
                assert bateriaCoche.getStock() == 5 : "El stock inicial de bateriaCoche debe ser 5";
                assert !bateriaCoche.isBajoMinimos() : "bateriaCoche (5 >= 5) no debe estar bajo mínimos";
                System.out.println("Estado inicial: bateriaCoche stock = " + bateriaCoche.getStock()
                                + ", bajoMinimos = " + bateriaCoche.isBajoMinimos());

                // 3.1 Cita::iniciar()
                avanzarHasta(reloj, 2);
                cita1.iniciar();
                System.out.println("cita1.iniciar() -> " + cita1.getEstado());
                assert cita1.estaEnCurso() : "cita1 debe estar enCurso";

                // 3.2 Reparacion::iniciar() y finalizar()
                repBateria.iniciar();
                System.out.println("repBateria.iniciar() -> " + repBateria.getEstado()
                                + ", bateriaCoche stock = " + bateriaCoche.getStock()
                                + ", bajoMinimos = " + bateriaCoche.isBajoMinimos());
                assert repBateria.getEstado() == EstadoIntervencion.enCurso : "repBateria debe estar enCurso";
                assert bateriaCoche.getStock() == 4 : "El stock de bateriaCoche debe ser 4";
                assert bateriaCoche.isBajoMinimos() : "bateriaCoche (4 < 5) debe estar bajo mínimos";

                avanzarHasta(reloj, 4);
                repBateria.finalizar();
                System.out.println("repBateria.finalizar() -> " + repBateria.getEstado()
                                + ", imBateria.subtotal = " + imBateria.getSubtotal());
                assert repBateria.getEstado() == EstadoIntervencion.finalizada : "repBateria debe estar finalizada";
                assert iguales(imBateria.getSubtotal(), 45.0) : "El subtotal de imBateria debe ser 45";

                // 3.3 Cita::completar()
                cita1.completar();
                System.out.println("cita1.completar() -> " + cita1.getEstado());
                assert cita1.estaCompletada() : "cita1 debe estar completada";

                // 3.4 Cita::cancelar()
                cita2.cancelar();
                System.out.println("cita2.cancelar() -> " + cita2.getEstado()
                                + ", revisionITV = " + revisionITV.getEstado());
                assert cita2.estaCancelada() : "cita2 debe estar cancelada";
                assert revisionITV.getEstado() == EstadoIntervencion.pendiente : "revisionITV debe seguir pendiente";

                // 3.5 Cita::reprogramar()
                cita2.reprogramar();
                System.out.println("cita2.reprogramar() -> " + cita2.getEstado());
                assert cita2.estaProgramada() : "cita2 debe estar programada";

                // 4. Estado final
                assert cita1.estaCompletada() : "cita1 debe acabar completada";
                assert cita2.estaProgramada() : "cita2 debe acabar programada";
                assert repBateria.getEstado() == EstadoIntervencion.finalizada : "repBateria debe acabar finalizada";
                assert revisionITV.getEstado() == EstadoIntervencion.pendiente : "revisionITV debe acabar pendiente";
                assert bateriaCoche.getStock() == 4 : "El stock final de bateriaCoche debe ser 4";
                assert bateriaCoche.isBajoMinimos() : "bateriaCoche debe acabar bajo mínimos";
                System.out.println("Estado final: cita1 = " + cita1.getEstado() + ", cita2 = " + cita2.getEstado()
                                + ", repBateria = " + repBateria.getEstado() + ", revisionITV = "
                                + revisionITV.getEstado()
                                + ", bateriaCoche stock = " + bateriaCoche.getStock()
                                + ", bajoMinimos = " + bateriaCoche.isBajoMinimos());

                System.out.println("Escenario 1 completado.");
        }

        // Observador: kit de embrague pasa bajo minimos y alerta al Jefe
        private static void escenarioObserverKitEmbrague() {
                System.out.println("\n=== Escenario Observer: kit de embrague bajo minimos ===");

                Jefe jefe = new Jefe(
                                "99887766X", "Elena", "Martin Gomez", "600333444", "elena@taller.es",
                                10, 2600.0);

                Repuesto kitEmbrague = new Repuesto(
                                "REP-EMB-01", TipoRepuesto.values()[0], "Kit de embrague",
                                180.0, 3, 2);
                kitEmbrague.suscribir(jefe);

                // Al pasar de stock 3 a 1 (con stockMinimo = 2) dispara actualizar(kitEmbrague)
                kitEmbrague.consumirStock(2);

                assert kitEmbrague.isBajoMinimos() : "El kit de embrague deberia estar bajo minimos";
                assert !jefe.getAlertasStock().isEmpty() : "El jefe deberia haber recibido la alerta de stock";

                System.out.println("Escenario Observer completado.");
        }

        // Decorator: lavado con extras combinados (Encerado + Ozono) y repercusión en
        // Factura
        private static void escenarioDecoratorLavado() {
                System.out.println("\n=== Escenario Decorator: lavado con extras (Encerado + Ozono) ===");

                Cliente cliente = new Cliente("77777777G", "Marta", "Sanz Vidal", "600444555",
                                "marta.sanz@email.com", "Paseo del Parque 10, Malaga",
                                "4321JKL", "Toyota", "Corolla", 2022, 32000, TipoVehiculo.coche);
                Vehiculo coche = cliente.getVehiculos().nextElement();

                ZonaTrabajo zona = new ZonaTrabajo("Z-COCHE-03", TipoVehiculo.coche, 2);
                Mecanico mecanico = new Mecanico("88888888H", "David", "Torres Ruiz", "600666777",
                                "david.torres@taller.com", 5, 1700.0, TipoVehiculo.coche);

                Cita cita = new Cita(60, 62, "Lavado integral con tratamientos extra", coche, zona);

                // 1. Lavado base (22.0 €) + Encerado (10.0 €) + Ozono (15.0 €) = 47.0 €
                Lavado lavadoBase = new Lavado("Lavado integral", cita, TipoLavado.ambos);
                ComponenteLavado lavadoDecorado = new Ozono(new Encerado(lavadoBase));

                System.out.println("Descripcion decorada: " + lavadoDecorado.getDescripcion());
                System.out.println("Coste lavado + extras: " + lavadoDecorado.getCoste());

                assert lavadoDecorado.getDescripcion().equals("Lavado integral + Encerado + Desinfección con ozono")
                                : "La descripción decorada debe concatenar ambos extras";
                assert iguales(lavadoDecorado.getCoste(), 47.0)
                                : "El coste del lavado decorado debe ser 47.0 (22 + 10 + 15)";
                assert iguales(lavadoBase.getCosteTotal(), 47.0)
                                : "lavadoBase.getCosteTotal() debe reflejar el envoltorio exterior (47.0)";

                // 2. Asignar mecánico (1.0 h * 20.0 € = 20.0 € mano de obra) y completar ciclo
                new IntervencionMecanico(lavadoBase, mecanico, 1.0, 20.0, "Lavado, encerado y ozonización");

                cita.iniciar();
                lavadoBase.iniciar();
                lavadoBase.finalizar();
                cita.completar();

                // 3. Factura: baseImponible = 20.0 (mano de obra) + 47.0 (lavado decorado) =
                // 67.0 €
                Factura factura = new Factura("FAC-DEC-001", 63, 21.0, cita);
                System.out.println("Factura " + factura.getNumero() + ": baseImponible = " + factura.getBaseImponible()
                                + ", importeTotal = " + factura.getImporteTotal());

                assert iguales(factura.getBaseImponible(), 67.0)
                                : "La base imponible debe sumar mano de obra (20.0) + lavado con extras (47.0)";
                assert iguales(factura.getImporteTotal(), 81.07)
                                : "El importe total con 21% IVA debe ser 81.07";

                System.out.println("Escenario Decorator completado.");
        }

        // 2. Reproducción de escenario_valido_completo.soil
        private static void escenarioValidoCompleto(Clock reloj) {
                System.out.println("\n=== Escenario 2: escenario_valido_completo ===");

                // 2. Usuarios: clientes (cada uno con su primer vehículo), mecánicos y jefe
                Cliente clienteMoroso = new Cliente("11111111A", "Carlos", "Gomez Perez", "600111222",
                                "carlos.gomez@email.com", "Avda. de Andalucia 12, Malaga",
                                "1234ABC", "Seat", "Leon", 2019, 78000, TipoVehiculo.coche);
                Vehiculo coche1 = clienteMoroso.getVehiculos().nextElement();
                System.out.println(
                                "new Cliente(" + clienteMoroso.getDni() + ") con su vehículo " + coche1.getMatricula());

                Cliente clienteAlDia = new Cliente("22222222B", "Elena", "Navarro Soler", "600333444",
                                "elena.navarro@email.com", "Calle Alcazabilla 8, Malaga",
                                "5678DEF", "Yamaha", "MT-07", 2021, 19500, TipoVehiculo.moto);
                Vehiculo moto1 = clienteAlDia.getVehiculos().nextElement();
                System.out.println(
                                "new Cliente(" + clienteAlDia.getDni() + ") con su vehículo " + moto1.getMatricula());

                Mecanico mecCoches = new Mecanico("33333333C", "Antonio", "Lopez Garcia", "600555666",
                                "antonio.lopez@taller.com", 7, 1800.0, TipoVehiculo.coche);
                System.out.println(
                                "new Mecanico(" + mecCoches.getDni() + ") especialidad " + mecCoches.getEspecialidad());

                Mecanico mecMotos = new Mecanico("44444444D", "Lucia", "Ruiz Mendoza", "600777888",
                                "lucia.ruiz@taller.com", 4, 1650.0, TipoVehiculo.moto);
                System.out.println(
                                "new Mecanico(" + mecMotos.getDni() + ") especialidad " + mecMotos.getEspecialidad());

                Jefe jefeTaller = new Jefe("55555555E", "Javier", "Ortega Campos", "600999000",
                                "javier.ortega@taller.com", 12, 2600.0);
                System.out.println("new Jefe(" + jefeTaller.getDni() + ")");

                // 3. Zonas de trabajo
                ZonaTrabajo zonaCoches = new ZonaTrabajo("Z-COCHE-01", TipoVehiculo.coche, 2);
                System.out.println("new ZonaTrabajo(" + zonaCoches.getCodigo() + ")");
                ZonaTrabajo zonaMotos = new ZonaTrabajo("Z-MOTO-01", TipoVehiculo.moto, 2);
                System.out.println("new ZonaTrabajo(" + zonaMotos.getCodigo() + ")");

                // 4. Repuestos: empiezan con una unidad más (11 y 3) porque la reparación
                // de la cita 2 consume una de cada uno y en el .soil quedan 10 y 2
                Repuesto repFiltro = new Repuesto("REF-FIL-001", TipoRepuesto.filtroAceite,
                                "Filtro de aceite Bosch", 20.0, 11, 3);
                System.out.println("new Repuesto(" + repFiltro.getCodigoReferencia() + ") stock = "
                                + repFiltro.getStock());
                Repuesto repEmbrague = new Repuesto("REF-MOT-002", TipoRepuesto.piezaMotor,
                                "Kit de embrague bimasa", 180.0, 3, 5);
                System.out.println("new Repuesto(" + repEmbrague.getCodigoReferencia() + ") stock = "
                                + repEmbrague.getStock());
                assert repFiltro.getStock() == 11 : "El stock inicial de repFiltro debe ser 11";
                assert repEmbrague.getStock() == 3 : "El stock inicial de repEmbrague debe ser 3";

                // 5. Cita 1 (coche1): revisión no apta + lavado -> factura pagada
                Cita cita1 = new Cita(5, 8, "Revision pre-ITV y limpieza integral", coche1, zonaCoches);
                System.out.println("new Cita(cita1) [5, 8) -> " + cita1.getEstado());
                Revision revCoche = new Revision("Inspeccion general de seguridad y transmision", cita1,
                                "Desgaste severo en el embrague; requiere sustitucion", false);
                System.out.println("new Revision(revCoche) apto = " + revCoche.isApto());
                new IntervencionMecanico(revCoche, mecCoches, 1.0, 40.0, "Diagnosis completa y prueba en elevador");
                System.out.println("new IntervencionMecanico(revCoche, mecCoches) 1.0 h x 40.0");
                Lavado lavCoche = new Lavado("Limpieza interior y exterior tras revision", cita1, TipoLavado.ambos);
                System.out.println("new Lavado(lavCoche) " + lavCoche.getTipoLavado());
                new IntervencionMecanico(lavCoche, mecCoches, 1.0, 20.0, "Lavado carroceria y aspirado interior");
                System.out.println("new IntervencionMecanico(lavCoche, mecCoches) 1.0 h x 20.0");

                avanzarHasta(reloj, 5);
                cita1.iniciar();
                System.out.println("cita1.iniciar() -> " + cita1.getEstado());
                revCoche.iniciar();
                System.out.println("revCoche.iniciar() -> " + revCoche.getEstado());
                revCoche.finalizar();
                System.out.println("revCoche.finalizar() -> " + revCoche.getEstado());
                lavCoche.iniciar();
                System.out.println("lavCoche.iniciar() -> " + lavCoche.getEstado());
                lavCoche.finalizar();
                System.out.println("lavCoche.finalizar() -> " + lavCoche.getEstado());
                avanzarHasta(reloj, 8);
                cita1.completar();
                System.out.println("cita1.completar() -> " + cita1.getEstado());

                avanzarHasta(reloj, 9);
                Factura factPagada = new Factura("FAC-2026-001", 9, 21.0, cita1);
                System.out.println("new Factura(" + factPagada.getNumero() + ") baseImponible = "
                                + factPagada.getBaseImponible()
                                + ", importeTotal = " + factPagada.getImporteTotal());
                new Pago(9, 99.22, MetodoPago.tarjeta, factPagada);
                System.out.println("new Pago(99.22) -> estadoPago = " + factPagada.getEstadoPago());

                // 6. Cita 2 (coche1): reparación grave derivada -> factura parcial
                Cita cita2 = new Cita(10, 14, "Sustitucion de embrague derivada de revision", coche1, zonaCoches);
                System.out.println("new Cita(cita2) [10, 14) -> " + cita2.getEstado());
                Reparacion repGraveEmbrague = new Reparacion("Sustitucion completa de kit de embrague y filtro", cita2,
                                "Embrague patinando en marchas largas", GravedadAveria.grave, jefeTaller);
                System.out.println("new Reparacion(repGraveEmbrague) " + repGraveEmbrague.getGravedad()
                                + ", supervisor " + repGraveEmbrague.getSupervisor().getDni());
                repGraveEmbrague.setRevisionOrigen(revCoche);
                System.out.println("repGraveEmbrague.setRevisionOrigen(revCoche)");
                new IntervencionMecanico(repGraveEmbrague, mecCoches, 3.0, 50.0,
                                "Desmontaje caja de cambios y montaje kit embrague");
                System.out.println("new IntervencionMecanico(repGraveEmbrague, mecCoches) 3.0 h x 50.0");
                // Los detalles se crean antes de iniciar la reparación para que se descuente el
                // stock
                new DetalleRepuesto(repGraveEmbrague, repFiltro, 1);
                System.out.println("new DetalleRepuesto(repGraveEmbrague, repFiltro) cantidad = 1");
                new DetalleRepuesto(repGraveEmbrague, repEmbrague, 1);
                System.out.println("new DetalleRepuesto(repGraveEmbrague, repEmbrague) cantidad = 1");

                avanzarHasta(reloj, 10);
                cita2.iniciar();
                System.out.println("cita2.iniciar() -> " + cita2.getEstado());
                repGraveEmbrague.iniciar();
                System.out.println("repGraveEmbrague.iniciar() -> " + repGraveEmbrague.getEstado()
                                + ", stock filtro = " + repFiltro.getStock() + ", stock embrague = "
                                + repEmbrague.getStock());
                repGraveEmbrague.finalizar();
                System.out.println("repGraveEmbrague.finalizar() -> " + repGraveEmbrague.getEstado());
                avanzarHasta(reloj, 14);
                cita2.completar();
                System.out.println("cita2.completar() -> " + cita2.getEstado());

                avanzarHasta(reloj, 15);
                Factura factParcial = new Factura("FAC-2026-002", 15, 21.0, cita2);
                System.out.println("new Factura(" + factParcial.getNumero() + ") baseImponible = "
                                + factParcial.getBaseImponible()
                                + ", importeTotal = " + factParcial.getImporteTotal());
                avanzarHasta(reloj, 16);
                new Pago(16, 200.00, MetodoPago.transferencia, factParcial);
                System.out.println("new Pago(200.00) -> estadoPago = " + factParcial.getEstadoPago());

                // 7. Cita 3 (moto1): revisión apta -> factura pendiente
                Cita cita3 = new Cita(20, 22, "Revision periodica de los 20.000 km", moto1, zonaMotos);
                System.out.println("new Cita(cita3) [20, 22) -> " + cita3.getEstado());
                Revision revMoto = new Revision("Revision de niveles, frenos y cadena", cita3,
                                "Moto en perfecto estado mecanico", true);
                System.out.println("new Revision(revMoto) apto = " + revMoto.isApto());
                new IntervencionMecanico(revMoto, mecMotos, 1.0, 30.0, "Revision general y tensado de cadena");
                System.out.println("new IntervencionMecanico(revMoto, mecMotos) 1.0 h x 30.0");

                avanzarHasta(reloj, 20);
                cita3.iniciar();
                System.out.println("cita3.iniciar() -> " + cita3.getEstado());
                revMoto.iniciar();
                System.out.println("revMoto.iniciar() -> " + revMoto.getEstado());
                revMoto.finalizar();
                System.out.println("revMoto.finalizar() -> " + revMoto.getEstado());
                avanzarHasta(reloj, 22);
                cita3.completar();
                System.out.println("cita3.completar() -> " + cita3.getEstado());

                avanzarHasta(reloj, 40);
                Factura factPendiente = new Factura("FAC-2026-003", 40, 21.0, cita3);
                System.out.println("new Factura(" + factPendiente.getNumero() + ") baseImponible = "
                                + factPendiente.getBaseImponible()
                                + ", importeTotal = " + factPendiente.getImporteTotal());

                // 8. Verificación de atributos derivados con el reloj en 50
                avanzarHasta(reloj, 50);

                assert cita1.getDuracionEstimada() == 3 : "La duración estimada de cita1 debe ser 3";
                assert cita2.getDuracionEstimada() == 4 : "La duración estimada de cita2 debe ser 4";
                assert iguales(revCoche.getCosteManoObra(), 40.0) : "El coste de mano de obra de revCoche debe ser 40";
                assert iguales(repGraveEmbrague.getCosteManoObra(), 150.0)
                                : "El coste de mano de obra de repGraveEmbrague debe ser 150";

                assert repFiltro.getStock() == 10 : "El stock final de repFiltro debe ser 10";
                assert repEmbrague.getStock() == 2 : "El stock final de repEmbrague debe ser 2";
                assert !repFiltro.isBajoMinimos() : "repFiltro (10 >= 3) no debe estar bajo mínimos";
                assert repEmbrague.isBajoMinimos() : "repEmbrague (2 < 5) debe estar bajo mínimos";
                System.out.println("repFiltro stock = " + repFiltro.getStock() + ", bajoMinimos = "
                                + repFiltro.isBajoMinimos());
                System.out.println("repEmbrague stock = " + repEmbrague.getStock() + ", bajoMinimos = "
                                + repEmbrague.isBajoMinimos());

                assert iguales(factPagada.getBaseImponible(), 82.0) : "La base imponible de FAC-2026-001 debe ser 82";
                assert iguales(factPagada.getImporteTotal(), 99.22) : "El importe total de FAC-2026-001 debe ser 99.22";
                assert iguales(factPagada.getTotalPagado(), 99.22) : "El total pagado de FAC-2026-001 debe ser 99.22";
                assert factPagada.getEstadoPago() == EstadoPago.pagada : "FAC-2026-001 debe estar pagada";
                System.out.println(factPagada.getNumero() + ": estadoPago = " + factPagada.getEstadoPago());

                assert iguales(factParcial.getBaseImponible(), 350.0)
                                : "La base imponible de FAC-2026-002 debe ser 350";
                assert iguales(factParcial.getImporteTotal(), 423.5)
                                : "El importe total de FAC-2026-002 debe ser 423.5";
                assert iguales(factParcial.getTotalPagado(), 200.0) : "El total pagado de FAC-2026-002 debe ser 200";
                assert factParcial.getEstadoPago() == EstadoPago.parcial
                                : "FAC-2026-002 debe estar parcialmente pagada";
                System.out.println(factParcial.getNumero() + ": estadoPago = " + factParcial.getEstadoPago());

                assert iguales(factPendiente.getBaseImponible(), 30.0)
                                : "La base imponible de FAC-2026-003 debe ser 30";
                assert iguales(factPendiente.getImporteTotal(), 36.3)
                                : "El importe total de FAC-2026-003 debe ser 36.3";
                assert iguales(factPendiente.getTotalPagado(), 0.0) : "El total pagado de FAC-2026-003 debe ser 0";
                assert factPendiente.getEstadoPago() == EstadoPago.pendiente : "FAC-2026-003 debe estar pendiente";
                System.out.println(factPendiente.getNumero() + ": estadoPago = " + factPendiente.getEstadoPago());

                assert reloj.getNow() == 50 : "El reloj debe estar en 50";
                assert clienteMoroso.isMoroso() : "11111111A debe ser moroso (FAC-2026-002 parcial con 35 días)";
                assert !clienteAlDia.isMoroso() : "22222222B no debe ser moroso (FAC-2026-003 con 10 días)";
                System.out.println(clienteMoroso.getDni() + " moroso = " + clienteMoroso.isMoroso());
                System.out.println(clienteAlDia.getDni() + " moroso = " + clienteAlDia.isMoroso());

                // 9. Patrones Singular e Iterador
                assert Clock.ejemplar() == reloj : "Clock.ejemplar() debe devolver siempre el mismo reloj";
                System.out.println("Clock.ejemplar() == reloj -> " + (Clock.ejemplar() == reloj));

                int pendientesMoroso = 0;
                Factura primeraMoroso = null;
                Iterador<Factura> itMoroso = clienteMoroso.crearIterador();
                while (itMoroso.hayMas()) {
                        Factura f = itMoroso.siguiente();
                        if (primeraMoroso == null) {
                                primeraMoroso = f;
                        }
                        pendientesMoroso++;
                        System.out.println(clienteMoroso.getDni() + " pendiente: " + f.getNumero() + " -> "
                                        + f.getEstadoPago());
                }
                assert pendientesMoroso == 1 : "11111111A debe tener exactamente 1 factura pendiente";
                assert primeraMoroso.getNumero().equals("FAC-2026-002")
                                : "La pendiente de 11111111A debe ser FAC-2026-002";
                assert primeraMoroso.getEstadoPago() == EstadoPago.parcial : "FAC-2026-002 debe estar parcial";

                int pendientesAlDia = 0;
                Factura primeraAlDia = null;
                Iterador<Factura> itAlDia = clienteAlDia.crearIterador();
                while (itAlDia.hayMas()) {
                        Factura f = itAlDia.siguiente();
                        if (primeraAlDia == null) {
                                primeraAlDia = f;
                        }
                        pendientesAlDia++;
                        System.out.println(clienteAlDia.getDni() + " pendiente: " + f.getNumero() + " -> "
                                        + f.getEstadoPago());
                }
                assert pendientesAlDia == 1 : "22222222B debe tener exactamente 1 factura pendiente";
                assert primeraAlDia.getNumero().equals("FAC-2026-003")
                                : "La pendiente de 22222222B debe ser FAC-2026-003";
                assert primeraAlDia.getEstadoPago() == EstadoPago.pendiente : "FAC-2026-003 debe estar pendiente";

                System.out.println("Escenario 2 completado.");
        }

        // 3. Escenario que viola un invariante y verifica que salta AssertionError con
        // -ea
        private static void escenarioViolacionInvariante() {
                System.out.println("\n=== Escenario 3: violación de invariante (assert) ===");

                boolean falloEsperado = false;
                try {
                        // Violación intencionada de la regla (4) DatosEmpleadoValidos: salario <= 0
                        new Mecanico(
                                        "99999999Z", "Prueba", "Invalida", "600999888", "prueba@taller.es",
                                        2, 0.0, TipoVehiculo.values()[0]);
                        assert false : "Debía haber saltado AssertionError por salario <= 0";
                } catch (AssertionError e) {
                        falloEsperado = true;
                        System.out.println("AssertionError capturado correctamente: " + e.getMessage());
                }

                assert falloEsperado : "El escenario de violación debía activar el assert";
                System.out.println("Escenario 3 completado.");
        }
}
// ++++ FIN DE BLOQUE DE CÓDIGO REVISADO POR IA MODIFIADO++++
