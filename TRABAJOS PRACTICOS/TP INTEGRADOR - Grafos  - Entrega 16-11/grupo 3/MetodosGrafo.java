// TP Integrador - Algoritmos y Estructuras de Datos II
// Pedro Stella - Bautista Chavarri

/**
 * Partes 3 y 4: recorridos y metodos de utilizacion del grafo. Usan solamente las
 * operaciones del TDA Grafo (nunca tocan la matriz ni el Diccionario), la Cola y la Pila
 * del TP1 y la Lista del TP2.
 *
 * Por dentro trabajan con los numeros de los vertices y no con las etiquetas, por dos
 * razones: la Cola y la Pila del TP1 guardan enteros, y traducir una etiqueta cuesta O(n)
 * con el Diccionario. Por eso cada metodo traduce solo las etiquetas que recibe (con
 * numeroDe, una vez) y las que devuelve (con etiquetaDe, que es O(1)).
 *
 * Los vecinos de un vertice u se recorren preguntando sonAdyacentes(u, w) para cada w de 0
 * a n - 1, que es O(1) cada vez. Usar vecinos() seria mas caro: devuelve una ListaDinamica,
 * y recorrerla con obtener(i), que es O(i), cuesta O(k^2) para k vecinos.
 *
 * En los costos, n es la cantidad de vertices del grafo.
 */
public class MetodosGrafo {

    // ---------- Parte 3: recorridos ----------

    // bfs(g: Grafo, origen) -> Lista
    // pre:  origen pertenece a g
    // post: devuelve las etiquetas de los vertices alcanzables desde origen, en el orden en
    //       que los visita el recorrido en anchura (por niveles de distancia a origen);
    //       g no se modifica
    // costo: O(n^2): cada vertice entra y sale de la cola a lo sumo una vez, y por cada uno
    //        que sale se miran los n posibles vecinos
    public static ListaDinamica bfs(Grafo g, String origen) {
        ListaDinamica orden = new ListaDinamica();
        anchura(g, g.numeroDe(origen), orden);
        return orden;
    }

    // auxiliar: el recorrido en anchura desde el vertice numero inicio, con la Cola del
    // TP1. Devuelve un arreglo donde distancia[w] es la cantidad de aristas del camino mas
    // corto de inicio a w, o -1 si w no es alcanzable. Si orden no es null, agrega ahi las
    // etiquetas en el orden de visita. Lo usan bfs, estanConectados y caminoMasCorto.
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

    // dfs(g: Grafo, origen) -> Lista
    // pre:  origen pertenece a g
    // post: devuelve las etiquetas de los vertices alcanzables desde origen, en el orden en
    //       que los visita el recorrido en profundidad recursivo; g no se modifica
    // costo: O(n^2): cada vertice se visita una sola vez y en cada visita se miran sus n
    //        posibles vecinos; la recursion llega a lo sumo a n llamadas de profundidad
    public static ListaDinamica dfs(Grafo g, String origen) {
        boolean[] visitado = new boolean[g.cantidadVertices()];
        ListaDinamica orden = new ListaDinamica();
        profundidad(g, g.numeroDe(origen), visitado, orden);
        return orden;
    }

    // auxiliar recursivo: visita u y despues, en orden de numero, cada vecino que todavia
    // no se visito, bajando lo mas lejos posible antes de pasar al siguiente. Si orden no
    // es null, agrega las etiquetas en el orden de visita. Lo usan dfs y componentesConexas.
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

    // dfsIterativo(g: Grafo, origen) -> Lista
    // pre:  origen pertenece a g
    // post: devuelve lo mismo que dfs(g, origen), pero resuelto con la Pila del TP1 en vez
    //       de recursion; g no se modifica
    // costo: O(n^2): cada vertice se visita una sola vez y en cada visita se miran sus n
    //        posibles vecinos; apilar y desapilar son O(1)
    public static ListaDinamica dfsIterativo(Grafo g, String origen) {
        return profundidadConPila(g, origen, true);
    }

    // dfsIterativoSinInvertir(g: Grafo, origen) -> Lista
    // la misma version iterativa, pero apilando los vecinos en el orden natural, de menor a
    // mayor numero. Esta solo para la comparacion del punto 3.3: muestra que el orden de
    // visita depende de como se apilan los vecinos.
    public static ListaDinamica dfsIterativoSinInvertir(Grafo g, String origen) {
        return profundidadConPila(g, origen, false);
    }

    // auxiliar: DFS con una Pila de numeros de vertices. Se marca al desapilar, no al
    // apilar, porque recien ahi se visita el vertice.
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

    // ---------- Parte 4: utilizacion ----------

    // estanConectados(g: Grafo, v1, v2) -> boolean
    // pre:  v1 y v2 pertenecen a g
    // post: devuelve true si hay algun camino entre v1 y v2 (un vertice esta conectado
    //       consigo mismo, por el camino de 0 aristas); g no se modifica
    // costo: O(n^2), el de un BFS desde v1
    // Usa BFS, pero daria lo mismo con DFS: los dos visitan exactamente los vertices
    // alcanzables desde el origen, y lo unico que cambia es el orden, que aca no importa.
    public static boolean estanConectados(Grafo g, String v1, String v2) {
        int destino = g.numeroDe(v2);
        int[] distancia = anchura(g, g.numeroDe(v1), null);
        return distancia[destino] != -1;
    }

    // componentesConexas(g: Grafo) -> entero
    // post: devuelve la cantidad de componentes conexas de g (0 si g no tiene vertices);
    //       g no se modifica
    // costo: O(n^2): todos los DFS comparten el mismo arreglo de visitados, asi que entre
    //        todos visitan cada vertice una sola vez, y cada visita mira n posibles vecinos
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

    // caminoMasCorto(g: Grafo, origen, destino) -> entero
    // pre:  origen y destino pertenecen a g
    // post: devuelve la cantidad de aristas del camino mas corto entre origen y destino:
    //       0 si son el mismo vertice y -1 si no hay ningun camino; g no se modifica
    // costo: O(n^2), el de un BFS desde origen
    public static int caminoMasCorto(Grafo g, String origen, String destino) {
        int fin = g.numeroDe(destino);
        int[] distancia = anchura(g, g.numeroDe(origen), null);
        return distancia[fin];
    }
}
