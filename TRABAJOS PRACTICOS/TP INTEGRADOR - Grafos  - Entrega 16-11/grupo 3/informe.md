# TP Integrador — TDA Grafo

**Algoritmos y Estructuras de Datos II — Informe**

**Alumnos:** Pedro Stella — Bautista Chavarri

Especificación del TDA Grafo, implementación con matriz de adyacencia y Diccionario, recorridos en anchura y en profundidad (recursivo e iterativo) y métodos de utilización, integrando la Pila y la Cola del TP1 y el Diccionario del TP2.

## Cómo compilar y ejecutar

Se compiló y probó con JDK 21. Todas las clases están en el paquete por defecto y no usan bibliotecas: ninguna estructura de este TP sale de `java.util`. Desde la carpeta del TP:

```
javac *.java
java Main
```

| Archivo | Qué es | Origen |
|---|---|---|
| `Grafo` | interfaz con la especificación del TDA Grafo (Parte 1) | nuevo |
| `GrafoMatrizAdyacencia` | implementación con matriz de adyacencia y Diccionario (Parte 2) | nuevo |
| `MetodosGrafo` | `bfs`, `dfs` y `dfsIterativo` (Parte 3); `estanConectados`, `componentesConexas` y `caminoMasCorto` (Parte 4) | nuevo |
| `Main` | arma el grafo de ejemplo, imprime su matriz, los recorridos y los métodos, y después verifica todo: cada línea muestra lo obtenido, lo esperado y OK o ERROR | nuevo |
| `Cola`, `ColaCircular` | TDA Cola; la usa el BFS | TP1, sin cambios |
| `Pila`, `PilaTopeFinal` | TDA Pila; la usa el DFS iterativo | TP1, sin cambios |
| `Diccionario`, `DiccionarioEstatico` | TDA Diccionario; traduce cada etiqueta al número del vértice, dentro del grafo | TP2, sin cambios |
| `ListaDinamica`, `NodoLista` | la Lista que devuelve `claves()` del Diccionario; acá también la devuelven `vecinos` y los recorridos | TP2, sin cambios |

`Main` termina con el resumen `Verificaciones: 118 OK, 0 con error`.

## Parte 0 — Integración

| TDA | Variante | Para qué se usa |
|---|---|---|
| Grafo (nuevo) | `GrafoMatrizAdyacencia` | la estructura central del TP |
| Cola (TP1) | `ColaCircular` | en el BFS, la cola de vértices descubiertos que falta visitar |
| Pila (TP1) | `PilaTopeFinal` | en el DFS iterativo, en lugar de la recursión |
| Diccionario (TP2) | `DiccionarioEstatico` | adentro del grafo: clave = etiqueta del vértice, valor = su número en la matriz |
| Lista (TP2) | `ListaDinamica` | lo que devuelven `vecinos` y los tres recorridos |

Las clases de los TP anteriores están copiadas tal cual, sin tocar una línea, y se usan sólo a través de sus operaciones. `DiccionarioEstatico` se crea con la misma capacidad `n` que el grafo, porque nunca va a tener más claves que vértices.

**Etiquetas por fuera, números por dentro.** Los vértices se identifican con una etiqueta, como pide el enunciado, pero la Cola y la Pila del TP1 guardan enteros. Por eso cada vértice tiene además un **número**: el orden en que se agregó, de 0 a `cantidadVertices() - 1`, que en la implementación es su fila y su columna en la matriz. El TDA ofrece tres operaciones auxiliares para pasar de uno a otro (`numeroDe`, `etiquetaDe` y `sonAdyacentes`), y los recorridos trabajan con números de punta a punta: traducen la etiqueta de origen una sola vez, al principio, y vuelven a etiquetas sólo para armar el resultado. Las razones están en la Parte 1.

## Parte 1 — Especificación del TDA Grafo

### 1.1 Especificación

