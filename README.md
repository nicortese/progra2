# LogiUADE 2026 — Sistema de Gestión Logística

Programa de consola en Java que implementa un sistema logístico completo en dos iteraciones. Incluye gestión de paquetes con centro de distribución y camión (Iteración 1), y una red de depósitos con rutas óptimas (Iteración 2).

---

## Estructura del proyecto

Los fuentes viven bajo `src/structure/`. La convención del TP es **`definition`** para los **TDA** (interfaces) e **`implementation`** para las **TF** (implementaciones concretas).

```
src/structure/
├── Main.java
├── definition/
│   ├── ContenidoPaqueteADT.java
│   ├── PaqueteADT.java
│   ├── CamionADT.java
│   ├── CentroDistribucionADT.java
│   ├── DepositoADT.java
│   ├── RedDepositosADT.java
│   └── HojaRutaADT.java
└── implementation/
    ├── ElectronicaTF.java
    ├── AlimentosTF.java
    ├── FragilesTF.java
    ├── PaqueteTF.java
    ├── CamionTF.java
    ├── CentroDistribucionTF.java
    ├── DepositoTF.java
    ├── RedDepositosTF.java
    ├── HojaRutaTF.java
    └── CargadorDepositosTF.java
```

---

## Iteración 1 — Gestión de Carga y Despacho

### TDA Paquete (`PaqueteADT` / `PaqueteTF`)

Paquete genérico con ID autonumérico, peso, destino y tipo de contenido (`ElectronicaTF`, `AlimentosTF`, `FragilesTF`). Un paquete es prioritario si está marcado como **urgente** o su peso supera los **50 kg**.

### TDA Camión (`CamionADT` / `CamionTF`)

Implementado como **pila (LIFO)** con `ArrayDeque`. El último paquete en subir es el primero en bajar. Soporta `deshacerUltimaCarga()` en O(1) para corregir errores de destino.

### TDA Centro de Distribución (`CentroDistribucionADT` / `CentroDistribucionTF`)

**Cola con prioridad** implementada con `PriorityQueue`. Los paquetes prioritarios salen antes que los estándar; dentro del mismo nivel se respeta el **orden de llegada (FIFO)** mediante un número de secuencia interno.

---

## Iteración 2 — Optimización de Depósitos y Rutas

### A. Red de Depósitos — ABB manual (`RedDepositosADT` / `RedDepositosTF`)

La empresa organiza sus depósitos regionales jerárquicamente por **ID numérico**. La estructura que los contiene es un **Árbol Binario de Búsqueda (ABB) implementado desde cero**, sin usar ninguna colección de Java para el árbol en sí.

#### Nodo del árbol

Cada nodo contiene un `DepositoTF` con:

| Campo | Tipo | Descripción |
|-------|------|-------------|
| `id` | `int` | Clave de ordenamiento del ABB |
| `nombre` | `String` | Nombre del depósito regional |
| `visitado` | `boolean` | Si fue marcado en la última auditoría |
| `fechaUltimaAuditoria` | `LocalDateTime` | Fecha y hora de la última auditoría |

#### Operaciones principales

| Operación | Complejidad | Descripción |
|-----------|-------------|-------------|
| `insertar(deposito)` | O(log n) prom. / O(n) peor | Inserta en el ABB según ID |
| `buscar(id)` | O(log n) prom. / O(n) peor | Búsqueda por ID |
| `auditoria()` | O(n) | Recorre en **post-orden** y marca como `visitado` los depósitos sin auditar en los últimos 30 días |
| `depositosPorNivel(n)` | O(n) | Devuelve todos los depósitos del nivel N (raíz = nivel 0) |

#### Por qué ABB y no otra estructura

El ID numérico de los depósitos es la clave natural de ordenamiento. El ABB permite búsquedas en O(log n) promedio, mientras que una lista enlazada sería O(n) siempre. La auditoría requiere visitar todos los nodos exactamente una vez, lo que se logra de forma directa con el recorrido post-orden recursivo.

#### Por qué post-orden para la auditoría

Post-orden (izquierdo → derecho → raíz) garantiza que los nodos hoja se auditen antes que sus padres. Esto es coherente con la semántica del negocio: se inspeccionan primero los depósitos más periféricos antes de reportar hacia los nodos de mayor jerarquía.

---

### B. Hoja de Ruta — Grafo no dirigido (`HojaRutaADT` / `HojaRutaTF`)

Los depósitos están conectados por rutas. La red se modela como un **grafo no dirigido** implementado con **lista de adyacencia manual** (nodos enlazados, sin `HashMap` ni colecciones de Java para la estructura del grafo).

#### Estructura interna

- `NodoVertice`: representa cada depósito. Contiene su `id` y un puntero al primer `NodoAdyacencia`.
- `NodoAdyacencia`: lista enlazada de vecinos para cada vértice.

#### Operaciones principales

