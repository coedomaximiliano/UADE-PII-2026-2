// TP Integrador - Algoritmos y Estructuras de Datos II
// Pedro Stella - Bautista Chavarri

/**
 * Demo del TP Integrador: arma el grafo de ejemplo, muestra su matriz de adyacencia, los
 * recorridos de la Parte 3 y los metodos de la Parte 4, y despues verifica todo: cada linea
 * muestra lo obtenido, lo esperado y OK o ERROR. Al final se cuentan las verificaciones.
 */
public class Main {

    private static final String SIN_EXCEPCION = "(no lanzo excepcion)";

    private static int cantidadOk = 0;
    private static int cantidadError = 0;

    public static void main(String[] args) {
        Grafo ejemplo = grafoDeEjemplo();

        System.out.println("=== Grafo de ejemplo: ciudades unidas por rutas directas ===");
        imprimirGrafo(ejemplo);

        System.out.println();
        System.out.println("=== Parte 3: recorridos desde Buenos Aires ===");
        System.out.println("bfs:                      " + MetodosGrafo.bfs(ejemplo, "Buenos Aires"));
        System.out.println("dfs (recursivo):          " + MetodosGrafo.dfs(ejemplo, "Buenos Aires"));
        System.out.println("dfsIterativo (con Pila):  " + MetodosGrafo.dfsIterativo(ejemplo, "Buenos Aires"));
        System.out.println("dfsIterativoSinInvertir:  " + MetodosGrafo.dfsIterativoSinInvertir(ejemplo, "Buenos Aires"));

        System.out.println();
        System.out.println("=== Parte 4: utilizacion ===");
        mostrarConectados(ejemplo, "Buenos Aires", "Mendoza");
        mostrarConectados(ejemplo, "Mar del Plata", "Mendoza");
        mostrarConectados(ejemplo, "Buenos Aires", "Ushuaia");
        mostrarConectados(ejemplo, "Ushuaia", "Rio Grande");
        System.out.println("componentesConexas: " + MetodosGrafo.componentesConexas(ejemplo));
        mostrarCamino(ejemplo, "Buenos Aires", "Mendoza");
        mostrarCamino(ejemplo, "La Plata", "Mendoza");
        mostrarCamino(ejemplo, "Mendoza", "Mar del Plata");
        mostrarCamino(ejemplo, "Buenos Aires", "Ushuaia");
        mostrarCamino(ejemplo, "Ushuaia", "Rio Grande");

        partes1y2Operaciones();
        precondiciones();
        verificacionEjemplo();
        parte3Verificacion();
        parte4Verificacion();
        casosBorde();

        System.out.println();
        System.out.println("Verificaciones: " + cantidadOk + " OK, " + cantidadError + " con error");
    }

    // el grafo de ejemplo de las Partes 3 y 4: seis ciudades del continente y dos de Tierra
    // del Fuego, que en este ejemplo solo tienen ruta entre ellas (otra componente conexa)
    private static Grafo grafoDeEjemplo() {
        Grafo g = new GrafoMatrizAdyacencia(8);
        String[] ciudades = {"Buenos Aires", "La Plata", "Rosario", "Cordoba",
                "Mendoza", "Mar del Plata", "Ushuaia", "Rio Grande"};
        for (int i = 0; i < ciudades.length; i++) {
            g.agregarVertice(ciudades[i]);
        }
        g.agregarArista("Buenos Aires", "La Plata");
        g.agregarArista("Buenos Aires", "Rosario");
        g.agregarArista("Buenos Aires", "Cordoba");
        g.agregarArista("Buenos Aires", "Mar del Plata");
        g.agregarArista("La Plata", "Mar del Plata");
        g.agregarArista("Rosario", "Cordoba");
        g.agregarArista("Cordoba", "Mendoza");
        g.agregarArista("Ushuaia", "Rio Grande");
        return g;
    }