```text
TDA Grafo (no dirigido y no pesado)

Dominio: Grafo = par (V, A), donde V es un conjunto finito de vertices, cada uno con una
         etiqueta unica, y A es un conjunto de aristas; cada arista une dos vertices
         distintos de V, sin sentido ni peso. Cada vertice tiene ademas un numero, el
         orden en que se agrego a V (de 0 a |V| - 1). El grafo tiene una capacidad
         maxima n, que se fija al crearlo.

Operaciones:

  crear(n: entero) -> Grafo
    pre:  n > 0
    post: devuelve un grafo vacio, sin vertices ni aristas, con capacidad para n vertices

  agregarVertice(g: Grafo, etiqueta) -> Grafo
    pre:  etiqueta no pertenece a g, y g no esta lleno
    post: etiqueta pertenece a g, sin aristas, y su numero es la cantidad de vertices
          que tenia g antes de agregarlo; cantidadVertices(g) aumenta en 1

  agregarArista(g: Grafo, v1, v2) -> Grafo
    pre:  v1 y v2 pertenecen a g, y v1 es distinto de v2
    post: existeArista(g, v1, v2) y existeArista(g, v2, v1) devuelven true; si la arista
          ya existia, g queda igual

  existeArista(g: Grafo, v1, v2) -> boolean
    pre:  v1 y v2 pertenecen a g
    post: devuelve true si hay una arista entre v1 y v2; g no se modifica

  vecinos(g: Grafo, v) -> conjunto de vertices
    pre:  v pertenece a g
    post: devuelve los vertices adyacentes a v, cada uno una sola vez y ordenados por
          numero; g no se modifica

  cantidadVertices(g: Grafo) -> entero
    post: devuelve la cantidad de vertices de g

Operaciones auxiliares:

  existeVertice(g: Grafo, etiqueta) -> boolean
    post: devuelve true si etiqueta pertenece a g; g no se modifica

  esLleno(g: Grafo) -> boolean
    post: devuelve true si g tiene n vertices, su capacidad maxima

  numeroDe(g: Grafo, etiqueta) -> entero
    pre:  etiqueta pertenece a g
    post: devuelve el numero del vertice etiqueta, entre 0 y cantidadVertices(g) - 1

  etiquetaDe(g: Grafo, i: entero) -> etiqueta
    pre:  0 <= i < cantidadVertices(g)
    post: devuelve la etiqueta del vertice numero i

  sonAdyacentes(g: Grafo, i: entero, j: entero) -> boolean
    pre:  0 <= i < cantidadVertices(g) y 0 <= j < cantidadVertices(g)
    post: devuelve lo mismo que existeArista(g, etiquetaDe(g, i), etiquetaDe(g, j))
```

En Java, `crear(n)` es el constructor `GrafoMatrizAdyacencia(int n)`, cada operación es un método de la interfaz `Grafo` y `vecinos` devuelve una `ListaDinamica` con las etiquetas de los adyacentes. Como cada vecino se agrega una sola vez, la lista funciona como el "conjunto de vértices" que pide el enunciado.

### 1.2 Las precondiciones, una por una

- **`agregarVertice` con una etiqueta que ya existe.** Habría dos vértices con el mismo nombre y no se sabría a cuál se refiere una arista. Además, el Diccionario guarda etiqueta → número, y en un diccionario cada clave es única (Clase 4, diap. 16). Se eligió que fuera una precondición, y no que la operación no haga nada, para que el error no pase desapercibido: si alguien agrega dos veces "Rosario", casi seguro se equivocó.
- **`agregarVertice` con el grafo lleno.** La matriz se reserva de n × n al crear el grafo y no crece, así que un vértice más no tendría fila ni columna. Es la misma idea que `esLlena()` en la Pila y la Cola estáticas.
- **`agregarArista`, `existeArista` o `vecinos` con un vértice que no pertenece al grafo.** Ese vértice no tiene número, así que no hay ninguna fila ni columna para marcar o consultar.
- **`agregarArista(v, v)`.** Una arista une dos vértices *distintos*: el grafo no admite lazos. Un lazo no aporta nada a los recorridos ni a los métodos de la Parte 4, y haría que `vecinos(v)` incluyera al propio `v`.
- **Lo que no es precondición:** agregar una arista que ya existe. Como A es un conjunto, agregar algo que ya está no lo cambia: `agregarArista(B, A)` después de `agregarArista(A, B)` deja el grafo igual y no es un error. `existeArista(v, v)` tampoco: está permitido y devuelve `false`, porque no hay lazos.

Cada precondición se valida al principio del método y, si no se cumple, se lanza una `RuntimeException` con el nombre de la operación y el dato que falló (Clase 1, diap. 27). En Java también se rechaza una etiqueta `null`, que no puede ser clave del Diccionario. El `Main` prueba cada caso en la sección "Precondiciones" y comprueba que, después del error, el grafo quedó igual.

**Por qué las tres auxiliares con números.** `existeArista` recibe etiquetas, y traducir una etiqueta cuesta O(n), porque el `DiccionarioEstatico` busca la clave recorriendo sus arreglos. Un recorrido que preguntara `existeArista` con etiquetas para cada par de vértices pagaría esa traducción n² veces. Recorrer la lista que devuelve `vecinos` tampoco sirve: `obtener(i)` de la Lista dinámica es O(i) (Clase 6, diap. 57), así que recorrer una lista de k vecinos con `obtener` cuesta O(k²). Con `sonAdyacentes(i, j)`, que es una casilla de la matriz, cada consulta cuesta O(1) y los recorridos quedan en O(n²). Ningún método de afuera toca la matriz ni el Diccionario: el número es parte del TDA, el orden en que se agregó cada vértice.

