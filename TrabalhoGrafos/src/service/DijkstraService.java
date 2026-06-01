package service;

import model.Aresta;
import model.Grafo;
import model.No;

import java.util.*;

public class DijkstraService {

    // Classe interna que guarda o resultado
    public static class Resultado {
        public final List<String> caminho;       // ex: ["A", "B", "C", "G"]
        public final int distanciaTotal;          // ex: 43

        public Resultado(List<String> caminho, int distanciaTotal) {
            this.caminho        = caminho;
            this.distanciaTotal = distanciaTotal;
        }
    }

    public Resultado calcular(Grafo grafo, String origem, String destino) {

        // distancia["A"] = menor distância conhecida até A
        Map<String, Integer> distancia = new HashMap<>();

        // anterior["B"] = "A" significa que chegamos em B vindo de A
        // isso permite reconstruir o caminho no final
        Map<String, String> anterior = new HashMap<>();

        // nós que já foram visitados (distância definitiva)
        Set<String> visitados = new HashSet<>();

        // inicializa tudo com infinito
        for (No no : grafo.getNos()) {
            distancia.put(no.getCodigo(), Integer.MAX_VALUE);
            anterior.put(no.getCodigo(), null);
        }

        // distância da origem para ela mesma é 0
        distancia.put(origem, 0);

        // fila de prioridade: sempre processa o nó com menor distância
        // int[] = {distancia, indice do nó na lista}
        PriorityQueue<int[]> fila = new PriorityQueue<>(
                Comparator.comparingInt(a -> a[0])
        );

        // monta um índice código -> posição na lista de nós
        List<String> codigos = new ArrayList<>();
        for (No no : grafo.getNos()) codigos.add(no.getCodigo());

        fila.offer(new int[]{0, codigos.indexOf(origem)});

        while (!fila.isEmpty()) {

            int[] atual       = fila.poll();
            int distAtual     = atual[0];
            String noAtual    = codigos.get(atual[1]);

            // se já visitamos, ignora
            if (visitados.contains(noAtual)) continue;
            visitados.add(noAtual);

            // chegou no destino, pode parar
            if (noAtual.equals(destino)) break;

            // explora todos os vizinhos do nó atual
            for (Aresta aresta : grafo.getArestasDe(noAtual)) {
                String vizinho    = aresta.getDestino();
                int novaDistancia = distAtual + aresta.getPeso();

                // encontrou caminho mais curto para esse vizinho?
                if (novaDistancia < distancia.getOrDefault(vizinho, Integer.MAX_VALUE)) {
                    distancia.put(vizinho, novaDistancia);
                    anterior.put(vizinho, noAtual);

                    int idx = codigos.indexOf(vizinho);
                    if (idx >= 0) fila.offer(new int[]{novaDistancia, idx});
                }
            }
        }

        // sem caminho encontrado
        if (distancia.getOrDefault(destino, Integer.MAX_VALUE) == Integer.MAX_VALUE) {
            return null;
        }

        // reconstrói o caminho de trás para frente usando o mapa "anterior"
        List<String> caminho = new ArrayList<>();
        String passo = destino;
        while (passo != null) {
            caminho.add(0, passo); // adiciona no início
            passo = anterior.get(passo);
        }

        return new Resultado(caminho, distancia.get(destino));
    }
}