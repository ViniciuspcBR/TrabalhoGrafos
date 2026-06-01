package service;

import model.Aresta;
import model.Grafo;
import model.No;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class LeitorRota {

    public Grafo ler(File arquivo) throws Exception {

        // Lê todas as linhas ignorando linhas em branco
        List<String> todasLinhas = Files.readAllLines(Paths.get(arquivo.getPath()));
        List<String> linhas = new ArrayList<>();
        for (String l : todasLinhas) {
            if (!l.trim().isEmpty()) linhas.add(l.trim());
        }

        if (linhas.isEmpty()) {
            throw new Exception("Arquivo vazio: " + arquivo.getName());
        }

        // ── 1. HEADER ──────────────────────────────────────────
        String header = linhas.get(0);

        if (!header.startsWith("00")) {
            throw new Exception("Header inválido: deve começar com '00'.");
        }

        // Teste 1.8 — header maior que o permitido (00 + 2 + até 5 = 9 chars max)
        if (header.length() < 5 || header.length() > 9) {
            throw new Exception("Header inválido: tamanho fora do esperado.");
        }

        // Teste 1.6 — NN deve ser numérico
        String nnStr = header.substring(2, 4);
        int totalNos;
        try {
            totalNos = Integer.parseInt(nnStr);
        } catch (NumberFormatException e) {
            throw new Exception("Número total de nós inválido. Encontrado: '" + nnStr + "'");
        }

        if (totalNos <= 0) {
            throw new Exception("Número total de nós inválido: deve ser maior que zero.");
        }

        // Teste 1.7 — SP deve ser numérico
        String spStr = header.substring(4);
        long somaPesosHeader;
        try {
            somaPesosHeader = Long.parseLong(spStr);
        } catch (NumberFormatException e) {
            throw new Exception("Soma dos pesos inválida no header. Encontrado: '" + spStr + "'");
        }

        // ── 2. TRAILER ─────────────────────────────────────────
        String trailer = linhas.get(linhas.size() - 1);

        if (!trailer.startsWith("09")) {
            throw new Exception("Trailer inválido: última linha deve começar com '09'.");
        }

        // Formato: 09RC=N;RP=N;P
        int rcTrailer, rpTrailer;
        long pTrailer;
        try {
            String conteudo = trailer.substring(2); // remove o "09"
            String[] partes = conteudo.split(";");  // ["RC=2", "RP=2", "35"]

            rcTrailer = Integer.parseInt(partes[0].split("=")[1]);
            rpTrailer = Integer.parseInt(partes[1].split("=")[1]);
            pTrailer  = Long.parseLong(partes[2]);
        } catch (Exception e) {
            throw new Exception("Trailer inválido. Formato esperado: 09RC=N;RP=N;P");
        }

        // ── 3. SEPARA LINHAS DE CONEXÃO E PESO ─────────────────
        List<String> linhasConexao = new ArrayList<>();
        List<String> linhasPeso    = new ArrayList<>();

        for (int i = 1; i < linhas.size() - 1; i++) {
            String linha = linhas.get(i);
            if (linha.startsWith("01")) {
                linhasConexao.add(linha);
            } else if (linha.startsWith("02")) {
                linhasPeso.add(linha);
            } else {
                throw new Exception("Linha com identificador desconhecido: '" + linha + "'");
            }
        }

        // Teste 1.9 — deve ter pelo menos uma conexão
        if (linhasConexao.isEmpty()) {
            throw new Exception("Resumo de conexões inválido: nenhuma linha '01' encontrada.");
        }

        // Teste 2.0 — RC do trailer bate com a quantidade real de conexões
        if (linhasConexao.size() != rcTrailer) {
            throw new Exception(
                    "Número de linhas do Resumo de Conexão diferente do Trailer.\n" +
                            "Trailer indica RC=" + rcTrailer +
                            ", mas foram encontradas " + linhasConexao.size() + " linhas."
            );
        }

        // Teste 2.1 — RP do trailer bate com a quantidade real de pesos
        if (linhasPeso.size() != rpTrailer) {
            throw new Exception(
                    "Número de linhas do Resumo de Pesos diferente do Trailer.\n" +
                            "Trailer indica RP=" + rpTrailer +
                            ", mas foram encontradas " + linhasPeso.size() + " linhas."
            );
        }

        // ── 4. MONTA O GRAFO ────────────────────────────────────
        Grafo grafo = new Grafo();

        // Processa conexões — adiciona os nós
        for (String linha : linhasConexao) {
            String conteudo = linha.substring(2); // remove "01"

            if (!conteudo.contains("=")) {
                throw new Exception("Conexão inválida: '" + linha + "'. Formato esperado: 01NO=ND");
            }

            String[] partes  = conteudo.split("=", 2);
            String noOrigem  = partes[0].trim();
            String noDestino = partes[1].trim();

            // Teste 1.9 — NO e ND devem ser letras
            if (!noOrigem.matches("[A-Za-z]{1,2}")) {
                throw new Exception("Resumo de conexões inválido: origem '" + noOrigem + "' deve ser letra(s).");
            }
            if (!noDestino.matches("[A-Za-z]{1,2}")) {
                throw new Exception("Resumo de conexões inválido: destino '" + noDestino + "' deve ser letra(s).");
            }

            grafo.adicionarNo(new No(noOrigem));
            grafo.adicionarNo(new No(noDestino));
        }

        // Processa pesos — adiciona as arestas
        long somaPesosCalculada = 0;

        for (String linha : linhasPeso) {
            String conteudo = linha.substring(2); // remove "02"

            if (!conteudo.contains(";") || !conteudo.contains("=")) {
                throw new Exception("Peso inválido: '" + linha + "'. Formato esperado: 02NO;ND=P");
            }

            String[] parte1  = conteudo.split(";", 2); // ["A", "B=15"]
            String[] parte2  = parte1[1].split("=", 2);  // ["B", "15"]
            String noOrigem  = parte1[0].trim();
            String noDestino = parte2[0].trim();
            int peso;

            try {
                peso = Integer.parseInt(parte2[1].trim());
            } catch (NumberFormatException e) {
                throw new Exception("Peso inválido na linha: '" + linha + "'. O peso deve ser numérico.");
            }

            grafo.adicionarAresta(new Aresta(noOrigem, noDestino, peso));
            somaPesosCalculada += peso;
        }

        // Teste 1.7 — soma calculada deve bater com o SP do header
        if (somaPesosCalculada != somaPesosHeader) {
            throw new Exception(
                    "Soma dos pesos difere.\n" +
                            "Valor do Registro HEADER = " + somaPesosHeader +
                            " e Soma dos Pesos = " + somaPesosCalculada
            );
        }

        // Valida também contra o P do trailer
        if (somaPesosCalculada != pTrailer) {
            throw new Exception(
                    "Soma dos pesos difere do Trailer.\n" +
                            "Trailer P=" + pTrailer +
                            " e Soma calculada=" + somaPesosCalculada
            );
        }

        return grafo;
    }
}