## Parte 2 — Implementación

`GrafoMatrizAdyacencia` guarda:

```java
    private boolean[][] matriz;
    private Diccionario numeros;   // etiqueta (String) -> numero del vertice (Integer)
    private String[] etiquetas;    // numero del vertice -> etiqueta
    private int cantidad;          // vertices agregados hasta ahora
    private int capacidad;
```

- `matriz[i][j]` es `true` si hay una arista entre el vértice número `i` y el número `j`. Java crea la matriz toda en `false`, así que un grafo recién creado no tiene aristas.
- `agregarVertice` le da al vértice nuevo el número `cantidad`: lo guarda en el Diccionario (etiqueta → número) y en `etiquetas[cantidad]` (número → etiqueta, el "viceversa" del enunciado, para mostrar resultados). Su fila y su columna ya están en `false`, porque nunca se usaron: el TDA no elimina vértices.
- `agregarArista` traduce las dos etiquetas y marca **las dos casillas**, `[i][j]` y `[j][i]`. Como el grafo es no dirigido, la matriz queda simétrica; el `Main` lo verifica sobre el grafo de ejemplo.
- `vecinos(v)` traduce `v` y recorre su fila entera, agregando a la lista la etiqueta de cada columna en `true`. Por eso los vecinos salen ordenados por número.

| Operación | Costo | Por qué |
|---|---|---|
| `crear(n)` | O(n²) | Java crea las n × n casillas de la matriz, todas en `false` |
| `agregarVertice` | O(n) | buscar la etiqueta en el Diccionario para ver si ya existe |
| `agregarArista`, `existeArista` | O(n) | las dos traducciones; marcar o consultar la matriz es O(1) |
| `vecinos` | O(n) | una traducción y recorrer la fila entera, tenga `v` muchos o pocos vecinos |
| `existeVertice`, `numeroDe` | O(n) | búsqueda en el Diccionario |
| `cantidadVertices`, `esLleno` | O(1) | un contador que se mantiene al día |
| `etiquetaDe`, `sonAdyacentes` | O(1) | una posición del arreglo, una casilla de la matriz |

Acá n es la cantidad de vértices. El O(n) de las operaciones con etiquetas sale todo de la traducción: la matriz responde en O(1).

### 2.1 Análisis de complejidad espacial

**La matriz ocupa Θ(n²), siendo n la capacidad.** Tiene una casilla por cada par posible de vértices, haya arista o no: el espacio depende sólo de n y no de cuántas aristas tenga el grafo. Encima, una parte de la matriz no guarda nada nuevo: como el grafo es no dirigido, cada arista se guarda dos veces (`[i][j]` y `[j][i]`), y la diagonal no se usa nunca porque no hay lazos. De las n² casillas, sólo n(n − 1)/2 representan información distinta. El Diccionario y el arreglo de etiquetas suman O(n), así que el total es Θ(n²), porque el término cuadrático domina (Clase 6, diap. 56, regla 3).

**En un grafo disperso casi toda la matriz son ceros.** Un grafo disperso tiene muchos vértices y pocas aristas, y la matriz igual reserva n² casillas. Ya en el ejemplo de este TP, con 8 vértices y 8 aristas, de las 64 casillas sólo 16 están en `true` (cada arista cuenta dos veces): el 75 % de la matriz no guarda nada. Escalado, con 10.000 ciudades y 20.000 rutas la matriz tendría 100 millones de casillas, de las cuales sólo 40.000 en `true`: el 99,96 % serían ceros. Es exactamente lo contrario de lo que se vio para las estructuras dinámicas, que "nunca desperdician espacio reservado por las dudas" (Clase 6, diap. 58). Además del espacio, se paga en tiempo: `vecinos(v)` recorre n casillas aunque `v` tenga dos vecinos.

### 2.2 Discusión conceptual: matriz vs. listas de adyacencia

La alternativa es guardar, para cada vértice, **la lista de sus vecinos**. Con los TDA de la materia podría ser un Diccionario de etiqueta → `ListaDinamica` de vecinos, o un arreglo de listas indexado por número. Como el grafo es no dirigido, cada arista aparece en dos listas: la de cada extremo.

Con n vértices, m aristas y grado(v) = cantidad de vecinos de v:

| | Matriz de adyacencia | Listas de adyacencia |
|---|---|---|
| Espacio | Θ(n²), haya las aristas que haya | Θ(n + m): una lista por vértice y dos nodos por arista |
| `existeArista(g, v1, v2)` | O(1) sobre la matriz | O(grado(v1)): hay que buscar `v2` en la lista de `v1`; O(n) en el peor caso |
| `vecinos(g, v)` | O(n): hay que recorrer la fila entera | O(grado(v)): la lista ya son los vecinos |
| BFS o DFS completos | O(n²) | O(n + m) |

