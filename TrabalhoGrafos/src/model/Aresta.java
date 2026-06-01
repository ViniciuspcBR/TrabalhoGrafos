package model;

public class Aresta {
    private String origem;  // código do nó de origem, ex: "A"
    private String destino; // código do nó de destino, ex: "B"
    private int peso;       // distância em km

    public Aresta(String origem, String destino, int peso) {
        this.origem  = origem;
        this.destino = destino;
        this.peso    = peso;
    }

    public String getOrigem()  { return origem; }
    public String getDestino() { return destino; }
    public int getPeso()       { return peso; }

    @Override
    public String toString() {
        return origem + " -> " + destino + " [" + peso + " km]";
    }
}