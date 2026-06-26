# Logística: centro de distribución, camión y red de depósitos

Programa de consola en Java que simula:

- **Iteración 1:** ingreso de paquetes al centro de distribución (prioridad + FIFO), carga en camión (LIFO) y persistencia desde `inventario.json`.
- **Iteración 2:** red jerárquica de depósitos (ABB), auditoría post-orden, reporte por niveles y rutas entre depósitos (grafo + distancia mínima en km).

---

## Estructura del código

Los fuentes viven bajo `src/structure/`. La convención del TP es **`definition`** para los **TDA** (interfaces / contratos), **`implementation`** para las **TF** (implementaciones concretas) y **`persistence`** para la carga desde archivo.

```
src/structure/
├── Main.java                    ← entrada: menú de consola
├── definition/                  ← interfaces (qué debe cumplir cada TDA)
│   ├── ContenidoPaqueteADT.java
│   ├── PaqueteADT.java
│   ├── CamionADT.java
│   ├── CentroDistribucionADT.java
│   ├── ArbolDepositosADT.java
│   └── GrafoRutasADT.java
├── implementation/              ← clases que implementan esos contratos
│   ├── ElectronicaTF.java
│   ├── AlimentosTF.java
│   ├── FragilesTF.java
│   ├── PaqueteTF.java
│   ├── CamionTF.java
│   ├── CentroDistribucionTF.java
│   ├── ArbolDepositosTF.java
│   └── GrafoRutasTF.java
└── persistence/
    └── InventarioLoader.java
```

En la raíz del proyecto también está **`inventario.json`** (paquetes iniciales de la iteración 1).

### Carpeta `definition` (interfaces)

| Archivo | Rol |
|--------|-----|
| **ContenidoPaqueteADT** | Marca común (“tipo de carga”) para lo que va **dentro** de un paquete. |
| **`PaqueteADT<T>`** | Contrato de un **paquete**: ID, peso, destino, contenido, urgencia y prioridad en el centro. |
| **`CamionADT<T>`** | Contrato del **camión como pila (LIFO)**: cargar, descargar tope, deshacer última carga, consultas. |
| **`CentroDistribucionADT<T>`** | Contrato del **centro**: ingresar paquetes, retirar el siguiente a procesar (prioridad + FIFO), consultas. |
| **`ArbolDepositosADT`** | Contrato del **ABB de depósitos**: agregar por ID, auditar (post-orden), imprimir depósitos por nivel. |
| **`GrafoRutasADT`** | Contrato del **grafo de rutas**: agregar ruta con distancia y calcular distancia mínima en km. |

### Carpeta `implementation` (clases concretas)

| Archivo | Rol |
|--------|-----|
| **ElectronicaTF** | Contenido tipo electrónica: descripción y valor asegurado. |
| **AlimentosTF** | Contenido tipo alimentos: nombre del producto y si requiere frío. |
| **FragilesTF** | Contenido tipo frágiles: descripción y nivel de cuidado. |
| **`PaqueteTF<T>`** | Implementación de **PaqueteADT**: ID autonumérico, validaciones y prioridad (> 50 kg o urgente). |
| **`CamionTF<T>`** | Implementación de **CamionADT** con **pila** (`ArrayDeque`). |
| **`CentroDistribucionTF<T>`** | Implementación de **CentroDistribucionADT** con `PriorityQueue` + FIFO. |
| **`ArbolDepositosTF`** | ABB implementado **desde cero**. Cada nodo tiene ID, `visitado`, `fechaUltimaAuditoria` e hijos izq/der. |
| **`GrafoRutasTF`** | Grafo con **lista de adyacencia**; distancia mínima con **Dijkstra**. |

### `Main.java`

No es TDA ni TF: crea centro, camión, árbol y grafo; carga datos iniciales; arma el menú y delega en las TF.

---

## Cómo ejecutar

1. Abrí el proyecto en tu IDE.
2. Marcá la carpeta **`src`** como carpeta raíz de código fuente si el IDE no la detecta sola.
3. Ejecutá **`structure.Main`** desde la **raíz del proyecto** (donde está `inventario.json`).

**Requisito:** Java **14 o superior** (se usa `switch` con `->`).

Desde la terminal:

```bash
find src -name "*.java" > sources.txt
javac -d out @sources.txt
java -cp out structure.Main
```

---

## Carga al iniciar

Al arrancar, el programa:

1. **Inventario (iteración 1):** lee `inventario.json` e ingresa los paquetes al centro. Si el archivo no existe, avisa y podés cargar manualmente con la opción **1**.
2. **Red logística de ejemplo (iteración 2):** carga un árbol y un grafo de demostración en memoria (no usa JSON).

### Árbol de depósitos cargado

```
        500
       /   \
     200    800
       \   /
       350 650
```

| ID | Última auditoría (aprox.) |
|----|---------------------------|
| 500 | hace 40 días |
| 200 | hace 5 días |
| 800 | hace 60 días |
| 350 | hace 35 días |
| 650 | hace 10 días |

### Rutas cargadas (km)

| Origen | Destino | Distancia |
|--------|---------|-----------|
| 500 | 200 | 120 |
| 200 | 350 | 45 |
| 500 | 800 | 200 |
| 800 | 650 | 90 |

