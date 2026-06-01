package model;

import java.util.ArrayList;
import java.util.List;

public class Grafo {
    private List<No>     nos;
    private List<Aresta> arestas;

    public Grafo() {
        this.nos     = new ArrayList<>();
        this.arestas = new ArrayList<>();
    }

    // Adiciona nó apenas se ainda não existir
    public void adicionarNo(No no) {
        boolean jaExiste = nos.stream()
                .anyMatch(n -> n.getCodigo().equals(no.getCodigo()));
        if (!jaExiste) {
            nos.add(no);
        }
    }

    public void adicionarAresta(Aresta aresta) {
        arestas.add(aresta);
    }

    // Retorna todas as arestas que partem de um nó específico
    // O Dijkstra vai usar isso para explorar os vizinhos
    public List<Aresta> getArestasDe(String codigoOrigem) {
        List<Aresta> resultado = new ArrayList<>();
        for (Aresta a : arestas) {
            if (a.getOrigem().equals(codigoOrigem)) {
                resultado.add(a);
            }
        }
        return resultado;
    }

    // Busca um nó pelo código
    public No buscarNo(String codigo) {
        return nos.stream()
                .filter(n -> n.getCodigo().equals(codigo))
                .findFirst()
                .orElse(null);
    }

    // Soma todos os pesos — usado para validar o SP do header
    public long calcularSomaPesos() {
        return arestas.stream().mapToLong(Aresta::getPeso).sum();
    }

    public List<No>     getNos()     { return nos; }
    public List<Aresta> getArestas() { return arestas; }
}