    private static void partes1y2Operaciones() {
        System.out.println();
        System.out.println("=== Partes 1 y 2: operaciones del TDA Grafo ===");
        Grafo g = new GrafoMatrizAdyacencia(3);
        verificar("cantidadVertices() de un grafo recien creado", g.cantidadVertices(), 0);
        verificar("esLleno()", g.esLleno(), false);
        verificar("existeVertice(A)", g.existeVertice("A"), false);

        g.agregarVertice("A");
        g.agregarVertice("B");
        verificar("agregarVertice(A), agregarVertice(B), cantidadVertices()", g.cantidadVertices(), 2);
        verificar("existeVertice(A)", g.existeVertice("A"), true);
        verificar("numeroDe(A), el primero que se agrego", g.numeroDe("A"), 0);
        verificar("numeroDe(B)", g.numeroDe("B"), 1);
        verificar("etiquetaDe(1)", g.etiquetaDe(1), "B");
        verificar("existeArista(A, B) sin aristas", g.existeArista("A", "B"), false);
        verificar("vecinos(A) sin aristas", g.vecinos("A").toString(), "[]");
        verificar("esLleno() con 2 de 3", g.esLleno(), false);

        g.agregarVertice("C");
        verificar("agregarVertice(C), esLleno()", g.esLleno(), true);
        verificar("etiquetaDe(2)", g.etiquetaDe(2), "C");

        g.agregarArista("A", "B");
        verificar("agregarArista(A, B), existeArista(A, B)", g.existeArista("A", "B"), true);
        verificar("existeArista(B, A), no dirigido", g.existeArista("B", "A"), true);
        verificar("sonAdyacentes(0, 1)", g.sonAdyacentes(0, 1), true);
        verificar("sonAdyacentes(1, 0), la matriz es simetrica", g.sonAdyacentes(1, 0), true);
        verificar("existeArista(A, C)", g.existeArista("A", "C"), false);
        verificar("vecinos(A)", g.vecinos("A").toString(), "[B]");
        verificar("vecinos(B)", g.vecinos("B").toString(), "[A]");
        verificar("vecinos(C)", g.vecinos("C").toString(), "[]");

        g.agregarArista("B", "A");
        verificar("agregarArista(B, A) repetida, vecinos(A) queda igual", g.vecinos("A").toString(), "[B]");

        g.agregarArista("C", "A");
        verificar("agregarArista(C, A), vecinos(A) ordenados por numero", g.vecinos("A").toString(), "[B, C]");
        verificar("vecinos(C)", g.vecinos("C").toString(), "[A]");
        verificar("existeArista(A, A), no hay lazos", g.existeArista("A", "A"), false);
        verificar("sonAdyacentes(2, 2)", g.sonAdyacentes(2, 2), false);
        verificar("cantidadVertices() no cambia al agregar aristas", g.cantidadVertices(), 3);
    }