| Operación | Complejidad | Descripción |
|-----------|-------------|-------------|
| `agregarDeposito(id)` | O(n) | Registra un vértice |
| `agregarConexion(a, b)` | O(n) | Arista bidireccional |
| `caminoMinimo(origen, destino)` | O(V + E) | BFS; devuelve la lista de IDs del camino |
| `distanciaMinima(origen, destino)` | O(V + E) | Número de saltos del camino mínimo |
| `existeRuta(origen, destino)` | O(V + E) | Si hay al menos un camino |

#### Por qué lista de adyacencia y no matriz

La red de depósitos es **dispersa**: cada depósito tiene pocas conexiones respecto al total. Una matriz de adyacencia desperdiciaría O(V²) de memoria y haría costosa la iteración de vecinos. La lista de adyacencia usa O(V + E) de espacio y recorre solo los vecinos reales en cada paso del BFS.

#### Por qué BFS para la distancia mínima

BFS garantiza encontrar el camino con **menor número de saltos** en grafos no ponderados. Dijkstra sería necesario solo si las rutas tuvieran pesos (km distintos por tramo); como el JSON modela conexiones sin peso, BFS es la elección correcta y más eficiente.

---

### Persistencia — `depositos.json`

Al iniciar, el programa carga automáticamente `depositos.json` desde la raíz del proyecto. El archivo sigue este formato:

```json
{
  "depositos": [
    {
      "id": 50,
      "nombre": "Hub Central Buenos Aires",
      "auditado": true,
      "fechaUltimaAuditoria": "2026-06-01T10:00:00",
      "conexiones": [20, 80]
    },
    {
      "id": 20,
      "nombre": "Deposito Cordoba",
      "auditado": false,
      "fechaUltimaAuditoria": "2026-04-01T09:00:00",
      "conexiones": [50, 10]
    }
  ]
}
```

El parser (`CargadorDepositosTF`) no usa librerías externas: procesa el texto carácter a carácter para extraer cada objeto del array.

---

## Cómo ejecutar

1. Abrí el proyecto en tu IDE y marcá `src` como carpeta raíz de código fuente.
2. Ejecutá la clase `structure.Main` **desde la raíz del proyecto** (para que encuentre `depositos.json`).

Desde terminal, parado en la raíz del proyecto:

```bash
find src -name "*.java" > sources.txt
javac -d out @sources.txt
java -cp out structure.Main
```

**Requisito:** Java **14 o superior** (se usa `switch` con `->`).

---

## Menú principal

```
-- Iteración 1 --
1) Ingresar paquete al centro
2) Procesar siguiente del centro (prioridad + FIFO)
3) Cargar al camión el último paquete procesado
4) Descargar del camión (LIFO)
5) Deshacer última carga del camión
6) Ver estado (centro y camión)
-- Iteración 2 --
7) Gestionar red de depósitos (ABB)
8) Calcular ruta mínima entre dos depósitos
0) Salir
```

---

## Opción 7 — Gestionar red de depósitos (ABB)

Abre un submenú con cuatro acciones:

| Tecla | Acción |
|-------|--------|
| `a` | Agregar un depósito manualmente (ID + nombre + estado de auditoría) |
| `b` | Buscar un depósito por su ID numérico |
| `c` | Ejecutar la **auditoría** (post-orden, marca pendientes de los últimos 30 días) |
| `d` | Ver qué depósitos están en el **nivel N** del árbol |
| `v` | Volver al menú principal |

### Ejemplo de auditoría

Con el `depositos.json` incluido (fecha actual: junio 2026):

```
--- Auditoría (post-orden) ---
  Marcado para auditar: Deposito{id=10, nombre='Deposito Mendoza', ...ultimaAuditoria=2026-03-15}
  Marcado para auditar: Deposito{id=20, nombre='Deposito Cordoba', ...ultimaAuditoria=2026-04-01}
--- Fin auditoría ---
```

Mendoza y Córdoba fueron auditados hace más de 30 días → se marcan. Rosario, Mar del Plata y Hub Central no → no se tocan.

### Ejemplo de reporte por nivel

```
Nivel (0 = raíz): 1
Depósitos en nivel 1:
  Deposito{id=20, nombre='Deposito Cordoba', ...}
  Deposito{id=80, nombre='Deposito Rosario', ...}
```

---

## Opción 8 — Calcular ruta mínima entre dos depósitos

Pedís ID de origen e ID de destino. El sistema usa BFS para calcular el camino con menor cantidad de saltos.

### Ejemplo

```
ID depósito origen: 50
ID depósito destino: 10
Camino mínimo (2 salto/s): [50, 20, 10]
```

Hub Central → Córdoba → Mendoza: 2 saltos.

Si no hay ruta entre los dos depósitos, el sistema lo indica.

---

## Flujo típico — Iteración 2

1. Al arrancar, el programa carga los depósitos del JSON automáticamente.
2. **7 → c** para ejecutar la auditoría y ver qué depósitos necesitan revisión.
3. **7 → d** para coordinar inspecciones por nivel regional.
4. **7 → a** para agregar nuevos depósitos manualmente.
5. **8** para planificar el recorrido más corto entre dos puntos de la red.
