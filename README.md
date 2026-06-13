# LogiUADE 2026 — Sistema de Gestión Logística

Trabajo Práctico Obligatorio — Algoritmos y Estructuras de Datos II  
Iteración 2: Optimización de Depósitos y Rutas

---

## Estructura del proyecto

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

La carpeta `definition` contiene las interfaces (TDA) y `implementation` las clases concretas (TF).

---

## Iteración 1 — Gestión de Carga y Despacho

### TDA Paquete

`PaqueteTF` implementa `PaqueteADT<T>`. Cada paquete tiene ID autonumérico, peso, destino y contenido tipado (`ElectronicaTF`, `AlimentosTF`, `FragilesTF`). Un paquete es prioritario si es urgente o pesa más de 50 kg.

### TDA Camión

`CamionTF` implementa `CamionADT<T>` como **pila (LIFO)** usando `ArrayDeque`. El último paquete cargado es el primero en descargarse. `deshacerUltimaCarga()` opera en O(1).

**Justificación:** el comportamiento físico de carga de un camión es LIFO por naturaleza. Una cola (FIFO) implicaría descargar desde el fondo, lo cual no es representable en la realidad del problema.

### TDA Centro de Distribución

`CentroDistribucionTF` implementa `CentroDistribucionADT<T>` con `PriorityQueue`. Los paquetes prioritarios se despachan antes que los estándar. El desempate dentro del mismo nivel de prioridad se resuelve con un número de secuencia de llegada, garantizando FIFO entre iguales.

**Justificación:** una cola simple no permite prioridades. Una lista ordenada requeriría O(n) por inserción. La cola con prioridad inserta en O(log n) y siempre extrae el elemento de mayor prioridad en O(log n).

---

## Iteración 2 — Optimización de Depósitos y Rutas

### A. Red de Depósitos — ABB manual

`RedDepositosTF` implementa `RedDepositosADT` como un **Árbol Binario de Búsqueda implementado desde cero**. La clase interna `NodoABB` contiene referencias a hijo izquierdo y derecho; no se utiliza ninguna colección de Java para la estructura del árbol.

#### Nodo del árbol (`DepositoTF`)

| Campo | Tipo |
|-------|------|
| `id` | `int` — clave de ordenamiento |
| `nombre` | `String` |
| `visitado` | `boolean` |
| `fechaUltimaAuditoria` | `LocalDateTime` |

#### Complejidades

| Operación | Complejidad |
|-----------|-------------|
| `insertar` | O(log n) promedio — O(n) peor caso |
| `buscar` | O(log n) promedio — O(n) peor caso |
| `auditoria` | O(n) |
| `depositosPorNivel` | O(n) |

#### Justificación del ABB

El ID numérico es la clave natural de ordenamiento entre depósitos. El ABB aprovecha esa propiedad para reducir la búsqueda a O(log n) promedio descartando la mitad del árbol en cada paso. Una lista enlazada requeriría O(n) en búsqueda siempre, sin importar el orden de los datos.

Con el archivo `depositos.json` incluido, la inserción en orden 50 → 20 → 80 → 10 → 90 produce:

```
         50
        /  \
      20    80
      /       \
    10         90
```

#### Justificación del recorrido post-orden para la auditoría

Los tres recorridos del ABB tienen usos distintos:

| Recorrido | Orden de visita | Uso típico |
|-----------|-----------------|------------|
| In-orden | izquierdo → nodo → derecho | Listar nodos ordenados por clave |
| Pre-orden | nodo → izquierdo → derecho | Copiar o serializar el árbol |
| **Post-orden** | izquierdo → derecho → **nodo** | Procesar hijos antes que el padre |

La auditoría utiliza post-orden porque los depósitos más periféricos (hojas) deben procesarse antes que los nodos de mayor jerarquía. Con el árbol del ejemplo, el orden de auditoría es: 10 → 20 → 90 → 80 → 50.

---

### B. Hoja de Ruta — Grafo no dirigido

`HojaRutaTF` implementa `HojaRutaADT` como un **grafo no dirigido con lista de adyacencia implementada manualmente**. Cada vértice es un `NodoVertice` con una lista enlazada de `NodoAdyacencia`. No se utiliza `HashMap` ni ninguna colección de Java para la estructura del grafo.

#### Representación interna

```
Vértice 50  →  [20] → [80] → null
Vértice 20  →  [10] → [50] → null
Vértice 80  →  [90] → [50] → null
Vértice 10  →  [20] → null
Vértice 90  →  [80] → null
```

