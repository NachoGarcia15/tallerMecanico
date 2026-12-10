<!-- ++++ COMIENZO DE BLOQUE DE CÓDIGO GENERADO POR IA ++++ -->
# Guía para completar el código de andamiaje (asserts y multiplicidades)

Base: `java/andamiaje/src/tallermecanico/`. El código compila y tiene toda la estructura:
asociaciones bidireccionales consistentes, clases asociación reificadas, constructores,
atributos derivados y transiciones de estado. Faltan los **asserts**. Cada sitio donde va
uno está marcado con un `// TODO (...)` con el número del invariante en el `.use`.

> Ejecutad siempre con `-ea` (IntelliJ: Run → Edit Configurations → Modify options →
> Add VM options → `-ea`). Sin `-ea` los asserts no se ejecutan.

---

## 1. Convención: estilo del profesor (solución de la Práctica 4)

- **Un `assert` en cada sitio marcado con TODO**, justo donde se puede romper la
  restricción. No hay un método general que compruebe todo.
- Encima de cada `assert`, un **comentario con el número** del invariante y, como mensaje
  del `assert`, el mismo texto explicativo.
- Si la condición no es trivial, se saca a un **método `boolean` con nombre de dominio**
  (`tieneSolapamientos()`, `superaCapacidad()`, `stockComprometido()`...). Se escribe en la
  clase del `context` del invariante y no es `private`, porque lo llaman otras clases.

```java
//(7) El vehículo no puede tener citas activas solapadas
assert !getVehiculo().tieneSolapamientos() : "(7) El vehículo no puede tener citas activas solapadas";
```

Si el invariante solo mira atributos de la propia clase, el assert va **antes de asignar**
y comprueba el parámetro:

```java
protected void setKilometraje(int kilometraje) {
	//(6) El kilometraje no puede ser negativo
	assert kilometraje >= 0 : "(6) El kilometraje no puede ser negativo";
	this.kilometraje = kilometraje;
}
```

### Formato de las marcas

| Marca | Qué es | Dónde está |
|---|---|---|
| `// TODO (n) assert Nombre: OCL` | Invariante n del `.use` | Ver tabla de la sección 2 |
| `// TODO (M) assert multiplicidad Asociacion: extremo [x..y]` | Multiplicidad obligatoria | Al principio del constructor que recibe el extremo |
| `// TODO (pre) assert nombre: condición` | Precondición | Al principio de la operación |
| `// TODO (post) assert nombre: condición` | Postcondición | Al final de la operación |
| `// TODO (par) assert: un solo enlace por par (A, B)` | Unicidad del enlace en la clase asociación | Al principio del constructor de la clase asociación |

### Dónde va cada tipo de invariante

- **Solo atributos de la propia clase**: en el constructor y en cada setter que toque esos
  atributos, **antes de asignar**. En las clases abstractas, en su constructor.
- **Unicidad (`allInstances()->isUnique`)**: en el constructor, **después de**
  `instancias.add(this)`.
- **Dependen de otros objetos**: **después** del cambio, en los métodos de la tabla.

Al rellenar un TODO, **se borra la línea del TODO** y se deja el comentario `//(n) ...` y el `assert`.

---

## 2. Invariantes (numerados en el orden del `.use`)

"Responsable" es el dueño de la clase del `context`, que escribe el método `boolean` si
hace falta. Cada `assert` lo escribe el dueño del fichero donde está el TODO (sección 4).

