# tallerMecanico

Trabajo en grupo de **Modelado y Diseño del Software** (UMA, curso 2026/2027): sistema de gestión de un taller mecánico.

## Estructura del repositorio

```text
/
├── conceptual/                     # Modelo conceptual en USE
│   ├── tallerMecanico_v2.use       # Modelo (clases, asociaciones e invariantes OCL)
│   ├── TallerV2layoutbueno.clt     # Disposición del diagrama de clases
│   └── escenarios/                 # Scripts .soil (y sus .olt)
│       ├── escenario_*.soil        # Escenarios válidos
│       └── error_*.soil            # Escenarios negativos (violan un único invariante)
├── diseno/                         # Diagrama de clases de diseño (.vpp)
├── java/
│   └── andamiaje/                  # Código de andamiaje (sin patrones), módulo IntelliJ
│       ├── andamiaje.iml
│       └── src/tallermecanico/     # Clases del modelo de diseño
└── docs/
    ├── plan_de_trabajo_y_reglas_fase_soil_y_diseno.md
    ├── guia_asserts_y_multiplicidades.md   # Qué assert va en cada clase y quién lo hace
    └── capturas_use/               # Capturas de la ventana "Class invariants" de USE
```

## Código Java de andamiaje

Abrid `java/andamiaje` como módulo en IntelliJ (JDK 17 o superior) y ejecutad siempre con la opción de VM `-ea` para que se comprueben los asserts. Qué falta y cómo hacerlo está en [`docs/guia_asserts_y_multiplicidades.md`](docs/guia_asserts_y_multiplicidades.md).

Cada escenario negativo `error_X.soil` tiene su captura con el mismo nombre en `docs/capturas_use/error_X.png`.

## Cómo ejecutar los escenarios en USE

Desde la carpeta `conceptual/`:

```text
use tallerMecanico_v2.use
use> open escenarios/error_sobrepago_factura.soil
use> reset
use> open escenarios/<siguiente_escenario>.soil
```

Hay que hacer `reset` entre un escenario y otro (o **File → Reset** en la interfaz gráfica). Si no, se repiten los nombres de objetos y fallan `SingletonClock`, `DniUnico`, `MatriculaUnica`, etc.

Cada escenario negativo ejecuta `check` dos veces: primero sobre un estado base válido (todo en verde) y después tras introducir un único dato o enlace erróneo (solo el invariante objetivo en rojo).

> Al asignar estados, usad literales cualificados (`EstadoCita::enCurso`, `EstadoIntervencion::pendiente`). `pendiente` y `enCurso` existen en varias enumeraciones y `#enCurso` puede resolverse a la enumeración equivocada (el atributo queda a `null`).

## Escenarios negativos

| Script | Invariante violado | Responsable |
| :--- | :--- | :--- |
| `error_solapamiento_vehiculo.soil` | `Vehiculo::SinSolapamientoCitasVehiculo` | Sergio |
| `error_capacidad_zona.soil` | `ZonaTrabajo::NoSuperarCapacidadZona` | Sergio |
| `error_zona_incompatible.soil` | `Cita::ZonaCompatibleConVehiculo` | Sergio |
| `error_solapamiento_mecanico.soil` | `Mecanico::SinSolapamientoCitasActivasMecanico` | Sergio |
| `error_especialidad_mecanico.soil` | `Mecanico::EspecialidadMecanicoCompatible` | Nacho |
| `error_reparacion_grave_sin_jefe.soil` | `Reparacion::JefeObligatorioEnReparacionGrave` | Nacho |
| `error_stock_insuficiente.soil` | `Repuesto::StockComprometidoNoSuperaDisponible` | Nacho |
| `error_factura_cita_no_completada.soil` | `Cita::FacturaSoloEnCitaCompletada` | Nacho |
| `error_sobrepago_factura.soil` | `Factura::SumaPagosNoSuperaTotal` | Nacho |

El reparto completo de tareas y las reglas del equipo (incluida la trazabilidad del código generado por IA) están en [`docs/plan_de_trabajo_y_reglas_fase_soil_y_diseno.md`](docs/plan_de_trabajo_y_reglas_fase_soil_y_diseno.md).