    // cada precondicion sin cumplir lanza una excepcion con un mensaje claro (Clase 1, diap. 27)
    private static void precondiciones() {
        System.out.println();
        System.out.println("=== Precondiciones: cada una sin cumplir lanza una excepcion ===");
        String error = SIN_EXCEPCION;
        try {
            new GrafoMatrizAdyacencia(0);
        } catch (RuntimeException e) {
            error = e.getMessage();
        }
        verificar("crear(0) lanza", error, "crear(): la capacidad tiene que ser mayor que 0 -> 0");

        Grafo g = new GrafoMatrizAdyacencia(3);
        g.agregarVertice("A");
        g.agregarVertice("B");

        error = SIN_EXCEPCION;
        try {
            g.etiquetaDe(2);
        } catch (RuntimeException e) {
            error = e.getMessage();
        }
        verificar("etiquetaDe(2) con 2 vertices (la capacidad es 3) lanza", error,
                "etiquetaDe(): no hay ningun vertice con el numero 2");

        error = SIN_EXCEPCION;
        try {
            g.agregarVertice("A");
        } catch (RuntimeException e) {
            error = e.getMessage();
        }
        verificar("agregarVertice(A) repetido lanza", error, "agregarVertice(): la etiqueta ya existe -> A");

        error = SIN_EXCEPCION;
        try {
            g.agregarVertice(null);
        } catch (RuntimeException e) {
            error = e.getMessage();
        }
        verificar("agregarVertice(null) lanza", error, "agregarVertice(): la etiqueta no puede ser null");
        verificar("despues de los dos errores, cantidadVertices()", g.cantidadVertices(), 2);

        g.agregarVertice("C");
        error = SIN_EXCEPCION;
        try {
            g.agregarVertice("D");
        } catch (RuntimeException e) {
            error = e.getMessage();
        }
        verificar("agregarVertice(D) con el grafo lleno lanza", error, "agregarVertice(): el grafo esta lleno -> D");
        verificar("existeVertice(D)", g.existeVertice("D"), false);

        error = SIN_EXCEPCION;
        try {
            g.agregarArista("A", "Z");
        } catch (RuntimeException e) {
            error = e.getMessage();
        }
        verificar("agregarArista(A, Z) con Z inexistente lanza", error, "agregarArista(): el vertice no existe -> Z");

        error = SIN_EXCEPCION;
        try {
            g.agregarArista("A", "A");
        } catch (RuntimeException e) {
            error = e.getMessage();
        }
        verificar("agregarArista(A, A) lanza", error, "agregarArista(): una arista une dos vertices distintos -> A");
        verificar("despues de los dos errores, vecinos(A)", g.vecinos("A").toString(), "[]");

        error = SIN_EXCEPCION;
        try {
            g.existeArista("Z", "A");
        } catch (RuntimeException e) {
            error = e.getMessage();
        }
        verificar("existeArista(Z, A) lanza", error, "existeArista(): el vertice no existe -> Z");

        error = SIN_EXCEPCION;
        try {
            g.vecinos("Z");
        } catch (RuntimeException e) {
            error = e.getMessage();
        }
        verificar("vecinos(Z) lanza", error, "vecinos(): el vertice no existe -> Z");

        error = SIN_EXCEPCION;
        try {
            g.numeroDe("Z");
        } catch (RuntimeException e) {
            error = e.getMessage();
        }
        verificar("numeroDe(Z) lanza", error, "numeroDe(): el vertice no existe -> Z");

        error = SIN_EXCEPCION;
        try {
            g.etiquetaDe(-1);
        } catch (RuntimeException e) {
            error = e.getMessage();
        }
        verificar("etiquetaDe(-1) lanza", error, "etiquetaDe(): no hay ningun vertice con el numero -1");

        error = SIN_EXCEPCION;
        try {
            g.sonAdyacentes(0, 5);
        } catch (RuntimeException e) {
            error = e.getMessage();
        }
        verificar("sonAdyacentes(0, 5) lanza", error, "sonAdyacentes(): no hay ningun vertice con el numero 5");

        error = SIN_EXCEPCION;
        try {
            MetodosGrafo.bfs(g, "Z");
        } catch (RuntimeException e) {
            error = e.getMessage();
        }
        verificar("bfs(g, Z) lanza", error, "numeroDe(): el vertice no existe -> Z");

        error = SIN_EXCEPCION;
        try {
            MetodosGrafo.caminoMasCorto(g, "A", "Z");
        } catch (RuntimeException e) {
            error = e.getMessage();
        }
        verificar("caminoMasCorto(g, A, Z) lanza", error, "numeroDe(): el vertice no existe -> Z");
    }

    private static void verificacionEjemplo() {
        System.out.println();
        System.out.println("=== Grafo de ejemplo: verificacion ===");
        Grafo g = grafoDeEjemplo();
        verificar("cantidadVertices()", g.cantidadVertices(), 8);
        verificar("esLleno()", g.esLleno(), true);
        verificar("numeroDe(Mendoza)", g.numeroDe("Mendoza"), 4);
        verificar("etiquetaDe(6)", g.etiquetaDe(6), "Ushuaia");
        verificar("vecinos(Buenos Aires)", g.vecinos("Buenos Aires").toString(),
                "[La Plata, Rosario, Cordoba, Mar del Plata]");
        verificar("vecinos(Cordoba)", g.vecinos("Cordoba").toString(), "[Buenos Aires, Rosario, Mendoza]");
        verificar("vecinos(Mendoza)", g.vecinos("Mendoza").toString(), "[Cordoba]");
        verificar("vecinos(Ushuaia)", g.vecinos("Ushuaia").toString(), "[Rio Grande]");
        verificar("existeArista(Cordoba, Buenos Aires)", g.existeArista("Cordoba", "Buenos Aires"), true);
        verificar("existeArista(La Plata, Rosario)", g.existeArista("La Plata", "Rosario"), false);
        verificar("existeArista(Ushuaia, Buenos Aires)", g.existeArista("Ushuaia", "Buenos Aires"), false);
        verificar("la matriz es simetrica", esSimetrica(g), true);
        verificar("la diagonal esta toda en false", diagonalVacia(g), true);
        verificar("cantidad de aristas", cantidadAristas(g), 8);
    }