| n | Invariante | OCL resumido | Clase | TODO en | Responsable |
|---|---|---|---|---|---|
| 1 | SingletonClock | `Clock.allInstances()->size() = 1` | Clock | `Clock()` | Nacho |
| 2 | TiempoNoNegativo | `now >= 0` | Clock | `Clock()`, `setNow()` | Nacho |
| 3 | DniUnico | `Usuario.allInstances()->isUnique(dni)` | Usuario | `Usuario()` | Nacho |
| 4 | DatosEmpleadoValidos | `antiguedad >= 0 and salario > 0` | Empleado | `Empleado()`, `setAntiguedad()`, `setSalario()` | Raúl |
| 5 | MatriculaUnica | `Vehiculo.allInstances()->isUnique(matricula)` | Vehiculo | `Vehiculo()` | Nacho |
| 6 | DatosVehiculoValidos | `anio >= 1900 and kilometraje >= 0` | Vehiculo | `Vehiculo()`, `setKilometraje()` | Nacho |
| 7 | SinSolapamientoCitasVehiculo | citas activas (programada/enCurso) del vehículo no se solapan | Vehiculo | `Vehiculo.addCita()`, `Cita.iniciar()`, `Cita.reprogramar()` | Nacho |
| 8 | UnicaCitaEnCursoPorVehiculo | `citas->select(enCurso)->size() <= 1` | Vehiculo | `Vehiculo.addCita()`, `Cita.iniciar()`, `Cita.reprogramar()` | Nacho |
| 9 | CodigoZonaUnico | `ZonaTrabajo.allInstances()->isUnique(codigo)` | ZonaTrabajo | `ZonaTrabajo()` | Sergio |
| 10 | CapacidadPositiva | `maxVehiculos >= 1` | ZonaTrabajo | `ZonaTrabajo()`, `setMaxVehiculos()` | Sergio |
| 11 | NoSuperarCapacidadZona | en ningún instante más de `maxVehiculos` citas activas a la vez | ZonaTrabajo | `ZonaTrabajo.addCita()`, `setMaxVehiculos()`, `Cita.reprogramar()` | Sergio |
| 12 | IntervaloCitaValido | `inicio >= 0 and inicio < finEstimado` | Cita | `Cita()` | Sergio |
| 13 | ZonaCompatibleConVehiculo | `zona.tipoAdmitido = vehiculo.tipo` | Cita | `Cita()` | Sergio |
| 14 | FacturaSoloEnCitaCompletada | `factura.isDefined() implies estado = completada` | Cita | `Cita.setFactura()` | Sergio |
| 15 | CitaCanceladaIntervencionesPendientes | `cancelada implies intervenciones->forAll(pendiente)` | Cita | `Cita.cancelar()`, `Cita.addIntervencion()` | Sergio |
| 16 | CitaCompletadaIntervencionesFinalizadas | `completada implies intervenciones->forAll(finalizada)` | Cita | `Cita.completar()`, `Cita.addIntervencion()` | Sergio |
| 17 | IntervencionEnCursoSoloSiCitaEnCurso | `enCurso implies cita.estado = enCurso` | Intervencion | `Intervencion.iniciar()` | J.L. |
| 18 | MecanicoObligatorioSiNoPendiente | `estado <> pendiente implies mecanicos->notEmpty()` | Intervencion | `Intervencion.iniciar()`, `IntervencionMecanico.eliminar()` | J.L. |
| 19 | RevisionAptaSinReparaciones | `apto implies reparacionesDerivadas->isEmpty()` | Revision | `Revision.addReparacionDerivada()`, `setApto()` | J.L. |
| 20 | ReparacionesDerivadasValidas | derivadas del mismo vehículo y con cita que empieza después | Revision | `Revision.addReparacionDerivada()`, `setApto()` | J.L. |
| 21 | JefeObligatorioEnReparacionGrave | `gravedad = grave implies supervisor.isDefined()` | Reparacion | `Reparacion()`, `Intervencion.setSupervisor()` | J.L. |
| 22 | EspecialidadMecanicoCompatible | `intervenciones->forAll(cita.vehiculo.tipo = especialidad)` | Mecanico | `IntervencionMecanico()` | Raúl |
| 23 | UnicaIntervencionEnCurso | `intervenciones->select(enCurso)->size() <= 1` | Mecanico | `IntervencionMecanico()`, `Intervencion.iniciar()`, `Cita.reprogramar()` | Raúl |
| 24 | SinSolapamientoCitasActivasMecanico | citas activas del mecánico no se solapan | Mecanico | `IntervencionMecanico()`, `Intervencion.iniciar()`, `Cita.reprogramar()` | Raúl |
| 25 | DatosTrabajoValidos | `horas >= 0 and tarifa > 0 and (finalizada implies horas > 0)` | IntervencionMecanico | `IntervencionMecanico()`, `setHorasTrabajadas()`, `setTarifaHora()`, **`Intervencion.finalizar()`** | Raúl |
| 26 | CodigoReferenciaUnico | `Repuesto.allInstances()->isUnique(codigoReferencia)` | Repuesto | `Repuesto()` | Raúl |
| 27 | DatosRepuestoValidos | `precioUnitario >= 0 and stock >= 0 and stockMinimo >= 0` | Repuesto | `Repuesto()`, `setPrecioUnitario()`, `setStockMinimo()`, **`reponerStock()`**, **`consumirStock()`** | Raúl |
| 28 | StockComprometidoNoSuperaDisponible | unidades de detalles con reparación pendiente y cita no cancelada `<= stock` | Repuesto | `DetalleRepuesto()`, `DetalleRepuesto.setCantidad()`, `Repuesto.consumirStock()`, `Cita.reprogramar()` | Raúl |
| 29 | DatosDetalleRepuestoValidos | `cantidad > 0 and precioUnitarioAplicado >= 0` | DetalleRepuesto | `DetalleRepuesto()`, `setCantidad()` | Raúl |
| 30 | NumeroFacturaUnico | `Factura.allInstances()->isUnique(numero)` | Factura | `Factura()` | Raúl |
| 31 | FechaEmisionPosteriorFinCita | `fechaEmision > cita.finEstimado` | Factura | `Factura()` | Raúl |
| 32 | IvaValido | `iva >= 0 and iva <= 100` | Factura | `Factura()` | Raúl |
| 33 | SumaPagosNoSuperaTotal | `totalPagado <= importeTotal + 0.01` | Factura | `Factura.addPago()` | Raúl |
| 34 | ImportePagoPositivo | `importe > 0` | Pago | `Pago()` | Raúl |
| 35 | FechaPagoValida | `fechaPago >= factura.fechaEmision` | Pago | `Pago()` | Raúl |