En las dos representaciones hay que sumar la traducción de etiquetas, que es la misma, así que no cambia la comparación.

**Cuándo conviene cada una:**

- **Matriz:** cuando el grafo es **denso** (m cerca de n²), cuando n es chico, o cuando la operación más frecuente es preguntar si existe una arista puntual, que es O(1). Es además la más simple de implementar. En un grafo muy denso puede ocupar incluso menos memoria que las listas, porque cada nodo de una lista cuesta mucho más que una casilla de un arreglo (Clase 6, diap. 58).
- **Listas:** cuando el grafo es **disperso** (m del orden de n), que es lo que pasa en la mayoría de los grafos reales: rutas entre ciudades, redes sociales, páginas que se enlazan. Ahí el espacio pasa de n² a n + m, los recorridos pasan de O(n²) a O(n + m) y, con n grande, la matriz directamente no entra en memoria.

## Parte 3 — Recorridos

### El grafo de ejemplo

Ocho ciudades unidas por rutas directas. Es un ejemplo **simplificado**, no el mapa vial real. Las seis primeras están en el continente; Ushuaia y Rio Grande están en Tierra del Fuego y en este ejemplo sólo tienen ruta entre ellas, así que forman **otra componente conexa**: sirven para los casos sin camino de la Parte 4. Las etiquetas van sin tildes, igual que todo el código.

| Número | Vértice | Vecinos |
|---|---|---|
| 0 | Buenos Aires | La Plata, Rosario, Cordoba, Mar del Plata |
| 1 | La Plata | Buenos Aires, Mar del Plata |
| 2 | Rosario | Buenos Aires, Cordoba |
| 3 | Cordoba | Buenos Aires, Rosario, Mendoza |
| 4 | Mendoza | Cordoba |
| 5 | Mar del Plata | Buenos Aires, La Plata |
| 6 | Ushuaia | Rio Grande |
| 7 | Rio Grande | Ushuaia |

```
            La Plata
           /        \
          /          \
   Buenos Aires --- Mar del Plata
      |       \
      |        \
   Rosario --- Cordoba --- Mendoza


   Ushuaia --- Rio Grande
```

Son 8 aristas. La matriz, tal como la imprime el `Main` (es simétrica y la diagonal está toda en 0):

```
Matriz de adyacencia (1 = hay arista):
                    0 1 2 3 4 5 6 7
  0: Buenos Aires   0 1 1 1 0 1 0 0
  1: La Plata       1 0 0 0 0 1 0 0
  2: Rosario        1 0 0 1 0 0 0 0
  3: Cordoba        1 0 1 0 1 0 0 0
  4: Mendoza        0 0 0 1 0 0 0 0
  5: Mar del Plata  1 1 0 0 0 0 0 0
  6: Ushuaia        0 0 0 0 0 0 0 1
  7: Rio Grande     0 0 0 0 0 0 1 0
```

Los tres recorridos están en `MetodosGrafo` y parten de **Buenos Aires**. En los tres, los vecinos de un vértice se miran en orden de número.

### 3.1 BFS — Búsqueda en anchura

```java
    public static ListaDinamica bfs(Grafo g, String origen) {
        ListaDinamica orden = new ListaDinamica();
        anchura(g, g.numeroDe(origen), orden);
        return orden;
    }
```

El trabajo lo hace un auxiliar, `anchura`, que también usan `estanConectados` y `caminoMasCorto`. Además del orden de visita, anota a qué distancia del origen está cada vértice (−1 si no lo alcanza):

```java
    private static int[] anchura(Grafo g, int inicio, ListaDinamica orden) {
        int n = g.cantidadVertices();
        int[] distancia = new int[n];
        for (int i = 0; i < n; i++) {
            distancia[i] = -1;   // -1: todavia no se descubrio
        }
        Cola pendientes = new ColaCircular(n);   // cada vertice entra una sola vez: alcanza con n
        distancia[inicio] = 0;
        pendientes.encolar(inicio);
        while (!pendientes.esVacia()) {
            int u = pendientes.desencolar();
            if (orden != null) {
                orden.agregar(g.etiquetaDe(u));
            }
            for (int w = 0; w < n; w++) {
                // se marca al encolar, no al desencolar: asi ningun vertice entra dos veces
                if (g.sonAdyacentes(u, w) && distancia[w] == -1) {
                    distancia[w] = distancia[u] + 1;   // un nivel mas lejos que u
                    pendientes.encolar(w);
                }
            }
        }
        return distancia;
    }
```

