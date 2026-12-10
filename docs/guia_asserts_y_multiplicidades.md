<!-- ++++ COMIENZO DE BLOQUE DE CÓDIGO GENERADO POR IA ++++ -->
# Guía para completar el código de andamiaje (asserts y multiplicidades)

Base: `java/andamiaje/src/tallermecanico/`. El código ya compila y tiene toda la
estructura (asociaciones bidireccionales consistentes, clases asociación
reificadas, constructores, atributos derivados y transiciones de estado). Lo que
falta son los **asserts**, que están marcados con `// TODO assert: ...` usando
**los mismos nombres que en `tallerMecanico_v2.use`**.

> Ejecutad siempre con `-ea` (IntelliJ: Run → Edit Configurations → Modify options →
> Add VM options → `-ea`). Sin `-ea` los asserts no se ejecutan.

---

## 1. Convención (todos igual)

Cada clase tiene un método `void comprobarInvariantes()` (visibilidad de paquete).
**Las llamadas a este método ya están puestas** en los constructores y en todos los
métodos que modifican estado, incluidas las llamadas a los objetos *afectados*
(por ejemplo, crear una `Cita` comprueba también el vehículo y la zona). **No hay
que añadir llamadas nuevas**, solo rellenar los métodos.

Para cada invariante: un método privado `boolean invNombre()` y un `assert`
con el nombre USE como mensaje.

```java
void comprobarInvariantes() {
    assert invDatosVehiculoValidos() : "Vehiculo::DatosVehiculoValidos";
    assert invMatriculaUnica()       : "Vehiculo::MatriculaUnica";
}

private boolean invDatosVehiculoValidos() {
    return this.anio >= 1900 && this.kilometraje >= 0;
}

// X.allInstances()->isUnique(...)  ->  registro estático 'instancias'
private boolean invMatriculaUnica() {
    Set<String> vistas = new HashSet<>();
    for (Vehiculo v : instancias) {
        if (!vistas.add(v.matricula)) return false;
    }
    return true;
}
```

Multiplicidades obligatorias y pre/post: `assert` directo en el sitio del TODO.

```java
assert propietario != null : "Multiplicidad VehiculosCliente: propietario [1]";
assert this.estado == EstadoCita.programada : "Cita::iniciar() pre puedeIniciarCita";
```

**En subclases**, `comprobarInvariantes()` empieza con `super.comprobarInvariantes();`
(ya está así en el código).

**Por qué los constructores de clases abstractas (`Usuario`, `Empleado`, `Intervencion`)
no llaman a `comprobarInvariantes()`:** en Java se ejecutaría la versión de la subclase
antes de que la subclase haya inicializado sus atributos (por ejemplo, la especialidad
del mecánico aún sería `null`). Lo hace el constructor de la clase concreta, al final.

---

## 2. Invariantes por clase y responsable (según la pestaña "Repartir JAVA")

| Clase | Invariantes USE | Responsable |
|---|---|---|
| `Clock` | SingletonClock, TiempoNoNegativo | Nacho |
| `Usuario` | DniUnico | Nacho |
| `Cliente` | multiplicidad vehiculos [1..*] | Nacho |
| `Vehiculo` | MatriculaUnica, DatosVehiculoValidos, SinSolapamientoCitasVehiculo, UnicaCitaEnCursoPorVehiculo | Nacho |
| `ZonaTrabajo` | CodigoZonaUnico, CapacidadPositiva, NoSuperarCapacidadZona | Sergio |
| `Cita` | IntervaloCitaValido, ZonaCompatibleConVehiculo, FacturaSoloEnCitaCompletada, CitaCanceladaIntervencionesPendientes, CitaCompletadaIntervencionesFinalizadas | Sergio |
| `Intervencion` | IntervencionEnCursoSoloSiCitaEnCurso, MecanicoObligatorioSiNoPendiente | J.L. |
| `Revision` | RevisionAptaSinReparaciones, ReparacionesDerivadasValidas | J.L. |
| `Reparacion` | JefeObligatorioEnReparacionGrave | J.L. |
| `Empleado` | DatosEmpleadoValidos | Raúl |
| `Mecanico` | EspecialidadMecanicoCompatible, UnicaIntervencionEnCurso, SinSolapamientoCitasActivasMecanico | Raúl |
| `IntervencionMecanico` | DatosTrabajoValidos + **un solo enlace por par (intervención, mecánico)** | Raúl |
| `Repuesto` | CodigoReferenciaUnico, DatosRepuestoValidos, StockComprometidoNoSuperaDisponible | Raúl |
| `DetalleRepuesto` | DatosDetalleRepuestoValidos + **un solo enlace por par (reparación, repuesto)** | Raúl |
| `Factura` | NumeroFacturaUnico, FechaEmisionPosteriorFinCita, IvaValido, SumaPagosNoSuperaTotal | Raúl |
| `Pago` | ImportePagoPositivo, FechaPagoValida | Raúl |

> Lo del "un solo enlace por par" no aparece como invariante en el `.use` porque USE
> lo garantiza solo en las clases asociación. Al reificarlas en Java hay que
> comprobarlo a mano: es un buen punto para explicar en la memoria.

---

## 3. Pre y postcondiciones de operaciones

| Operación | Pre (USE) | Post (USE) | Responsable |
|---|---|---|---|
| `Cita.iniciar()` | puedeIniciarCita | citaAhoraEnCurso | Sergio |
| `Cita.cancelar()` | puedeCancelarCita | citaAhoraCancelada | Sergio |
| `Cita.completar()` | puedeCompletarCita | citaAhoraCompletada | Sergio |
| `Cita.reprogramar()` | puedeReprogramarCita | citaAhoraProgramada | Sergio |
| `Intervencion.iniciar()` | estado pendiente (requisitos) | — | J.L. |
| `Intervencion.finalizar()` | estado enCurso (requisitos) | — | J.L. |
| `Reparacion.iniciar()` | stockSuficienteParaIniciar | reparacionIniciadaYStockActualizado | J.L. |

