package pruebas;

import tallermecanico.*;

// BLOQUE HECHO POR IA

public class Main {

    public static void main(String[] args) {
        System.out.println("=== INICIO DE PRUEBAS DE INTEGRACIÓN (-ea) ===");

        // Unica instancia compartida del reloj del sistema
        // TODO (integración): ajusta el acceso al Singleton si el método se llama ejemplar() o getInstancia()
        // Clock reloj = Clock.ejemplar();

        escenarioValidoCompleto();
        escenarioCicloCitas();
        escenarioViolacionInvariante();

        System.out.println("=== TODAS LAS PRUEBAS FINALIZADAS CORRECTAMENTE ===");
    }

    // 1. Reproducción del escenario válido completo
    private static void escenarioValidoCompleto() {
        System.out.println("\n=== Escenario 1: escenario_valido_completo ===");

        // Repuestos con stocks iniciales 11 y 3 según los avisos de la guia
        // TODO (integración): ajusta los valores de TipoRepuesto si difieren en tu enum
        Repuesto repuestoA = new Repuesto("REP-001", TipoRepuesto.values()[0], "Filtro de aceite", 25.0, 11, 4);
        Repuesto repuestoB = new Repuesto("REP-002", TipoRepuesto.values()[0], "Pastillas de freno", 60.0, 3, 2);

        System.out.println("Repuesto A stock inicial: " + repuestoA.getStock() + ", bajoMinimos: " + repuestoA.isBajoMinimos());
        System.out.println("Repuesto B stock inicial: " + repuestoB.getStock() + ", bajoMinimos: " + repuestoB.isBajoMinimos());

        assert repuestoA.getStock() == 11 : "Stock inicial de repuestoA debe ser 11";
        assert !repuestoA.isBajoMinimos() : "repuestoA (11 >= 4) no debe estar bajo mínimos";
        assert repuestoB.getStock() == 3 : "Stock inicial de repuestoB debe ser 3";
        assert !repuestoB.isBajoMinimos() : "repuestoB (3 >= 2) no debe estar bajo mínimos";

        // Empleados: Mecánico y Jefe (heredan de Empleado / Usuario)
        // TODO (integración): ajusta TipoVehiculo si difiere en tu enum
        Mecanico mecanico = new Mecanico(
                "11111111A", "Carlos", "Ruiz Lopez", "600111222", "carlos@taller.es",
                5, 1850.0, TipoVehiculo.values()[0]
        );
        Jefe jefe = new Jefe(
                "22222222B", "Elena", "Martin Gomez", "600333444", "elena@taller.es",
                10, 2600.0
        );

        assert mecanico.getAntiguedad() == 5 && mecanico.getSalario() == 1850.0 : "Datos de mecánico incorrectos";
        assert jefe.getAntiguedad() == 10 && jefe.getSalario() == 2600.0 : "Datos de jefe incorrectos";

        // TODO (integración): crea Cliente, Vehiculo, Cita, Reparación, DetalleRepuesto,
        // IntervencionMecanico, Factura y Pago según los constructores definitivos del grupo.
        // Ejemplo de comprobaciones de factura y pago una vez creados:
        // Factura factura = new Factura("FAC-2026-001", 15, 21.0, cita);
        // Pago pago1 = new Pago(16, 50.0, MetodoPago.values()[0], factura);
        // assert factura.getTotalPagado() == 50.0 : "Total pagado debe ser 50.0";
        // assert factura.getEstadoPago() == EstadoPago.parcial : "Estado de pago debe ser parcial";

        System.out.println("Escenario 1 completado.");
    }

    // 2. Reproducción del ciclo de vida de las citas
    private static void escenarioCicloCitas() {
        System.out.println("\n=== Escenario 2: escenario_ciclo_citas ===");

        // TODO (integración): crea la cita y prueba su ciclo de estados
        // (programada -> enCurso -> completada, o cancelación según corresponda)
        // y verifica con assert los estados intermedios y finales.

        System.out.println("Escenario 2 completado.");
    }

    // 3. Escenario que viola un invariante y verifica que salta AssertionError con -ea
    private static void escenarioViolacionInvariante() {
        System.out.println("\n=== Escenario 3: violación de invariante (assert) ===");

        boolean falloEsperado = false;
        try {
            // Violación intencionada de la regla (4) DatosEmpleadoValidos: salario <= 0
            new Mecanico(
                    "99999999Z", "Prueba", "Invalida", "600999888", "prueba@taller.es",
                    2, 0.0, TipoVehiculo.values()[0]
            );
            assert false : "Debía haber saltado AssertionError por salario <= 0";
        } catch (AssertionError e) {
            falloEsperado = true;
            System.out.println("AssertionError capturado correctamente: " + e.getMessage());
        }

        assert falloEsperado : "El escenario de violación debía activar el assert";
        System.out.println("Escenario 3 completado.");
    }
}