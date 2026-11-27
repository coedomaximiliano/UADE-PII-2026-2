// TP Integrador - Algoritmos y Estructuras de Datos II
// Pedro Stella - Bautista Chavarri

/**
 * TDA Grafo implementado con MATRIZ DE ADYACENCIA: un arreglo de n x n booleanos, donde n
 * es la capacidad que se pasa al crearlo. matriz[i][j] es true si hay una arista entre el
 * vertice numero i y el vertice numero j. Como el grafo es no dirigido, cada arista se
 * marca en las dos casillas, [i][j] y [j][i], y la matriz queda simetrica.
 *
 * Las etiquetas se traducen a numeros con el TDA Diccionario del TP2: clave = etiqueta,
 * valor = numero del vertice, que es su fila y su columna en la matriz. Para el camino
 * inverso, de numero a etiqueta, alcanza un arreglo: el vertice numero i tiene su
 * etiqueta en etiquetas[i].
 *
 * Costos (n = cantidad de vertices): traducir una etiqueta es O(n), porque el
 * DiccionarioEstatico busca la clave recorriendo sus arreglos; con el numero en la mano,
 * consultar o marcar la matriz es O(1).
 */
public class GrafoMatrizAdyacencia implements Grafo {

    private boolean[][] matriz;
    private Diccionario numeros;   // etiqueta (String) -> numero del vertice (Integer)
    private String[] etiquetas;    // numero del vertice -> etiqueta
    private int cantidad;          // vertices agregados hasta ahora
    private int capacidad;

    // crear(n: entero) -> Grafo
    // pre:  n > 0
    // post: devuelve un grafo vacio, sin vertices ni aristas, con capacidad para n vertices
    public GrafoMatrizAdyacencia(int n) {
        if (n <= 0) {
            throw new RuntimeException("crear(): la capacidad tiene que ser mayor que 0 -> " + n);
        }
        this.capacidad = n;
        this.matriz = new boolean[n][n];   // Java la crea toda en false: no hay aristas
        this.numeros = new DiccionarioEstatico(n);
        this.etiquetas = new String[n];
        this.cantidad = 0;
    }

    // auxiliar interno, no es una operacion del TDA: devuelve el numero de la etiqueta, o
    // lanza la excepcion de la operacion que lo llamo si el vertice no existe. O(n).
    private int traducir(String etiqueta, String operacion) {
        if (!existeVertice(etiqueta)) {
            throw new RuntimeException(operacion + "(): el vertice no existe -> " + etiqueta);
        }
        return (Integer) numeros.obtener(etiqueta);
    }

    // auxiliar interno: valida que haya un vertice con ese numero. O(1).
    private void validarNumero(int i, String operacion) {
        if (i < 0 || i >= cantidad) {
            throw new RuntimeException(operacion + "(): no hay ningun vertice con el numero " + i);
        }
    }

    // agregarVertice(g, etiqueta) -> Grafo
    // pre:  etiqueta no es null, etiqueta no pertenece a g y g no esta lleno
    // post: etiqueta pertenece a g, sin aristas, y su numero es la cantidad de vertices que
    //       tenia g antes de agregarlo
    // costo: O(n), por la busqueda en el Diccionario
    @Override
    public void agregarVertice(String etiqueta) {
        if (etiqueta == null) {
            throw new RuntimeException("agregarVertice(): la etiqueta no puede ser null");
        }
        if (existeVertice(etiqueta)) {
            throw new RuntimeException("agregarVertice(): la etiqueta ya existe -> " + etiqueta);
        }
        if (esLleno()) {
            throw new RuntimeException("agregarVertice(): el grafo esta lleno -> " + etiqueta);
        }
        numeros.definir(etiqueta, cantidad);
        etiquetas[cantidad] = etiqueta;
        cantidad++;
        // la fila y la columna del vertice nuevo ya estan en false: nunca se usaron,
        // porque el TDA no elimina vertices
    }

    // agregarArista(g, v1, v2) -> Grafo
    // pre:  v1 y v2 pertenecen a g, y v1 es distinto de v2
    // post: hay una arista entre v1 y v2; si ya existia, g queda igual
    // costo: O(n), por las dos traducciones; marcar la matriz es O(1)
    @Override
    public void agregarArista(String v1, String v2) {
        int i = traducir(v1, "agregarArista");
        int j = traducir(v2, "agregarArista");
        if (i == j) {
            throw new RuntimeException("agregarArista(): una arista une dos vertices distintos -> " + v1);
        }
        matriz[i][j] = true;
        matriz[j][i] = true;   // no dirigido: la matriz queda simetrica
    }

    // existeArista(g, v1, v2) -> boolean
    // pre:  v1 y v2 pertenecen a g
    // post: devuelve true si hay una arista entre v1 y v2; g no se modifica
    // costo: O(n), por las dos traducciones; la consulta a la matriz es O(1)
    @Override
    public boolean existeArista(String v1, String v2) {
        int i = traducir(v1, "existeArista");
        int j = traducir(v2, "existeArista");
        return matriz[i][j];
    }

    // vecinos(g, v) -> Lista
    // pre:  v pertenece a g
    // post: devuelve una lista con las etiquetas de los adyacentes a v, cada una una sola
    //       vez y ordenadas por numero; g no se modifica
    // costo: O(n): recorre la fila de v entera, tenga v muchos o pocos vecinos
    @Override
    public ListaDinamica vecinos(String v) {
        int i = traducir(v, "vecinos");
        ListaDinamica resultado = new ListaDinamica();
        for (int j = 0; j < cantidad; j++) {
            if (matriz[i][j]) {
                resultado.agregar(etiquetas[j]);
            }
        }
        return resultado;
    }

    // cantidadVertices(g) -> entero
    // costo: O(1), se mantiene al dia en agregarVertice
    @Override
    public int cantidadVertices() {
        return cantidad;
    }

    // existeVertice(g, etiqueta) -> boolean
    // costo: O(n), busca la etiqueta en el Diccionario
    @Override
    public boolean existeVertice(String etiqueta) {
        return etiqueta != null && numeros.existeClave(etiqueta);
    }

    // esLleno(g) -> boolean
    // costo: O(1)
    @Override
    public boolean esLleno() {
        return cantidad == capacidad;
    }

    // numeroDe(g, etiqueta) -> entero
    // pre:  etiqueta pertenece a g
    // costo: O(n), busca la etiqueta en el Diccionario
    @Override
    public int numeroDe(String etiqueta) {
        return traducir(etiqueta, "numeroDe");
    }

    // etiquetaDe(g, i) -> etiqueta
    // pre:  0 <= i < cantidadVertices(g)
    // costo: O(1), es una posicion del arreglo de etiquetas
    @Override
    public String etiquetaDe(int i) {
        validarNumero(i, "etiquetaDe");
        return etiquetas[i];
    }

    // sonAdyacentes(g, i, j) -> boolean
    // pre:  0 <= i < cantidadVertices(g) y 0 <= j < cantidadVertices(g)
    // costo: O(1), es una casilla de la matriz
    @Override
    public boolean sonAdyacentes(int i, int j) {
        validarNumero(i, "sonAdyacentes");
        validarNumero(j, "sonAdyacentes");
        return matriz[i][j];
    }
}