#### Complejidades

| Operación | Complejidad |
|-----------|-------------|
| `agregarDeposito` | O(n) |
| `agregarConexion` | O(n) |
| `caminoMinimo` | O(V + E) |
| `distanciaMinima` | O(V + E) |
| `existeRuta` | O(V + E) |

#### Justificación de lista de adyacencia vs matriz

Una matriz de adyacencia ocupa O(V²) de espacio independientemente de la cantidad de conexiones. Para una red dispersa —donde cada depósito tiene pocas conexiones respecto al total— la mayor parte de la matriz quedaría en cero. La lista de adyacencia ocupa O(V + E) y en el BFS recorre solo los vecinos reales de cada vértice.

#### Justificación de BFS vs Dijkstra

El JSON modela conexiones sin peso: ir de un depósito a otro siempre cuesta un salto, sin distinción de distancia. BFS garantiza el camino de **menor número de saltos** en grafos no ponderados y tiene complejidad O(V + E). Dijkstra es necesario solo cuando las aristas tienen pesos distintos, lo cual no aplica en este modelo.

#### BFS — ejemplo paso a paso (origen: 50, destino: 10)

```
Cola: [50]          visitados: {50}         predecesores: {50: -}

Proceso 50 → vecinos: 20, 80
Cola: [20, 80]      visitados: {50,20,80}   predecesores: {20: 50, 80: 50}

Proceso 20 → vecinos: 50 (visitado), 10
Cola: [80, 10]      visitados: {50,20,80,10} predecesores: {10: 20}
10 == destino → stop

Reconstrucción: 10 ← 20 ← 50
Camino: [50, 20, 10]  —  2 saltos
```

---

### Persistencia — `depositos.json`

El programa carga `depositos.json` al iniciar. Formato:

```json
{
  "depositos": [
    {
      "id": 50,
      "nombre": "Hub Central Buenos Aires",
      "auditado": true,
      "fechaUltimaAuditoria": "2026-06-01T10:00:00",
      "conexiones": [20, 80]
    }
  ]
}
```

`CargadorDepositosTF` parsea el archivo sin librerías externas. Realiza dos pasadas: la primera inserta los depósitos en el ABB y los registra como vértices del grafo; la segunda agrega las conexiones (requiere que todos los vértices existan previamente).

---

## Ejecución

Desde la raíz del proyecto:

```bash
find src -name "*.java" > sources.txt
javac -d out @sources.txt
java -cp out structure.Main
```

O ejecutar `structure.Main` directamente desde el IDE con el working directory apuntando a la raíz del proyecto (necesario para que encuentre `depositos.json`).

**Requisito:** Java 14 o superior.

---

## Menú

```
-- Iteración 1 --
1) Ingresar paquete al centro
2) Procesar siguiente del centro (prioridad + FIFO)
3) Cargar al camión el último paquete procesado
4) Descargar del camión (LIFO)
5) Deshacer última carga del camión
6) Ver estado
-- Iteración 2 --
7) Gestionar red de depósitos (ABB)
8) Calcular ruta mínima entre dos depósitos
0) Salir
```

### Opción 7 — Red de depósitos

| Tecla | Acción |
|-------|--------|
| `a` | Agregar depósito manualmente |
| `b` | Buscar por ID |
| `c` | Auditoría post-orden (marca los no auditados en 30 días) |
| `d` | Depósitos por nivel N |
| `v` | Volver |

Salida de auditoría con el JSON incluido (fecha: junio 2026):

```
--- Auditoría (post-orden) ---
  Marcado para auditar: Deposito{id=10, nombre='Deposito Mendoza', ultimaAuditoria=2026-03-15T11:00}
  Marcado para auditar: Deposito{id=20, nombre='Deposito Cordoba', ultimaAuditoria=2026-04-01T09:00}
--- Fin auditoría ---
```

Mendoza (marzo) y Córdoba (abril) superan los 30 días → se marcan. El resto no.

Salida de nivel 1:

```
Depósitos en nivel 1:
  Deposito{id=20, nombre='Deposito Cordoba', ...}
  Deposito{id=80, nombre='Deposito Rosario', ...}
```

### Opción 8 — Ruta mínima

```
ID depósito origen: 50
ID depósito destino: 10
Camino mínimo (2 salto/s): [50, 20, 10]
```
