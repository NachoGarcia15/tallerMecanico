# Plan de Trabajo y Reglas del Equipo: Escenarios `.soil` y Diseño Inicial (`.vpp`)

Este documento organiza el trabajo en paralelo de los 4 miembros del grupo a partir del archivo **`Taller.use`** ya compilado, evitando conflictos en GitHub y cumpliendo los criterios de evaluación de *Modelado y Diseño del Software* (UMA, curso 2026/2027).

---

## 1. Estructura recomendada de carpetas en el repositorio

Para que nadie pise los archivos de otro compañero, cada artefacto debe ir en su carpeta correspondiente con los nombres exactos indicados abajo:

```text
/
├── conceptual/
│   ├── Taller.use
│   ├── Taller.clt
│   └── escenarios/
│       ├── escenario_valido_completo.soil
│       ├── escenario_valido_completo.olt
│       ├── escenario_ciclo_citas.soil
│       ├── escenario_ciclo_citas.olt
│       ├── error_solapamiento_vehiculo.soil
│       ├── error_capacidad_zona.soil
│       ├── error_zona_incompatible.soil
│       ├── error_solapamiento_mecanico.soil
│       ├── error_especialidad_mecanico.soil
│       ├── error_reparacion_grave_sin_jefe.soil
│       ├── error_stock_insuficiente.soil
│       ├── error_factura_cita_no_completada.soil
│       └── error_sobrepago_factura.soil
├── diseno/
│   └── Taller_Diseno_v1.vpp
└── docs/
    └── capturas_use/
        └── (capturas de pantalla de los invariantes violados en USE)
```

---

## 2. Reparto de tareas (4 miembros en paralelo)

| Miembro | Archivos asignados | Descripción detallada de la tarea |
| :--- | :--- | :--- |
| **Miembro 1 (Jose Luis)** | `Taller.clt`<br>`escenario_valido_completo.soil`<br>`escenario_valido_completo.olt` | • Ordenar visualmente el diagrama de clases en USE y guardar `Taller.clt`.<br>• Crear el **escenario válido maestro** instanciando al menos 1 objeto de todas las clases concretas (`Clock`, `Cliente`, `Mecanico`, `Jefe`, `Vehiculo`, `ZonaTrabajo`, `Cita`, `Revision`, `Reparacion`, `Lavado`, `Repuesto`, `Factura`, `Pago`) y las 2 clases asociación (`IntervencionMecanico`, `DetalleRepuesto`).<br>• Comprobar que todos los invariantes dan `true` y verificar el cálculo de los atributos derivados (`moroso = true` y `false`, `duracionEstimada`, `costeManoObra`, `bajoMinimos`, `baseImponible`, `importeTotal`, `totalPagado` y `estadoPago` en sus 3 valores: `pendiente`, `parcial` y `pagada`).<br>• Guardar la disposición visual del diagrama de objetos en `.olt`. |
| **Miembro 2 (Sergio)** | `escenario_ciclo_citas.soil`<br>`escenario_ciclo_citas.olt`<br>`error_solapamiento_vehiculo.soil`<br>`error_capacidad_zona.soil`<br>`error_zona_incompatible.soil`<br>`error_solapamiento_mecanico.soil` | • Crear un escenario válido dinámico usando llamadas `openter` y `opexit` para probar las operaciones de transición: `Cita::iniciar()`, `Reparacion::iniciar()` (comprobando que descuenta `stock` automáticamente), `Cita::completar()`, `Cita::cancelar()` y `Cita::reprogramar()`.<br>• Crear los **4 escenarios negativos de agenda y zonas** (cada uno violando únicamente el invariante indicado) y guardar sus capturas de la ventana *Class invariants* de USE en `docs/capturas_use/`. |
| **Miembro 3 (Nacho)** | `error_especialidad_mecanico.soil`<br>`error_reparacion_grave_sin_jefe.soil`<br>`error_stock_insuficiente.soil`<br>`error_factura_cita_no_completada.soil`<br>`error_sobrepago_factura.soil` | • Crear los **5 escenarios negativos de intervenciones, almacén y facturación**.<br>• *Nota para `error_stock_insuficiente.soil`:* crear una `Reparacion` en estado `pendiente` dentro de una cita activa cuyo `DetalleRepuesto.cantidad` supere `Repuesto.stock` para disparar `StockComprometidoNoSuperaDisponible`.<br>• Guardar las 5 capturas de la ventana *Class invariants* de USE en `docs/capturas_use/`. |
| **Miembro 4 (Raul)** | `Taller_Diseno_v1.vpp` | • Traducir `Taller.use` al **Diagrama de Clases de Diseño inicial (sin patrones aún)** en Visual Paradigm.<br>• **Reificar** las 2 clases asociación (`IntervencionMecanico` y `DetalleRepuesto`) convirtiéndolas en clases normales con asociaciones `1` a `0..*` hacia sus extremos.<br>• Añadir visibilidad (`private` para atributos, `public` para operaciones), navegabilidad, tipos de colección Java (`Set`/`List`), constructores que aseguren las multiplicidades obligatorias (`1` y `1..*`) y getters de consulta (sin campo almacenado) para los atributos `derive:`. |