    private static void parte3Verificacion() {
        System.out.println();
        System.out.println("=== Parte 3: verificacion de los recorridos ===");
        Grafo g = grafoDeEjemplo();
        String huella = huellaMatriz(g);
        verificar("bfs(Buenos Aires)", MetodosGrafo.bfs(g, "Buenos Aires").toString(),
                "[Buenos Aires, La Plata, Rosario, Cordoba, Mar del Plata, Mendoza]");
        verificar("dfs(Buenos Aires)", MetodosGrafo.dfs(g, "Buenos Aires").toString(),
                "[Buenos Aires, La Plata, Mar del Plata, Rosario, Cordoba, Mendoza]");
        verificar("dfsIterativo(Buenos Aires) da lo mismo que dfs",
                MetodosGrafo.dfsIterativo(g, "Buenos Aires").toString(),
                MetodosGrafo.dfs(g, "Buenos Aires").toString());
        verificar("dfsIterativoSinInvertir(Buenos Aires) da otro orden",
                MetodosGrafo.dfsIterativoSinInvertir(g, "Buenos Aires").toString(),
                "[Buenos Aires, Mar del Plata, La Plata, Cordoba, Mendoza, Rosario]");
        verificar("bfs(Mendoza)", MetodosGrafo.bfs(g, "Mendoza").toString(),
                "[Mendoza, Cordoba, Buenos Aires, Rosario, La Plata, Mar del Plata]");
        verificar("dfs(Mendoza)", MetodosGrafo.dfs(g, "Mendoza").toString(),
                "[Mendoza, Cordoba, Buenos Aires, La Plata, Mar del Plata, Rosario]");
        verificar("dfsIterativo(Mendoza)", MetodosGrafo.dfsIterativo(g, "Mendoza").toString(),
                "[Mendoza, Cordoba, Buenos Aires, La Plata, Mar del Plata, Rosario]");
        verificar("bfs(Ushuaia), solo su componente", MetodosGrafo.bfs(g, "Ushuaia").toString(),
                "[Ushuaia, Rio Grande]");
        verificar("dfs(Rio Grande)", MetodosGrafo.dfs(g, "Rio Grande").toString(), "[Rio Grande, Ushuaia]");
        verificar("bfs(Buenos Aires) no llega a Tierra del Fuego: cantidad",
                MetodosGrafo.bfs(g, "Buenos Aires").cantidad(), 6);
        verificar("los recorridos no modifican el grafo", huellaMatriz(g), huella);
    }

