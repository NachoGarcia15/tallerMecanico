# Rodaje · Gestión de taller mecánico

Aplicación de escritorio (Java Swing, sin librerías externas) construida sobre el modelo de dominio del
proyecto (`java/andamiaje/src/tallermecanico`), **que no se modifica**: la aplicación trabaja sobre una copia
idéntica en `app/src/tallermecanico/` y solo añade a ese paquete la clase `PuenteDominio`.

## Abrir la aplicación

- Doble clic en **`Abrir Rodaje.bat`**: abre `Rodaje\Rodaje.exe`. Si aún no existe,
  compila primero la aplicación (hace falta un JDK 21 o superior) y después la abre.
- También se puede abrir directamente `Rodaje\Rodaje.exe` (lleva su propio Java, no necesita
  tener Java instalado).

La primera vez se carga un **taller de demostración** (hoy es el día 40 del taller: sábado 12 de diciembre de
2026). Los datos se guardan solos en `%USERPROFILE%\.taller-mecanico\diario.txt`; desde *Ajustes* se puede
restablecer la demostración o empezar con el taller vacío.

## Compilar

```
compilar.bat
```

Compila `src/` con `javac --release 21`, genera `build\jar\Rodaje.jar`, el icono y, con `jpackage`,
la carpeta `Rodaje\` con el `.exe`. Busca el JDK en `C:\Program Files\Java\jdk-2*`, `JAVA_HOME` o el
`PATH`. La aplicación se ejecuta con las aserciones activadas (`-ea`), como exige el modelo.

## Estructura

| Carpeta | Contenido |
|---|---|
| `src/tallermecanico/` | Copia sin cambios del modelo de dominio + `PuenteDominio` (acceso a los registros internos). |
| `src/taller/modelo/` | Servicio de aplicación: validación de reglas con mensajes claros, diario (guardado automático y reconstrucción), consultas, fechas y datos de demostración. |
| `src/taller/ui/` | Kit visual propio (tema claro/oscuro, animaciones, botones, campos, tablas, diálogos, avisos, gráficos, agenda) y la ventana. |
| `src/taller/ui/vistas/` | Pantallas: inicio, agenda, citas, clientes, personal, zonas, almacén, facturación, informes, actividad y ajustes, con sus fichas y diálogos. |
| `src/taller/ui/documento/` | Factura en papel: la misma maqueta se dibuja en pantalla, en la impresora y en PDF. |
| `pruebas/` | Pruebas del modelo (`PruebasModelo`), de la interfaz (`PruebasUI`), capturas de todas las pantallas y generación de PDF. |
| `herramientas/` | Generador del icono `.ico`. |

## Requisitos implementados

| | Requisito | Dónde |
|---|---|---|
| RF01 | Panel de inicio | *Inicio*: indicadores, vehículos en el taller, próximas citas y avisos. |
| RF02 | Reloj del taller | Barra superior: día actual y avanzar 1, 7 o N días. |
| RF03 | Fechas reales / «Día N» | *Ajustes › Calendario* (fecha del día 0 configurable). |
| RF04 | Guardado automático | Cada operación se guarda al momento y se reconstruye al abrir. |
| RF05 | Demostración y restablecer | *Ajustes › Datos*. |
| RF06 | Búsqueda global | `Ctrl+K` o el buscador de la barra superior. |
| RF07 | Tema claro/oscuro | Interruptor de la barra lateral o *Ajustes* (transición animada). |
| RF08 | Validación amigable | Los diálogos explican el error (con la regla del modelo) sin cerrarse. |
| RF09 | Registro de actividad | *Actividad*: operaciones por día, con búsqueda y filtros. |
| RF10–RF16 | Clientes y vehículos | *Clientes*: alta con primer vehículo, morosos, ficha (facturas pendientes con el Iterador), editar contacto, añadir vehículos, ficha del vehículo y kilómetros. |
| RF17–RF21 | Personal | *Personal*: alta de mecánicos y jefes, filtros, fichas, edición y bandeja de alertas del jefe (Observer). |
| RF22–RF24 | Zonas de trabajo | *Zonas de trabajo*: alta, ocupación de hoy y capacidad. |
| RF25–RF30 | Citas | Asistente de nueva cita en 3 pasos, agenda por zonas, listado por estado, línea de estados animada, detalle y búsqueda de huecos. |
| RF31–RF39 | Intervenciones | En el detalle de la cita: revisión, reparación (grave exige jefe), revisión de origen, lavado con extras (Decorator, precio en vivo), mecánicos, iniciar/finalizar y repuestos. |
| RF40–RF45 | Almacén | *Almacén*: alta, inventario, reponer, precio y mínimo, jefes suscritos y aviso emergente al bajar de mínimos. |
| RF46–RF51 | Facturación | Emitir (IVA editable), listado, pagos, detalle con pagos, imprimir y guardar PDF, morosos y vencidas. |
| RF52–RF53 | Informes y exportación | *Informes* con gráficos animados; exportar CSV en citas, clientes, personal, almacén, facturas e informes. |

## Identidad y tamaño

- **La nave**: *Inicio* dibuja el taller de hoy, con una plaza por hueco de cada zona. Los vehículos en reparación están
  en el elevador con la luz encendida, los que entran hoy aparecen en contorno y las plazas libres sirven para dar una
  cita. En la ficha de la cita, el estado es una carretera que recorre el propio vehículo.
- **Rodaje**: el logotipo es la silueta de un coupé en marcha; al abrir la aplicación, una animación traza el coche,
  hace girar sus ruedas y lo lleva a su sitio en la barra lateral (un clic o una tecla la adelantan).
- **Color**: verde de competición sobre grises de hormigón y aluminio, en claro y en oscuro. El ocre y el rojo se reservan
  para los avisos.
- **Letra**: Bahnschrift (la DIN de las señales de tráfico, incluida en Windows) en títulos y cifras, Segoe UI en el
  texto. Las matrículas se dibujan como placas.
- **Zoom**: *Ajustes › Apariencia › Tamaño de la interfaz*, o `Ctrl +` / `Ctrl −` (`Ctrl 0` vuelve al 100 %).
  La aplicación se reabre al momento en la misma sección para aplicarlo con nitidez.

## Atajos

`Ctrl+K` buscar · `Ctrl +`/`Ctrl −` zoom · `Alt+←` volver · `Esc` cerrar · `Intro` confirmar