En **negrita**, los sitios que no venían en el reparto y que se han añadido porque ahí
también se puede romper el invariante:

- **(25) en `Intervencion.finalizar()`**: al finalizar una intervención, cualquier
  asignación con `horasTrabajadas = 0` incumple `finalizada implies horasTrabajadas > 0`.
- **(27) en `reponerStock()` y `consumirStock()`**: cambian `stock` (son los "setters" del
  stock) y pueden dejarlo negativo.

### Sitios del reparto donde el invariante no se puede romper

Estos TODO se han dejado porque lo pedía el reparto. Con esta lógica el assert nunca va a
fallar: podéis quitarlos si lo justificáis en la memoria.

- (7) en `Cita.iniciar()`: programada y enCurso cuentan las dos como activas, así que el
  conjunto de citas activas no cambia.
- (8) en `Vehiculo.addCita()` y `Cita.reprogramar()`: la cita nueva o reprogramada queda
  `programada`, no `enCurso`.
- (20) en `Revision.setApto()`: `apto` no interviene en ese invariante.
- (23) en `Cita.reprogramar()`: una cita cancelada solo tiene intervenciones pendientes (15).
- (24) en `Intervencion.iniciar()`: no cambia el estado de ninguna cita.

### Casos no cubiertos (para comentar en la memoria)

- (33) también podría romperse si, **después** de emitir la factura, baja la base
  imponible (`setHorasTrabajadas()`, `setTarifaHora()`, `setCantidad()` o `eliminar()` de
  una cita ya facturada). Como esos métodos son `protected`, desde fuera del modelo no se
  puede hacer.
- (28) podría romperse con `reponerStock()` y unidades negativas. (27) solo lo detecta si
  el stock llega a ser negativo.

---

## 3. Pre y postcondiciones