---

## Menú principal

Tras el título, verás `Opción:`. Ingresá **un número** y pulsá Enter.

| Opción | Nombre | Qué hace |
|--------|--------|----------|
| **1** | Ingresar paquete al centro | Carga manual de un paquete nuevo. |
| **2** | Procesar siguiente del centro | Saca el próximo según **prioridad + FIFO**; queda listo para el camión. |
| **3** | Cargar al camión | Sube al camión el paquete procesado con la opción **2**. |
| **4** | Descargar del camión | Baja el paquete del **tope** (LIFO). |
| **5** | Deshacer última carga | Quita la última carga del camión (O(1)). |
| **6** | Ver estado | Resumen del centro y del camión. |
| **7** | Auditar depósitos | Recorrido **post-orden** del ABB; marca `visitado` si la auditoría fue hace **más de 30 días**. |
| **8** | Reporte por nivel | Imprime los IDs de depósitos del **nivel N** (raíz = nivel **0**). |
| **9** | Distancia mínima | Calcula la distancia mínima en **km** entre dos depósitos (Dijkstra). |
| **0** | Salir | Termina el programa (muestra `Fin.`). |

Si escribís algo que no es un número entero en `Opción:`, verás: *Ingresá un número de opción.*

---

## Iteración 1 — Paquetes, centro y camión

### Opción 1 — Ingresar paquete al centro

El programa pregunta en este orden:

1. **Peso (kg):** mayor que 0 (ej. `12` o `2.5`). Usá **punto** para decimales.
2. **Destino:** texto libre, no vacío.
3. **¿Urgente? (s/n):** `s`, `si`, `sí`, `y` o `yes` = sí.
4. **Tipo de contenido** — elegí **1**, **2** o **3**:

   **1) Electrónica** — descripción + valor asegurado.  
   **2) Alimentos** — nombre del producto + ¿requiere frío?  
   **3) Frágiles** — descripción + nivel de cuidado (entero).

**Prioridad en el centro:** urgentes o **peso > 50 kg** primero; entre iguales, **FIFO**.

### Opciones 2 y 3 — Centro → camión

- **2:** retira el siguiente del centro y lo deja **listo para cargar**.
- **3:** sube ese paquete al tope del camión (requiere haber usado **2** antes).

### Opciones 4 y 5 — Camión (LIFO)

- **4:** descarga el tope.
- **5:** deshace la última carga (misma operación de pila, O(1)).

### Opción 6 — Ver estado

Muestra pendientes en el centro, tope del camión y paquete listo para cargar.

### `inventario.json`

Formato esperado:

```json
{
  "configuracion": {
    "pesoKgPrioritario": 50.0,
    "descripcion": "..."
  },
  "paquetes": [
    {
      "peso": 12.5,
      "destino": "Córdoba",
      "urgente": true,
      "contenido": {
        "tipo": "electronica",
        "descripcion": "Notebook",
        "valorAsegurado": 1500.0
      }
    }
  ]
}
```

Tipos de contenido: `"electronica"`, `"alimentos"`, `"fragiles"`.

---

## Iteración 2 — Depósitos y rutas

### Opción 7 — Auditar depósitos

Ejecuta un recorrido **post-orden** (izquierda → derecha → raíz) sobre el ABB.

En cada nodo, si `fechaUltimaAuditoria` es anterior a **hace 30 días**, se marca `visitado = true`. Los auditados recientemente no se modifican.

Con el ejemplo cargado al inicio, quedarían marcados los depósitos **500**, **800** y **350** (no **200** ni **650**).

### Opción 8 — Reporte por nivel

Pide **Nivel N** (entero ≥ 0) e imprime los IDs en ese nivel.

Ejemplos con el árbol de ejemplo:

| Nivel | Depósitos |
|-------|-----------|
| 0 | `[500]` |
| 1 | `[200, 800]` |
| 2 | `[350, 650]` |

### Opción 9 — Distancia mínima (km)

Pide **ID depósito origen** y **ID depósito destino**. Usa **Dijkstra** sobre el grafo de rutas.

Ejemplos:

| Origen | Destino | Resultado |
|--------|---------|-----------|
| 500 | 650 | 290 km (500→800→650) |
| 350 | 200 | 45 km |
| 500 | 999 | *No hay camino entre los depósitos indicados.* |

---

## Flujos de ejemplo

### Iteración 1 (paquetes)

1. Al iniciar se cargan paquetes desde `inventario.json`.
2. **6** — ver estado del centro y camión.
3. **2** → **3** — procesar y cargar al camión.
4. **4** o **5** — descargar o deshacer carga.
5. **1** — agregar paquetes manualmente si querés.

### Iteración 2 (depósitos y rutas)

1. Al iniciar se carga la red de ejemplo (mensaje en consola).
2. **8** → nivel `1` — ver depósitos del nivel 1.
3. **7** — ejecutar auditoría post-orden.
4. **9** → origen `500`, destino `650` — distancia mínima.

Los datos viven **solo en memoria**: al cerrar el programa no se guardan (salvo que vuelvas a leer `inventario.json` al reiniciar).
