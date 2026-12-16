# Xaero's Minimap & World Map Structure Marker

Addon no oficial para **Minecraft 1.20.1 (Forge 47)**. Requiere Xaero's Minimap y es compatible con Xaero's World Map:
al entrar en una estructura de la lista, aparece automáticamente un waypoint en su centro.

- Waypoint en el **centro** de la estructura, con el nombre que elijas.
- Tipo de waypoint propio: solo una **estrella del Nether**, sin el recuadro de color, separado de tus waypoints.
- **No se puede editar ni borrar.** Sí se puede ocultar (*Disable*).
- Por defecto solo se ve en el **World Map** y en la lista de waypoints: ni en el minimapa ni flotando
  en el mundo (configurable con `showOnMinimap` y `showInWorld`).
- **Whitelist** en el servidor, con nombres personalizados.
- Los descubrimientos se guardan en el servidor y se **comparten** con todos (se puede desactivar).

## Requisitos

| | Servidor | Cliente |
|---|---|---|
| Minecraft 1.20.1 + Forge 47 | sí | sí |
| Este mod | sí | sí |
| Xaero's Minimap 26.6.0+ | no hace falta | **sí** |
| Xaero's World Map 1.47.0+ | no hace falta | opcional |

Un jugador sin el mod puede entrar al servidor, pero no verá los waypoints de estructuras.

La versión para Minecraft 26.3 se conserva en la rama `mc-26.3`.

## Instalación

Copia `xaeros-minimap-worldmap-structure-marker-forge-1.20.1-1.2.0.jar` en la carpeta `mods/` del servidor y de cada cliente.

En un mundo de un jugador funciona igual: la configuración es la de tu propia carpeta del juego.

## Configuración (servidor)

El archivo `config/xaerocomplement-server.toml` se crea al arrancar por primera vez.
Los cambios se aplican **sin reiniciar** si el editor modifica el archivo. Si tu editor, panel o SFTP lo
*reemplaza* por otro, Forge 1.20.1 no lo detecta: reinicia el servidor.

```toml
structures = [
    "minecraft:village_plains=Aldea de la llanura",
    "minecraft:ancient_city=Ciudad Antigua",
    "minecraft:fortress=Fortaleza del Nether",
    "minecraft:stronghold",
]
shareDiscoveries = true
checkIntervalTicks = 20
showInWorld = false
showOnMinimap = false
```

| Clave | Qué hace |
|---|---|
| `structures` | `"namespace:ruta"` o `"namespace:ruta=Nombre"`. Sin nombre, se deduce de la ID (`minecraft:ancient_city` → *Ancient City*). |
| `shareDiscoveries` | `true`: todos ven todo lo descubierto, estuvieran conectados o no. `false`: cada jugador ve solo lo suyo. |
| `checkIntervalTicks` | Cada cuánto se comprueba la posición de los jugadores (20 = 1 segundo). |
| `showInWorld` | `false` (por defecto): los waypoints de estructuras no salen flotando en el mundo. `true`: sí. Vale para todos los jugadores. |
| `showOnMinimap` | `false` (por defecto): los waypoints de estructuras no salen en el minimapa, solo en el World Map y la lista. `true`: también en el minimapa. Vale para todos los jugadores. |

"En el mundo" es el marcador que flota en tu pantalla mientras juegas, **no** el World Map.
`showInWorld` solo afecta a ese marcador y `showOnMinimap` solo al minimapa: en el World Map y la
lista de waypoints la estrella sale siempre, y tus propios waypoints no cambian.

Para editar la configuración: abre el archivo en el servidor, cambia lo que quieras y guarda.

Las variantes son estructuras distintas: para todas las aldeas hay que listar `village_plains`,
`village_desert`, `village_savanna`, `village_snowy` y `village_taiga`.

### Estructuras de otros mods y datapacks

Funcionan igual que las de Minecraft; solo cambia el namespace:

```toml
structures = [
    "otromod:ruinas/piramide_rara=Pirámide perdida",
    "otromod:torre",
]
```

(Son IDs de ejemplo: usa las de tus mods.)

- Para conocer las IDs, escribe `/locate structure ` y usa el autocompletado.
- Las IDs que no existan se avisan en el log del servidor.
- Sin nombre personalizado, se deduce de toda la ruta: `ruinas/piramide_rara` → *Ruinas Piramide Rara*.
- No hay comodines (`otromod:*`) ni etiquetas (`#...`): cada estructura se lista por separado.
- Solo cuenta lo que el mod registra como estructura, es decir, lo que aparece en `/locate structure`.
  Las construcciones generadas de otra forma no se detectan.

## Comportamiento

- Cuenta como "entrar" estar dentro de una de las **piezas** de la estructura, no solo dentro de su
  contorno general. Los jugadores en modo espectador no descubren nada.
- El "centro" es el centro de la caja que envuelve toda la estructura, también en altura.
- Los nombres no se guardan con el descubrimiento: si renombras una estructura, cambian los
  waypoints ya existentes.
- Quitar una estructura de la lista oculta sus waypoints sin borrar los datos; al volver a añadirla,
  reaparecen.
- `shareDiscoveries` se puede cambiar en cualquier momento: el servidor recuerda quién descubrió cada una.
- Los datos se guardan en `<mundo>/data/xaerocomplement_discoveries.dat`.

## Limitaciones conocidas

- La versión 1.20.1 se ha probado en un mundo de un jugador. El servidor dedicado y el reparto entre
  varios jugadores aún no se han probado en esta versión.
- Un waypoint ocultado con *Disable* vuelve a mostrarse al reconectarte.
- En la lista de waypoints de Xaero, el grupo aparece con el nombre técnico `xaerocomplement:structures`.
- Mientras un waypoint de estructura está seleccionado en esa lista, *Add/Edit* queda desactivado
  (deselecciónalo para añadir uno nuevo).
- Si compartes en el chat un waypoint de estructura, quien lo añada recibe un waypoint normal, con recuadro.
- El icono usa el carácter privado `U+E9A0` de la fuente por defecto; un paquete de recursos u otro mod
  que use ese mismo código lo sustituiría.
- La integración depende de clases internas de Xaero. Si una actualización las cambia, el mod registra
  el error en el log y se desactiva en lugar de cerrar el juego.

## Compilar

Los jars de Xaero son *All Rights Reserved* y **no están en este repositorio**. Cópialos en `libs/`:

```
libs/xaerominimap-forge-1.20.1-26.6.0.jar
libs/xaeroworldmap-forge-1.20.1-1.47.0.jar
```

```sh
./gradlew build
```

Hace falta Java 17. El jar para jugar queda en `build/libs/`; el de `build/devlibs/` usa nombres de
desarrollo y no funciona en el juego.

## Estructura del código

| Paquete | Contenido |
|---|---|
| `server` | Config, detección de estructuras, persistencia y visibilidad |
| `network` | El único paquete de red, servidor → cliente |
| `client` | Espejo de los marcadores en los waypoints de terceros de Xaero |
| `mixin` | Desactiva "editar" y "borrar" y quita el recuadro de color de nuestros waypoints |
