# StockPilot · Inventory replenishment in Java

A distributor has 8 units of gel and 2 more on the way. Should the buyer order 22 or 20? StockPilot accounts for open shipments, rejects duplicate SKUs and shows the reasoning behind each recommendation.

**Day 1** · Standalone Java CLI, sample data, 15 self-checks. No external packages, credentials or network calls. Designed for JDK 17+, tested on OpenJDK 21.

## Run locally / Práctica en Windows

Open PowerShell in the folder containing both StockPilot.java and productos.csv.

```powershell
java -version
javac -version
java StockPilot.java --test
java StockPilot.java --explicar
```

Expected output after the checks:

```text
GEL -> 20 | 30 - 8 - 2 = 20
CLORO -> 0 | pedido en camino cubre el objetivo
JABON -> 0 | stock suficiente
```

## Business rule

```mermaid
flowchart TD
    A{On hand below minimum?} -->|No| B[Order zero]
    A -->|Yes| C[Subtract on-hand and incoming from target]
    C --> D{Positive shortage?}
    D -->|Yes| E[Suggest shortage]
    D -->|No| B
```

The minimum triggers replenishment. The target sets the desired total. At exactly the minimum the order is zero. Incoming stock reduces the quantity to buy. A negative recommendation is clamped to zero.

## Día 1 · Aprende modificando un caso

1. Abre productos.csv con el Bloc de notas. Cambia GEL,8,2,10,30 por GEL,8,7,10,30 y guarda.
2. Ejecuta de nuevo `java StockPilot.java --explicar`. Espera 15 unidades. Restaura el 2.
3. En StockPilot.java cambia temporalmente `stock >= minimo` por `stock > minimo`. Guarda y ejecuta `java StockPilot.java --test`. La prueba limite debe fallar porque con 10 unidades se pedirían 20.
4. Deshaz el cambio y verifica que vuelvan a pasar las 15 pruebas. Las pruebas usan ejemplos independientes del CSV.

## Interview question

**Why use a HashSet alongside an ArrayList?** A HashSet detects duplicate keys in expected constant time. An ArrayList preserves the input order for the buyer. The full import takes expected O(n) time and O(n) space for n fixed-size rows.

```mermaid
flowchart LR
    A[" gel "] --> B["strip + uppercase → GEL"]
    B --> C{"seen.add returns true?"}
    C -->|Yes| D[Append product]
    C -->|No| E[Reject duplicate]
```

## Scope

Small UTF-8 files with the sample header, integer quantities, unique SKUs and no quoted commas. Invalid input stops the import. No database, ERP, model or automatic ordering. Explanations come from rules. A future Spring AI adapter can describe these verified quantities without changing them.