Para la post de `Reparacion.iniciar()` (`stock = stock@pre - cantidad`) hay que guardar
el stock de cada repuesto **antes** de descontar, por ejemplo en un `Map<Repuesto,Integer>`.

---

## 4. Multiplicidades (cómo está resuelta cada una)

| Asociación | Extremo | Cómo se garantiza | Assert pendiente en |
|---|---|---|---|
| VehiculosCliente | Vehiculo.propietario [1] | Parámetro del constructor de `Vehiculo`, `final` | `Vehiculo(...)` |
| VehiculosCliente | Cliente.vehiculos [1..*] | El constructor de `Cliente` crea su primer vehículo | `Cliente.comprobarInvariantes()` |
| CitasVehiculo | Cita.vehiculo [1] | Parámetro del constructor de `Cita`, `final` | `Cita(...)` |
| UsoZona | Cita.zona [1] | Parámetro del constructor de `Cita`, `final` | `Cita(...)` |
| IntervencionesCita | Intervencion.cita [1] | Parámetro del constructor de `Intervencion`, `final` | `Intervencion(...)` |
| IntervencionesCita | Cita.intervenciones [1..*] | Se crean justo después de la cita (Intervencion es abstracta y necesita su cita) | Inicio de `iniciar/cancelar/completar/reprogramar` |
| SupervisionIntervencion | Intervencion.supervisor [0..1] | Atributo simple; **unidireccional** Intervencion → Jefe | — |
| ReparacionesDerivadas | Reparacion.revisionOrigen [0..1] | `setRevisionOrigen()` actualiza los dos extremos | — |
| FacturacionCita | Factura.cita [1] | Parámetro del constructor de `Factura`, `final` | `Factura(...)` |
| FacturacionCita | Cita.factura [0..1] | Lo asigna el constructor de `Factura` | `Cita.setFactura()` (que no tuviera ya una) |
| PagosFactura | Pago.factura [1] | Parámetro del constructor de `Pago`, `final` | `Pago(...)` |
| IntervencionMecanico | ambos extremos [1] | La clase asociación los recibe en el constructor y se añade a los dos | `IntervencionMecanico(...)` |
| DetalleRepuesto | ambos extremos [1] | Igual que la anterior | `DetalleRepuesto(...)` |

Reglas del Tema 5 aplicadas en todo el código:

- atributos y colecciones `private`;
- getters de colecciones con `Collections.unmodifiableList(...)`;
- los `add`/`remove` de las asociaciones tienen visibilidad de paquete y solo los llama la clase que gestiona el enlace;
- no hay setters públicos de asociaciones.

---

## 5. Avisos para el `Main` (Raúl)

- Los registros `instancias` (para DniUnico, MatriculaUnica, etc.) son estáticos y
  **duran toda la ejecución**. Si el Main monta varios escenarios, usad DNIs,
  matrículas, códigos y números de factura distintos en cada uno, y **un único `Clock`**
  (si no, saltará SingletonClock).
- Las citas nacen siempre `programada`. Para reproducir `escenario_valido_completo.soil`
  hay que recorrer el ciclo: `cita.iniciar()` → `intervencion.iniciar()` / `finalizar()`
  → `cita.completar()` → `new Factura(...)` → `new Pago(...)`.
- `Reparacion.iniciar()` descuenta el stock. Para que al final queden los valores del
  `.soil` (filtro 10, embrague 2), los repuestos tienen que empezar con una unidad más
  (11 y 3).
- Los `DetalleRepuesto` se crean **antes** de iniciar la reparación (si no, no se
  descuenta su stock).

---

## 6. Trazabilidad de IA

Todo el código de `java/andamiaje` está dentro de bloques
`// ++++ COMIENZO/FIN DE BLOQUE DE CÓDIGO GENERADO POR IA ++++`. **Cuando editéis una
clase** (por ejemplo, al rellenar sus asserts), cambiad sus marcas a
`// //// COMIENZO/FIN DE BLOQUE DE CÓDIGO DE IA MODIFICADO ////`, que es lo que pide el
profesor para código de IA adaptado por vosotros.

---

## 7. Qué tiene que reflejar el `.vpp` inicial

- Tipos Java: `int`, `double`, `boolean`, `String`, `List<...>`.
- Paquete `tallermecanico`.
- Nombres de rol en los extremos de las clases reificadas: `asignaciones`
  (Intervencion/Mecanico → IntervencionMecanico) y `detalles` (Reparacion/Repuesto →
  DetalleRepuesto). En el `.vpp` actual esos extremos no tienen nombre.
- Navegabilidad: todas bidireccionales salvo SupervisionIntervencion (flecha
  Intervencion → Jefe).
- Atributos derivados marcados con `/` y su getter (sin campo).
- Operaciones: `Cita.reprogramar()` (no `programar()`), `Reparacion.iniciar()`
  redefinida, `addX`/`removeX` con visibilidad de paquete (`~`), `eliminar()` en las
  clases reificadas, y los constructores tal como están en el código. El constructor
  de `Cita` ya no recibe `estado`, `factura` ni `duracionEstimada`.
- Colores: sin fondo lo hecho por vosotros, verde lo híbrido y azul lo de IA tal cual.
  El azul claro por defecto de Visual Paradigm se confunde con "IA".
<!-- ++++ FIN DE BLOQUE DE CÓDIGO GENERADO POR IA ++++ -->