Salida real de `java Main`:

```
bfs:                      [Buenos Aires, La Plata, Rosario, Cordoba, Mar del Plata, Mendoza]
```

Se ve el recorrido **por niveles**: primero Buenos Aires (distancia 0); después sus cuatro vecinos, La Plata, Rosario, Cordoba y Mar del Plata (distancia 1), en orden de número; y al final Mendoza (distancia 2), que se descubre desde Cordoba. Ushuaia y Rio Grande no aparecen porque no son alcanzables desde Buenos Aires.

Los vértices se **marcan al encolarlos**, no al desencolarlos. Así ninguno entra dos veces a la cola: por eso alcanza con una `ColaCircular` de capacidad n, y la distancia que se anota es la del primer descubrimiento.

**Complejidad: O(n²).** Cada vértice entra y sale de la cola a lo sumo una vez, y encolar y desencolar son O(1). Por cada vértice que sale se miran las n columnas de su fila con `sonAdyacentes`, que es O(1). Son dos ciclos anidados que dependen de n (Clase 6, diap. 54 y 56), es decir n · n. La traducción del origen (O(n)) y la inicialización del arreglo de distancias (O(n)) quedan absorbidas por el n².

### 3.2 DFS — Búsqueda en profundidad (recursiva)

```java
    public static ListaDinamica dfs(Grafo g, String origen) {
        boolean[] visitado = new boolean[g.cantidadVertices()];
        ListaDinamica orden = new ListaDinamica();
        profundidad(g, g.numeroDe(origen), visitado, orden);
        return orden;
    }
```

```java
    private static void profundidad(Grafo g, int u, boolean[] visitado, ListaDinamica orden) {
        visitado[u] = true;
        if (orden != null) {
            orden.agregar(g.etiquetaDe(u));
        }
        int n = g.cantidadVertices();
        for (int w = 0; w < n; w++) {
            if (g.sonAdyacentes(u, w) && !visitado[w]) {
                profundidad(g, w, visitado, orden);
            }
        }
    }
```

Salida real, desde el mismo vértice que el BFS:

```
dfs (recursivo):          [Buenos Aires, La Plata, Mar del Plata, Rosario, Cordoba, Mendoza]
```

**Comparación con el BFS.** Los dos visitan los mismos seis vértices, la componente de Buenos Aires, pero en otro orden:

```
bfs: [Buenos Aires, La Plata, Rosario, Cordoba, Mar del Plata, Mendoza]
dfs: [Buenos Aires, La Plata, Mar del Plata, Rosario, Cordoba, Mendoza]
```

Los dos empiezan por Buenos Aires y siguen por La Plata, su vecino de menor número. A partir de ahí se separan:

- **El BFS** vuelve a Buenos Aires para terminar todo el nivel 1 (Rosario, Cordoba, Mar del Plata) antes de pasar a Mendoza, que está en el nivel 2.
- **El DFS** baja lo más lejos que puede antes de volver. Desde La Plata sigue a Mar del Plata, vecino de La Plata. Como Mar del Plata no tiene vecinos sin visitar, vuelve hasta Buenos Aires y recién ahí baja por Rosario → Cordoba → Mendoza.

Cordoba es vecina directa de Buenos Aires, pero el DFS la visita **llegando desde Rosario**: Rosario tiene menor número, se explora primero, y desde ahí se llega a Cordoba antes de volver.

**Complejidad: O(n²).** Cada vértice se visita una sola vez, porque sólo se llama a `profundidad` con vértices no visitados. En cada visita se miran las n columnas de su fila. La recursión llega como mucho a n llamadas de profundidad.

### 3.3 DFS iterativo (desafío adicional)

```java
    public static ListaDinamica dfsIterativo(Grafo g, String origen) {
        return profundidadConPila(g, origen, true);
    }
```

```java
    private static ListaDinamica profundidadConPila(Grafo g, String origen, boolean invertir) {
        int n = g.cantidadVertices();
        boolean[] visitado = new boolean[n];
        ListaDinamica orden = new ListaDinamica();
        // un vertice puede quedar apilado varias veces, una por cada vecino que lo apila
        // antes de que se lo visite. Pero cada vertice se visita una sola vez y en esa
        // visita apila a lo sumo n - 1 vecinos, asi que en total se apilan como mucho
        // 1 + n * (n - 1) elementos, que es menor o igual que n * n
        Pila pendientes = new PilaTopeFinal(n * n);
        pendientes.apilar(g.numeroDe(origen));
        while (!pendientes.esVacia()) {
            int u = pendientes.desapilar();
            if (!visitado[u]) {   // si ya se visito, es una copia vieja: se descarta
                visitado[u] = true;
                orden.agregar(g.etiquetaDe(u));
                if (invertir) {
                    // la pila saca primero lo ultimo que entro: apilando de mayor a menor,
                    // el vecino de menor numero queda arriba y sale primero, como en dfs
                    for (int w = n - 1; w >= 0; w--) {
                        if (g.sonAdyacentes(u, w) && !visitado[w]) {
                            pendientes.apilar(w);
                        }
                    }
                } else {
                    for (int w = 0; w < n; w++) {
                        if (g.sonAdyacentes(u, w) && !visitado[w]) {
                            pendientes.apilar(w);
                        }
                    }
                }
            }
        }
        return orden;
    }
```