    private static void parte4Verificacion() {
        System.out.println();
        System.out.println("=== Parte 4: verificacion de estanConectados, componentesConexas y caminoMasCorto ===");
        Grafo g = grafoDeEjemplo();
        String huella = huellaMatriz(g);
        verificar("estanConectados(Buenos Aires, Mendoza)", MetodosGrafo.estanConectados(g, "Buenos Aires", "Mendoza"), true);
        verificar("estanConectados(Mar del Plata, Mendoza)", MetodosGrafo.estanConectados(g, "Mar del Plata", "Mendoza"), true);
        verificar("estanConectados(Mendoza, Mar del Plata)", MetodosGrafo.estanConectados(g, "Mendoza", "Mar del Plata"), true);
        verificar("estanConectados(Buenos Aires, Ushuaia)", MetodosGrafo.estanConectados(g, "Buenos Aires", "Ushuaia"), false);
        verificar("estanConectados(Rio Grande, La Plata)", MetodosGrafo.estanConectados(g, "Rio Grande", "La Plata"), false);
        verificar("estanConectados(Ushuaia, Rio Grande)", MetodosGrafo.estanConectados(g, "Ushuaia", "Rio Grande"), true);
        verificar("estanConectados(Rosario, Rosario)", MetodosGrafo.estanConectados(g, "Rosario", "Rosario"), true);

        verificar("componentesConexas()", MetodosGrafo.componentesConexas(g), 2);

        verificar("caminoMasCorto(Buenos Aires, Mendoza), por Cordoba", MetodosGrafo.caminoMasCorto(g, "Buenos Aires", "Mendoza"), 2);
        verificar("caminoMasCorto(Mendoza, Buenos Aires)", MetodosGrafo.caminoMasCorto(g, "Mendoza", "Buenos Aires"), 2);
        verificar("caminoMasCorto(La Plata, Mendoza)", MetodosGrafo.caminoMasCorto(g, "La Plata", "Mendoza"), 3);
        verificar("caminoMasCorto(Mendoza, Mar del Plata)", MetodosGrafo.caminoMasCorto(g, "Mendoza", "Mar del Plata"), 3);
        verificar("caminoMasCorto(Mar del Plata, Rosario)", MetodosGrafo.caminoMasCorto(g, "Mar del Plata", "Rosario"), 2);
        verificar("caminoMasCorto(La Plata, Mar del Plata)", MetodosGrafo.caminoMasCorto(g, "La Plata", "Mar del Plata"), 1);
        verificar("caminoMasCorto(Buenos Aires, Ushuaia), no hay camino", MetodosGrafo.caminoMasCorto(g, "Buenos Aires", "Ushuaia"), -1);
        verificar("caminoMasCorto(Rio Grande, Mendoza), no hay camino", MetodosGrafo.caminoMasCorto(g, "Rio Grande", "Mendoza"), -1);
        verificar("caminoMasCorto(Ushuaia, Rio Grande)", MetodosGrafo.caminoMasCorto(g, "Ushuaia", "Rio Grande"), 1);
        verificar("caminoMasCorto(Rio Grande, Rio Grande)", MetodosGrafo.caminoMasCorto(g, "Rio Grande", "Rio Grande"), 0);
        verificar("los metodos no modifican el grafo", huellaMatriz(g), huella);
    }

