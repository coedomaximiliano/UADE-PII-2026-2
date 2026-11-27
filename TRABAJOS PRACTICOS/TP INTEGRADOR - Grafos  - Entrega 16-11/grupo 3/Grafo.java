// TP Integrador - Algoritmos y Estructuras de Datos II
// Pedro Stella - Bautista Chavarri

/**
 * TDA Grafo no dirigido y no pesado: un conjunto finito de vertices, cada uno con una
 * etiqueta unica (por ejemplo, el nombre de una ciudad), y un conjunto de aristas, donde
 * cada arista une dos vertices distintos, sin sentido ni peso.
 * Esta interfaz es el CONTRATO del TDA: que operaciones hay y que garantizan (pre/post),
 * sin decir como se implementan.
 * crear(n) -> Grafo no esta aca: en Java es el constructor de la implementacion.
 *
 * Ademas de su etiqueta, cada vertice tiene un numero: el orden en que se agrego, de 0 a
 * cantidadVertices() - 1. Como el TDA no elimina vertices, ese numero no cambia nunca.
 * Las tres ultimas operaciones trabajan con esos numeros; las usan los recorridos, porque
 * la Cola y la Pila del TP1 guardan enteros.
 */
public interface Grafo {

    // agregarVertice(g: Grafo, etiqueta) -> Grafo
    // pre:  etiqueta no es null, etiqueta no pertenece a g y g no esta lleno
    // post: etiqueta pertenece a g, sin aristas, y su numero es la cantidad de vertices
    //       que tenia g antes de agregarlo; cantidadVertices(g) aumenta en 1
    void agregarVertice(String etiqueta);

    // agregarArista(g: Grafo, v1, v2) -> Grafo
    // pre:  v1 y v2 pertenecen a g, y v1 es distinto de v2
    // post: existeArista(g, v1, v2) y existeArista(g, v2, v1) devuelven true; si la arista
    //       ya existia, g queda igual
    void agregarArista(String v1, String v2);

    // existeArista(g: Grafo, v1, v2) -> boolean
    // pre:  v1 y v2 pertenecen a g
    // post: devuelve true si hay una arista entre v1 y v2; g no se modifica
    boolean existeArista(String v1, String v2);

    // vecinos(g: Grafo, v) -> Lista
    // pre:  v pertenece a g
    // post: devuelve una lista con las etiquetas de los vertices adyacentes a v (el
    //       "conjunto de vertices" del enunciado): cada una aparece una sola vez y estan
    //       ordenadas por numero; g no se modifica
    ListaDinamica vecinos(String v);

    // cantidadVertices(g: Grafo) -> entero
    // post: devuelve la cantidad de vertices de g
    int cantidadVertices();

    // ---- auxiliares: permiten revisar las precondiciones desde afuera ----

    // existeVertice(g: Grafo, etiqueta) -> boolean
    // post: devuelve true si etiqueta pertenece a g; g no se modifica
    boolean existeVertice(String etiqueta);

    // esLleno(g: Grafo) -> boolean
    // post: devuelve true si g ya tiene n vertices, la capacidad que se le dio en crear(n)
    boolean esLleno();

    // ---- auxiliares: numeros de los vertices ----

    // numeroDe(g: Grafo, etiqueta) -> entero
    // pre:  etiqueta pertenece a g
    // post: devuelve el numero del vertice etiqueta, entre 0 y cantidadVertices(g) - 1
    int numeroDe(String etiqueta);

    // etiquetaDe(g: Grafo, i: entero) -> etiqueta
    // pre:  0 <= i < cantidadVertices(g)
    // post: devuelve la etiqueta del vertice numero i
    String etiquetaDe(int i);

    // sonAdyacentes(g: Grafo, i: entero, j: entero) -> boolean
    // pre:  0 <= i < cantidadVertices(g) y 0 <= j < cantidadVertices(g)
    // post: devuelve lo mismo que existeArista(g, etiquetaDe(g, i), etiquetaDe(g, j))
    boolean sonAdyacentes(int i, int j);
}