Salida real:

```
dfs (recursivo):          [Buenos Aires, La Plata, Mar del Plata, Rosario, Cordoba, Mendoza]
dfsIterativo (con Pila):  [Buenos Aires, La Plata, Mar del Plata, Rosario, Cordoba, Mendoza]
dfsIterativoSinInvertir:  [Buenos Aires, Mar del Plata, La Plata, Cordoba, Mendoza, Rosario]
```

**¿Es exactamente el mismo orden que el recursivo? Con esta implementación, sí.** No es casualidad del ejemplo: lo garantizan dos detalles, y si falta cualquiera de los dos, el orden cambia.

1. **Los vecinos se apilan de mayor a menor número.** La pila saca primero lo último que entró, así que el vecino de menor número queda arriba y es el primero en visitarse. Es lo mismo que hace la versión recursiva, que recorre los vecinos de menor a mayor. Si se apilan en el orden natural, de menor a mayor, el orden cambia: es lo que muestra `dfsIterativoSinInvertir`. Desde Buenos Aires sale primero Mar del Plata, el vecino de mayor número, porque fue el último en entrar. Sigue siendo un recorrido en profundidad válido, que baja todo lo posible antes de volver, pero es otro orden.
2. **Se marca al desapilar, no al apilar.** Un vértice puede quedar apilado más de una vez. En el ejemplo, Buenos Aires apila a Mar del Plata, y después La Plata lo vuelve a apilar. La copia que sale primero es la más nueva, la que apiló La Plata, que es justo desde donde lo visita la recursión. La copia vieja se descarta cuando sale, porque el vértice ya está visitado. Si en cambio se marcara al apilar, Mar del Plata quedaría "reservado" por Buenos Aires y se visitaría recién al final. Probándolo aparte, con los vecinos igualmente invertidos, ese orden da `[Buenos Aires, La Plata, Rosario, Cordoba, Mendoza, Mar del Plata]`.

Con esos dos detalles, la `Pila` hace el mismo papel que la pila de llamadas de la recursión: lo que queda arriba es lo que la recursión haría a continuación. El `Main` compara las dos versiones en el grafo de ejemplo (desde Buenos Aires y desde Mendoza), en un camino de 6 vértices y en un grafo completo de 30.

**Complejidad: O(n²) en tiempo**, igual que la recursiva. Cada vértice se visita una sola vez, y en esa visita se miran las n columnas de su fila; apilar y desapilar son O(1). Lo que cambia es la **memoria**:

- **La versión recursiva** usa la pila de llamadas, con a lo sumo n llamadas abiertas.
- **La versión iterativa** puede tener un mismo vértice apilado varias veces: en total, como mucho 1 + 2m elementos, porque cada vértice apila a lo sumo sus vecinos. Como `PilaTopeFinal` es estática y hay que darle la capacidad de antemano, se usa la cota que no depende de m, 1 + n(n − 1) ≤ n². Ojo: así ocupa Θ(n²) aunque se usen pocas posiciones; con una pila dinámica ocuparía sólo lo que realmente se apila.

## Parte 4 — Utilización

Los tres métodos están en `MetodosGrafo` y usan sólo las operaciones del TDA y los recorridos de la Parte 3.

### `estanConectados(g, v1, v2)`

```java
    public static boolean estanConectados(Grafo g, String v1, String v2) {
        int destino = g.numeroDe(v2);
        int[] distancia = anchura(g, g.numeroDe(v1), null);
        return distancia[destino] != -1;
    }
```

Hace un BFS desde `v1` y se fija si `v2` quedó descubierto. Un vértice está conectado consigo mismo, por el camino de 0 aristas.

**BFS o DFS da lo mismo.** Los dos recorridos, desde el mismo origen, visitan **exactamente los mismos vértices**: todos los alcanzables desde `v1`, o sea su componente conexa. Lo único que cambia entre los dos es el orden, y para saber si `v2` es alcanzable el orden no importa. Se usó BFS porque `anchura` ya devuelve las distancias, donde −1 significa "no alcanzable", y es el mismo auxiliar que usa `caminoMasCorto`.