| Operación | Pre | Post | Responsable |
|---|---|---|---|
| `Cita.iniciar()` | puedeIniciarCita | citaAhoraEnCurso | Sergio |
| `Cita.cancelar()` | puedeCancelarCita | citaAhoraCancelada | Sergio |
| `Cita.completar()` | puedeCompletarCita | citaAhoraCompletada | Sergio |
| `Cita.reprogramar()` | puedeReprogramarCita | citaAhoraProgramada | Sergio |
| `Intervencion.iniciar()` | intervencionPendiente (no está en el `.use`, sale de los requisitos) | — | J.L. |
| `Intervencion.finalizar()` | intervencionEnCurso (no está en el `.use`, sale de los requisitos) | — | J.L. |
| `Reparacion.iniciar()` | stockSuficienteParaIniciar | reparacionIniciadaYStockActualizado | J.L. |

Para la post de `Reparacion.iniciar()` (`stock = stock@pre - cantidad`) hay que guardar el
stock de cada repuesto **antes** de descontarlo, por ejemplo en un `Map<Repuesto, Integer>`.

---

## 4. Recuento de TODO por fichero

| Fichero | TODO | Dueño del fichero |
|---|---|---|
| `Clock` | 3 | Nacho |
| `Usuario` | 1 | Nacho |
| `Cliente` | 1 | Nacho |
| `Vehiculo` | 6 | Nacho |
| `Cita` | 30 | Sergio |
| `ZonaTrabajo` | 5 | Sergio |
| `Intervencion` | 9 | J.L. |
| `Revision` | 4 | J.L. |
| `Reparacion` | 3 | J.L. |
| `Lavado` | 0 | J.L. |
| `Empleado` | 3 | Raúl |
| `Mecanico`, `Jefe` | 0 | Raúl |
| `IntervencionMecanico` | 10 | Raúl |
| `Repuesto` | 7 | Raúl |
| `DetalleRepuesto` | 7 | Raúl |
| `Factura` | 5 | Raúl |
| `Pago` | 3 | Raúl |
| **Total** | **97** | |

`Cita` tiene muchos porque sus transiciones pueden romper invariantes de otras clases
(7, 8, 11, 23, 24 y 28). Para esos, Sergio escribe el `assert` llamando al método
`boolean` que haga el dueño del invariante (por ejemplo, `getVehiculo().tieneSolapamientos()`).
Acordad el nombre del método antes de empezar.

---

## 5. Multiplicidades (cómo está resuelta cada una)

| Asociación | Extremo | Cómo se garantiza | TODO (M) en |
|---|---|---|---|
| VehiculosCliente | Vehiculo.propietario [1] | Parámetro del constructor de `Vehiculo`, `final` | `Vehiculo()` |
| VehiculosCliente | Cliente.vehiculos [1..*] | El constructor de `Cliente` crea su primer vehículo | final de `Cliente()` |
| CitasVehiculo | Cita.vehiculo [1] | Parámetro del constructor de `Cita`, `final` | `Cita()` |
| UsoZona | Cita.zona [1] | Parámetro del constructor de `Cita`, `final` | `Cita()` |
| IntervencionesCita | Intervencion.cita [1] | Parámetro del constructor de `Intervencion`, `final` | `Intervencion()` |
| IntervencionesCita | Cita.intervenciones [1..*] | Las intervenciones se crean justo después de la cita | inicio de `iniciar/cancelar/completar/reprogramar` |
| SupervisionIntervencion | Intervencion.supervisor [0..1] | Atributo simple, **unidireccional** Intervencion → Jefe. `Reparacion` lo recibe en el constructor (puede ser `null`) | — |
| ReparacionesDerivadas | Reparacion.revisionOrigen [0..1] | `setRevisionOrigen()` actualiza los dos extremos | — |
| FacturacionCita | Factura.cita [1] | Parámetro del constructor de `Factura`, `final` | `Factura()` |
| FacturacionCita | Cita.factura [0..1] | Lo asigna el constructor de `Factura` | `Cita.setFactura()` (la cita no tenía ya factura) |
| PagosFactura | Pago.factura [1] | Parámetro del constructor de `Pago`, `final` | `Pago()` |
| IntervencionMecanico | intervencion [1], mecanico [1] | La clase asociación los recibe en el constructor y se añade a los dos | `IntervencionMecanico()` + (par) |
| DetalleRepuesto | reparacion [1], repuesto [1] | Igual que la anterior | `DetalleRepuesto()` + (par) |