    private static void casosBorde() {
        System.out.println();
        System.out.println("=== Casos borde ===");
        Grafo vacio = new GrafoMatrizAdyacencia(5);
        verificar("componentesConexas() de un grafo sin vertices", MetodosGrafo.componentesConexas(vacio), 0);

        Grafo uno = new GrafoMatrizAdyacencia(1);
        uno.agregarVertice("Solo");
        verificar("un solo vertice: bfs(Solo)", MetodosGrafo.bfs(uno, "Solo").toString(), "[Solo]");
        verificar("un solo vertice: dfs(Solo)", MetodosGrafo.dfs(uno, "Solo").toString(), "[Solo]");
        verificar("un solo vertice: dfsIterativo(Solo)", MetodosGrafo.dfsIterativo(uno, "Solo").toString(), "[Solo]");
        verificar("un solo vertice: componentesConexas()", MetodosGrafo.componentesConexas(uno), 1);
        verificar("un solo vertice: caminoMasCorto(Solo, Solo)", MetodosGrafo.caminoMasCorto(uno, "Solo", "Solo"), 0);
        verificar("un solo vertice: estanConectados(Solo, Solo)", MetodosGrafo.estanConectados(uno, "Solo", "Solo"), true);

        Grafo aislados = new GrafoMatrizAdyacencia(4);
        aislados.agregarVertice("A");
        aislados.agregarVertice("B");
        aislados.agregarVertice("C");
        aislados.agregarVertice("D");
        verificar("cuatro vertices sin aristas: componentesConexas()", MetodosGrafo.componentesConexas(aislados), 4);
        verificar("sin aristas: bfs(A)", MetodosGrafo.bfs(aislados, "A").toString(), "[A]");
        verificar("sin aristas: dfs(C)", MetodosGrafo.dfs(aislados, "C").toString(), "[C]");
        verificar("sin aristas: estanConectados(A, B)", MetodosGrafo.estanConectados(aislados, "A", "B"), false);
        verificar("sin aristas: caminoMasCorto(A, D)", MetodosGrafo.caminoMasCorto(aislados, "A", "D"), -1);

        // completo de 5 vertices: todos contra todos
        Grafo completo = completo(new String[] {"A", "B", "C", "D", "E"});
        verificar("completo K5: bfs(A)", MetodosGrafo.bfs(completo, "A").toString(), "[A, B, C, D, E]");
        verificar("completo K5: dfs(A)", MetodosGrafo.dfs(completo, "A").toString(), "[A, B, C, D, E]");
        verificar("completo K5: dfsIterativo(A)", MetodosGrafo.dfsIterativo(completo, "A").toString(), "[A, B, C, D, E]");
        verificar("completo K5: dfsIterativoSinInvertir(A), al reves",
                MetodosGrafo.dfsIterativoSinInvertir(completo, "A").toString(), "[A, E, D, C, B]");
        verificar("completo K5: bfs(C)", MetodosGrafo.bfs(completo, "C").toString(), "[C, A, B, D, E]");
        verificar("completo K5: dfs(C)", MetodosGrafo.dfs(completo, "C").toString(), "[C, A, B, D, E]");
        verificar("completo K5: caminoMasCorto(B, E)", MetodosGrafo.caminoMasCorto(completo, "B", "E"), 1);
        verificar("completo K5: componentesConexas()", MetodosGrafo.componentesConexas(completo), 1);

        // camino V1 - V2 - V3 - V4 - V5 - V6
        Grafo camino = new GrafoMatrizAdyacencia(6);
        for (int i = 1; i <= 6; i++) {
            camino.agregarVertice("V" + i);
        }
        for (int i = 1; i < 6; i++) {
            camino.agregarArista("V" + i, "V" + (i + 1));
        }
        verificar("camino de 6: caminoMasCorto(V1, V6)", MetodosGrafo.caminoMasCorto(camino, "V1", "V6"), 5);
        verificar("camino de 6: caminoMasCorto(V6, V1)", MetodosGrafo.caminoMasCorto(camino, "V6", "V1"), 5);
        verificar("camino de 6: bfs(V3)", MetodosGrafo.bfs(camino, "V3").toString(), "[V3, V2, V4, V1, V5, V6]");
        verificar("camino de 6: dfs(V3)", MetodosGrafo.dfs(camino, "V3").toString(), "[V3, V2, V1, V4, V5, V6]");
        verificar("camino de 6: dfsIterativo(V3)", MetodosGrafo.dfsIterativo(camino, "V3").toString(), "[V3, V2, V1, V4, V5, V6]");
        verificar("camino de 6: componentesConexas()", MetodosGrafo.componentesConexas(camino), 1);

        // completo de 30 vertices: es el que mas apila, prueba que n * n alcanza para la Pila
        String[] treinta = new String[30];
        for (int i = 0; i < 30; i++) {
            treinta[i] = "C" + i;
        }
        Grafo grande = completo(treinta);
        verificar("completo K30: dfsIterativo(C0) visita los 30", MetodosGrafo.dfsIterativo(grande, "C0").cantidad(), 30);
        verificar("completo K30: dfsIterativoSinInvertir(C0) visita los 30",
                MetodosGrafo.dfsIterativoSinInvertir(grande, "C0").cantidad(), 30);
        verificar("completo K30: dfsIterativo da lo mismo que dfs",
                MetodosGrafo.dfsIterativo(grande, "C17").toString(), MetodosGrafo.dfs(grande, "C17").toString());
        verificar("completo K30: caminoMasCorto(C0, C29)", MetodosGrafo.caminoMasCorto(grande, "C0", "C29"), 1);
    }

    // ---------- Auxiliares ----------

    private static void mostrarConectados(Grafo g, String v1, String v2) {
        System.out.println("estanConectados(" + v1 + ", " + v2 + "): "
                + MetodosGrafo.estanConectados(g, v1, v2));
    }

    private static void mostrarCamino(Grafo g, String origen, String destino) {
        int aristas = MetodosGrafo.caminoMasCorto(g, origen, destino);
        String nota = "";
        if (aristas == -1) {
            nota = "  (no hay camino)";
        }
        System.out.println("caminoMasCorto(" + origen + ", " + destino + "): " + aristas + nota);
    }