**Complejidad: O(n²)**, la de un BFS. Las dos traducciones de etiquetas son O(n).

Salida real, con un caso de cada tipo:

```
estanConectados(Buenos Aires, Mendoza): true
estanConectados(Mar del Plata, Mendoza): true
estanConectados(Buenos Aires, Ushuaia): false
estanConectados(Ushuaia, Rio Grande): true
```

Mar del Plata y Mendoza no tienen ruta directa, pero están conectadas por Mar del Plata → Buenos Aires → Cordoba → Mendoza. Buenos Aires y Ushuaia están en componentes distintas.

### `componentesConexas(g)`

```java
    public static int componentesConexas(Grafo g) {
        int n = g.cantidadVertices();
        boolean[] visitado = new boolean[n];
        int componentes = 0;
        for (int i = 0; i < n; i++) {
            if (!visitado[i]) {
                // ningun DFS anterior llego a i: i arranca una componente nueva, y este DFS
                // marca todos sus vertices para que no se vuelvan a contar
                componentes++;
                profundidad(g, i, visitado, null);
            }
        }
        return componentes;
    }
```

Recorre los vértices en orden. Cada vez que encuentra uno que ningún recorrido anterior alcanzó, cuenta una componente nueva y hace un DFS desde ahí, que marca la componente entera. En el ejemplo:

1. Buenos Aires (0) no está visitado: es la componente 1, y el DFS marca los seis vértices del continente.
2. Del 1 al 5 ya están visitados.
3. Ushuaia (6) no está visitado: es la componente 2, y el DFS marca Ushuaia y Rio Grande.
4. Rio Grande (7) ya está visitado.

```
componentesConexas: 2
```

**Complejidad: O(n²).** Todos los DFS comparten el mismo arreglo `visitado`, así que entre todos visitan cada vértice **una sola vez**, y cada visita mira n columnas. Que el arreglo sea uno solo es lo que hace funcionar el método: si cada DFS usara uno propio, el `for` no sabría qué vértices ya quedaron contados en una componente anterior. El `Main` prueba también un grafo sin vértices (0 componentes), uno de cuatro vértices sin aristas (4) y uno de un solo vértice (1).

### `caminoMasCorto(g, origen, destino)`

```java
    public static int caminoMasCorto(Grafo g, String origen, String destino) {
        int fin = g.numeroDe(destino);
        int[] distancia = anchura(g, g.numeroDe(origen), null);
        return distancia[fin];
    }
```

Devuelve la cantidad de aristas del camino más corto: 0 si origen y destino son el mismo vértice, y **−1 si no hay ningún camino**.

**Por qué BFS garantiza la menor cantidad de aristas.** El BFS procesa los vértices **por niveles**:

- primero el origen (distancia 0);
- después todos los que están a distancia 1;
- después todos los que están a distancia 2, y así.

Esto pasa porque la cola es FIFO: todos los vértices del nivel k entran a la cola antes que cualquiera del nivel k + 1. Un vértice se descubre por primera vez desde un vértice del nivel anterior, y en ese momento se anota su distancia y se lo marca, así que ya no se la vuelve a cambiar. Si hubiera un camino más corto hasta él, de d' aristas, se lo habría descubierto antes, en el nivel d'. Por eso la primera distancia que se anota es la mínima.

En un grafo no pesado, "camino más corto" es justamente el de menos aristas, que es lo que miden los niveles. Con aristas con peso esto ya no alcanzaría.

**El DFS no lo garantiza.** En el ejemplo, el DFS desde Buenos Aires llega a Mendoza por Buenos Aires → Rosario → Cordoba → Mendoza, con 3 aristas, porque baja por Rosario antes de probar Cordoba directamente. En cambio, el camino más corto es Buenos Aires → Cordoba → Mendoza, con 2 aristas, que es lo que devuelve el BFS.

**Complejidad: O(n²)**, la de un BFS. Se podría cortar apenas se descubre el destino, pero en el peor caso el destino es el último vértice que se descubre, o no es alcanzable, y el costo es el mismo.

Salida real:

```
caminoMasCorto(Buenos Aires, Mendoza): 2
caminoMasCorto(La Plata, Mendoza): 3
caminoMasCorto(Mendoza, Mar del Plata): 3
caminoMasCorto(Buenos Aires, Ushuaia): -1  (no hay camino)
caminoMasCorto(Ushuaia, Rio Grande): 1
```

## Resumen de costos

n es la cantidad de vértices y m la cantidad de aristas.