Reglas aplicadas en todo el código (Tema 5 y solución de la Práctica 4):

- atributos y colecciones `private`;
- getters de colecciones que devuelven `Enumeration<X>` (`return enumeration(lista);`).
  Dentro de la clase se recorre la lista privada; desde fuera, con `while (e.hasMoreElements())`;
- setters de atributos y `addX`/`removeX` de asociaciones `protected` (con su validación);
- `public`: constructores, getters, operaciones de dominio (`iniciar`, `cancelar`,
  `completar`, `reprogramar`, `finalizar`, `reponerStock`, `avanzar`, `eliminar`),
  `setSupervisor` y `setRevisionOrigen`.

---

## 6. Avisos para el `Main` (Raúl)

- El `Main` debe ir **en otro paquete** (o en el paquete por defecto) para que no pueda
  usar los métodos `protected`. Los objetos se configuran con los constructores y las
  operaciones públicas.
- Constructor de `Reparacion`:
  `new Reparacion(descripcion, cita, averia, gravedad, supervisor)`.
  `supervisor` puede ser `null`, salvo si la gravedad es `grave` (invariante 21).
- Los getters de colecciones devuelven `Enumeration`. Por ejemplo, para el primer vehículo de un
  cliente: `cliente.getVehiculos().nextElement()`.
- El reloj se crea ya con su valor (`new Clock(50)`) o se mueve con `avanzar(dias)`.
  `setNow()` es `protected`.
- Los registros `instancias` (DniUnico, MatriculaUnica, etc.) son estáticos y **duran toda
  la ejecución**. Si el Main monta varios escenarios, usad DNIs, matrículas, códigos y
  números de factura distintos en cada uno, y **un único `Clock`** (si no, salta
  SingletonClock).
- Las citas nacen siempre `programada`. Para reproducir `escenario_valido_completo.soil`
  hay que recorrer el ciclo: `cita.iniciar()` → `intervencion.iniciar()` / `finalizar()`
  → `cita.completar()` → `new Factura(...)` → `new Pago(...)`.
- Los `DetalleRepuesto` se crean **antes** de iniciar la reparación; si no, su stock no se descuenta.
- `Reparacion.iniciar()` descuenta el stock. Para que al final queden los valores del
  `.soil` (filtro 10, embrague 2), los repuestos tienen que empezar con una unidad más
  (11 y 3).
- Las `IntervencionMecanico` se crean con las horas definitivas (`setHorasTrabajadas()`
  es `protected`). Con 0 horas no se puede finalizar la intervención (25).

---

## 7. Decisiones de diseño (para la memoria)

- **Cliente crea su primer vehículo.** `Cliente [1] — Vehiculo [1..*]` es obligatoria
  en los dos extremos: un cliente no puede existir sin vehículos ni un vehículo sin
  propietario. Para romper el ciclo, el constructor de `Cliente` recibe los datos de su
  primer vehículo y lo crea él mismo. Los demás vehículos se crean con
  `new Vehiculo(..., cliente)`. No hay `removeVehiculo()`: un vehículo no puede quedarse
  sin propietario.
- **Cita nace sin intervenciones.** `Intervencion` es abstracta y necesita su cita [1] en
  el constructor, así que la cita no puede nacer ya con una. Se crea primero la cita y
  justo después sus intervenciones (`new Revision/Reparacion/Lavado(..., cita)`). El
  [1..*] se comprueba al principio de cada transición de la cita: no se puede iniciar,
  cancelar, completar ni reprogramar una cita sin intervenciones.
- **Toda cita nace `programada`.** El estado solo cambia con las operaciones de
  transición, igual que en las pre/post del `.use`.