---

## 3. Reglas técnicas para escribir los ficheros `.soil`

1. **No modificar `Taller.use` sin avisar al grupo:** `Taller.use` es el contrato compartido; cualquier cambio afectaría tanto a los `.soil` como al `.vpp`.
2. **Instanciar siempre `Clock`:** Todo script `.soil` debe empezar creando una única instancia de reloj (`!new Clock('clock')` y `!clock.now := ...`), o fallará `SingletonClock`.
3. **Cumplir las multiplicidades obligatorias (`1` y `1..*`):**
   * Todo `Cliente` debe estar enlazado al menos a 1 `Vehiculo` (`VehiculosCliente`).
   * Todo `Vehiculo` debe tener un `Cliente` propietario (`VehiculosCliente`).
   * Toda `Cita` debe tener un `Vehiculo` (`CitasVehiculo`), una `ZonaTrabajo` (`UsoZona`) y al menos 1 `Intervencion` (`IntervencionesCita`).
   * Todo `Pago` debe pertenecer a una `Factura` (`PagosFactura`).
4. **Aislar cada fallo en los escenarios `error_*.soil`:** En los scripts negativos, construid primero un estado base válido y introducid **un único dato o enlace erróneo**. De este modo, en la captura para la memoria aparecerán todos los invariantes en verde excepto el único invariante que se quiere demostrar en rojo.
5. **Orden de comandos en `.soil`:**
   * Crear objetos: `!new Clase('nombreObj')`
   * Asignar atributos: `!nombreObj.atributo := valor` (enumerados con `#valor`, strings entre comillas simples `'texto'`)
   * Crear enlaces de asociación normal: `!insert (obj1, obj2) into NombreAsociacion`
   * Crear enlaces de clase asociación: `!new NombreClaseAsociacion('nombreEnlace') between (obj1, obj2)`
   * Ejecutar operaciones: `!openter obj operacion(args)` y `!opexit`
   * Validar modelo: `check`

---

## 4. Normativa obligatoria de trazabilidad de IA y entrega

* **En Visual Paradigm (`Taller_Diseno_v1.vpp`):**
  * Elementos creados manualmente por el equipo: **sin color de fondo**.
  * Elementos generados tal cual por IA: **fondo azul**.
  * Elementos generados por IA y modificados/adaptados por el equipo: **fondo verde**.
* **En código (`.soil` y futuro `.java`):**
  * Si un bloque se copia directamente de IA, rodearlo con comentarios de apertura y cierre (`-- ++++ COMIENZO DE BLOQUE DE CÓDIGO GENERADO POR IA ++++` / `-- ++++ FIN DE BLOQUE DE CÓDIGO GENERADO POR IA ++++`).
  * Si un bloque de IA se modifica o adapta, usar (`-- //// COMIENZO DE BLOQUE DE CÓDIGO DE IA MODIFICADO ////` / `-- //// FIN DE BLOQUE DE CÓDIGO DE IA MODIFICADO ////`).
* **Preparación para la entrevista individual:** Todos los integrantes deben revisar los `.soil` y el `.vpp` del resto de compañeros antes de pasar a Java, ya que en la evaluación oral el profesor puede preguntar por cualquier fichero del repositorio.