    // arma un grafo completo con esas etiquetas: hay una arista entre cada par de vertices
    private static Grafo completo(String[] etiquetas) {
        Grafo g = new GrafoMatrizAdyacencia(etiquetas.length);
        for (int i = 0; i < etiquetas.length; i++) {
            g.agregarVertice(etiquetas[i]);
        }
        for (int i = 0; i < etiquetas.length; i++) {
            for (int j = i + 1; j < etiquetas.length; j++) {
                g.agregarArista(etiquetas[i], etiquetas[j]);
            }
        }
        return g;
    }

    // imprime los vertices con su numero y sus vecinos, las aristas y la matriz de
    // adyacencia, todo a traves de las operaciones del TDA
    private static void imprimirGrafo(Grafo g) {
        int n = g.cantidadVertices();
        System.out.println("Vertices (numero: etiqueta -> vecinos):");
        for (int i = 0; i < n; i++) {
            System.out.println("  " + i + ": " + rellenar(g.etiquetaDe(i), 14) + "-> "
                    + g.vecinos(g.etiquetaDe(i)));
        }
        System.out.println("Aristas:");
        for (int i = 0; i < n; i++) {
            for (int j = i + 1; j < n; j++) {
                if (g.sonAdyacentes(i, j)) {
                    System.out.println("  " + g.etiquetaDe(i) + " - " + g.etiquetaDe(j));
                }
            }
        }
        System.out.println("Matriz de adyacencia (1 = hay arista):");
        String encabezado = "     " + rellenar("", 14);
        for (int j = 0; j < n; j++) {
            encabezado = encabezado + " " + j;
        }
        System.out.println(encabezado);
        for (int i = 0; i < n; i++) {
            String fila = "  " + i + ": " + rellenar(g.etiquetaDe(i), 14);
            for (int j = 0; j < n; j++) {
                if (g.sonAdyacentes(i, j)) {
                    fila = fila + " 1";
                } else {
                    fila = fila + " 0";
                }
            }
            System.out.println(fila);
        }
    }

    // todas las casillas de la matriz en un texto, para comparar antes y despues
    private static String huellaMatriz(Grafo g) {
        String texto = "";
        int n = g.cantidadVertices();
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                if (g.sonAdyacentes(i, j)) {
                    texto = texto + "1";
                } else {
                    texto = texto + "0";
                }
            }
            texto = texto + "/";
        }
        return texto;
    }

    private static boolean esSimetrica(Grafo g) {
        int n = g.cantidadVertices();
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                if (g.sonAdyacentes(i, j) != g.sonAdyacentes(j, i)) {
                    return false;
                }
            }
        }
        return true;
    }

    private static boolean diagonalVacia(Grafo g) {
        for (int i = 0; i < g.cantidadVertices(); i++) {
            if (g.sonAdyacentes(i, i)) {
                return false;
            }
        }
        return true;
    }

    // cada arista aparece dos veces en la matriz; contando solo arriba de la diagonal,
    // cada una se cuenta una vez
    private static int cantidadAristas(Grafo g) {
        int n = g.cantidadVertices();
        int aristas = 0;
        for (int i = 0; i < n; i++) {
            for (int j = i + 1; j < n; j++) {
                if (g.sonAdyacentes(i, j)) {
                    aristas++;
                }
            }
        }
        return aristas;
    }

    private static String rellenar(String texto, int ancho) {
        String resultado = texto;
        while (resultado.length() < ancho) {
            resultado = resultado + " ";
        }
        return resultado;
    }

    // imprime "operacion: obtenido  (esperado ...)" con OK o ERROR, y lo cuenta
    private static void verificar(String operacion, String obtenido, String esperado) {
        String marca = "OK";
        if (obtenido.equals(esperado)) {
            cantidadOk++;
        } else {
            marca = "ERROR";
            cantidadError++;
        }
        System.out.println(operacion + ": " + obtenido + "  (esperado " + esperado + ")  " + marca);
    }

    private static void verificar(String operacion, int obtenido, int esperado) {
        verificar(operacion, "" + obtenido, "" + esperado);
    }

    private static void verificar(String operacion, boolean obtenido, boolean esperado) {
        verificar(operacion, "" + obtenido, "" + esperado);
    }
}