- **Supervisión unidireccional (Intervencion → Jefe).** Ningún invariante ni operación
  necesita ir del jefe a sus intervenciones, y el Tema 5 recomienda evitar la
  bidireccionalidad cuando no hace falta. `Reparacion` recibe el supervisor en el
  constructor para poder comprobar JefeObligatorioEnReparacionGrave (21) al crearla.
- **`precioUnitarioAplicado` se copia del repuesto** al crear el `DetalleRepuesto`
  (requisito: "el precio aplicado en ese momento") y no cambia después. Si sube el
  precio del repuesto, las facturas antiguas no cambian.
- **Registros estáticos `instancias`.** Son el equivalente a `X.allInstances()` de OCL y
  hacen falta para los invariantes de unicidad (DniUnico, MatriculaUnica, CodigoZonaUnico,
  CodigoReferenciaUnico, NumeroFacturaUnico) y para SingletonClock. En la fase de patrones,
  `Clock` pasa a ser un Singleton y su registro desaparece.
- **Clases asociación reificadas** (`IntervencionMecanico`, `DetalleRepuesto`). Son las
  que mantienen la consistencia: el constructor se añade a los dos extremos y `eliminar()`
  se quita de ambos. En USE una clase asociación admite como máximo un enlace por par;
  en Java hay que comprobarlo a mano, y de ahí los TODO (par).
- **Navegaciones derivadas** (`Mecanico.getIntervenciones()`, `Intervencion.getMecanicos()`,
  `Reparacion.getRepuestos()`). Corresponden a los roles de USE y se calculan recorriendo la
  clase asociación.
- **Atributos derivados como getters**, sin campo: `duracionEstimada`, `costeManoObra`,
  `subtotal`, `bajoMinimos`, `baseImponible`, `importeTotal`, `totalPagado`, `estadoPago`
  y `moroso`. Calculan lo mismo que los `derive` del `.use`.
- **`Reparacion.iniciar()` pasa a `enCurso` antes de descontar el stock.** Así, al
  descontar, sus propios detalles ya no cuentan como stock comprometido, y el assert (28)
  de `consumirStock()` no falla cuando la reparación consume justo el stock que quedaba.
  El resultado final es el mismo que en USE, donde la operación es atómica.

---

## 8. Trazabilidad de IA

Todo el código de `java/andamiaje` está dentro de bloques
`// ++++ COMIENZO/FIN DE BLOQUE DE CÓDIGO GENERADO POR IA ++++`. **Quien rellene asserts en una
clase** cambia las marcas de esa clase a
`// //// COMIENZO DE BLOQUE DE CÓDIGO DE IA MODIFICADO ////` y
`// //// FIN DE BLOQUE DE CÓDIGO DE IA MODIFICADO ////`, que es lo que pide el profesor para
el código de IA adaptado por vosotros.

---

## 9. Qué tiene que reflejar el `.vpp`

- Tipos Java: `int`, `double`, `boolean`, `String`, `List<...>`; getters de colecciones
  que devuelven `Enumeration<...>`.
- Paquete `tallermecanico`.
- Nombres de rol en los extremos de las clases reificadas: `asignaciones`
  (Intervencion/Mecanico → IntervencionMecanico) y `detalles` (Reparacion/Repuesto →
  DetalleRepuesto).
- Navegabilidad: todas bidireccionales salvo SupervisionIntervencion (flecha
  Intervencion → Jefe).
- Atributos derivados marcados con `/` y su getter (sin campo).
- Visibilidad: setters y `addX`/`removeX` `protected` (`#`); constructores, getters y
  operaciones de dominio `public` (`+`).
- Operaciones: `Cita.reprogramar()` (no `programar()`), `Reparacion.iniciar()`
  redefinida, `eliminar()` en las clases reificadas y los constructores tal como están en
  el código (el de `Reparacion` recibe `supervisor`).
- Colores: sin fondo lo hecho por vosotros, verde lo híbrido y azul lo de IA tal cual.
  El azul claro que Visual Paradigm pone por defecto se confunde con "IA".
<!-- ++++ FIN DE BLOQUE DE CÓDIGO GENERADO POR IA ++++ -->