| Operación o método | Complejidad temporal |
|---|---|
| `crear(n)` | O(n²) |
| `agregarVertice`, `agregarArista`, `existeArista`, `vecinos` | O(n) |
| `existeVertice`, `numeroDe` | O(n) |
| `cantidadVertices`, `esLleno`, `etiquetaDe`, `sonAdyacentes` | O(1) |
| `bfs`, `dfs`, `dfsIterativo` | O(n²) |
| `estanConectados`, `componentesConexas`, `caminoMasCorto` | O(n²) |
| `encolar`/`desencolar` de `ColaCircular`, `apilar`/`desapilar` de `PilaTopeFinal` | O(1) |

| Estructura | Complejidad espacial |
|---|---|
| Matriz de adyacencia | Θ(n²), siendo n la capacidad |
| Diccionario y arreglo de etiquetas | O(n) |
| Pila del DFS iterativo | Θ(n²) reservado; a lo sumo 1 + 2m posiciones en uso |
| Listas de adyacencia (Parte 2.2, no implementadas) | Θ(n + m) |

## Anexo — Base en el material de clase

**No hay material de grafos.** Igual que en el TP3, las presentaciones de clase llegan hasta la Clase 6 (Pila, Cola, Cola con Prioridad, Conjunto, Diccionario y Big O), y en el repositorio de la cátedra las carpetas de las clases 7 en adelante están creadas pero vacías. Así que el grafo, la matriz de adyacencia y los recorridos salen del enunciado. La forma de especificar, de pasar el TDA a Java y de medir costos sigue las convenciones de las clases:

| Material | Qué se tomó |
|---|---|
| Clase 1 (`Clase1 .pptx`) | El formato de especificación: dominio y operaciones con su firma, precondición y postcondición (diap. 11). La traducción de TDA a Java: el dominio son atributos privados, `crear()` es el constructor, cada operación es un método de instancia y cada precondición se valida al principio del método con una excepción (diap. 27). Los atributos del grafo son `private` y sus operaciones `public` (diap. 17). |
| Clase Java extra (`CLASE 05.5-09 1500hs JAVA EXTRA/GUIA_CLASE.md`) | El patrón interfaz (especificación) + clase que la implementa, y la excepción como forma de avisar que no se cumplió una precondición: `Grafo` es la interfaz y `GrafoMatrizAdyacencia` la implementa. |
| Clase 2 (`Clase2.pptx`) | La cola con arreglo circular y `% capacidad` (diap. 24), que es la `ColaCircular` del TP1 que usa el BFS. |
| Clase 4 (`Clase4.pptx`) | La especificación del Diccionario, donde cada clave es única (diap. 16): es lo que garantiza que cada etiqueta tenga un solo número. |
| Clase 6 (`Clase6_ar.pptx`) | Una precondición que no se cumple deja la operación indefinida, y por eso el código valida con excepciones (diap. 5). El ejemplo de O(n²) con dos ciclos anidados (diap. 54), que es justamente la forma de los recorridos sobre la matriz. Las reglas de Big O y la convención de reportar el peor caso (diap. 56). La tabla resumen, donde `obtener(i)` de la Lista dinámica figura como O(n) (diap. 57): por eso los recorridos no iteran la lista de `vecinos()`. La comparación de memoria por elemento entre arreglo y nodo (diap. 58), que se usa en la discusión matriz vs. listas. |

Los números de diapositiva son los del panel de PowerPoint.

### Lo que no está en las diapositivas y por qué

1. **Todo el TDA Grafo.** No hay material de grafos, así que vértices, aristas, matriz de adyacencia, BFS y DFS salen del enunciado.
2. **Los números de los vértices** (`numeroDe`, `etiquetaDe` y `sonAdyacentes`). El enunciado define los vértices por su etiqueta, pero la Cola y la Pila del TP1 guardan enteros, y traducir etiquetas en cada paso costaría O(n) por el Diccionario. El número es el orden en que se agregó cada vértice; desde afuera nadie toca la matriz ni el Diccionario (Parte 1.2).
3. **`existeVertice` y `esLleno`.** Sirven para poder revisar desde afuera las precondiciones de `agregarVertice` y `agregarArista`, igual que `esLlena()` en la Pila y la Cola.
4. **`vecinos` devuelve una `ListaDinamica`.** El enunciado habla de un "conjunto de vértices". La Lista del TP2 ya estaba, porque la devuelve `claves()` del Diccionario, y como cada vecino se agrega una sola vez funciona como conjunto.
5. **`dfsIterativoSinInvertir`.** No lo pide el enunciado: está para la comparación del punto 3.3.
6. **Marcar al encolar en el BFS y al desapilar en el DFS iterativo.** Son decisiones de este TP, justificadas en 3.1 y 3.3.
7. **El contador de OK y ERROR del `Main`.** Es el mismo agregado que en el TP3, para ver de un vistazo si algo falló.
