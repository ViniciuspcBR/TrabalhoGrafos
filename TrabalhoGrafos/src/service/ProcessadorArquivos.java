package service;

import config.Configuracao;
import model.Grafo;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Consumer;

public class ProcessadorArquivos {

    private Configuracao config;
    private Consumer<String> logCallback;

    public ProcessadorArquivos(Configuracao config) {
        this.config = config;
    }

    // permite que a tela receba os logs
    public void setLogCallback(Consumer<String> logCallback) {
        this.logCallback = logCallback;
    }

    public void processarTodos() {
        List<File> arquivos = listarArquivosRota();

        if (arquivos.isEmpty()) {
            log("Nenhum arquivo rotaNN.txt encontrado em C:\\Teste");
            return;
        }

        log("Encontrados " + arquivos.size() + " arquivo(s). Processando...");

        for (File arquivo : arquivos) {
            processarUm(arquivo);
        }

        log("Processamento concluído.");
    }

    public Grafo processarUm(File arquivo) {
        log("Processando: " + arquivo.getName() + "...");
        try {
            LeitorRota leitor = new LeitorRota();
            Grafo grafo = leitor.ler(arquivo);

            MovimentadorArquivo.mover(arquivo, config.getProcessado());
            log("✓ " + arquivo.getName() + " → Processado");
            return grafo;

        } catch (Exception e) {
            try {
                MovimentadorArquivo.mover(arquivo, config.getNaoProcessado());
            } catch (Exception ex) {
                log("Erro ao mover arquivo: " + ex.getMessage());
            }
            log("✗ " + arquivo.getName() + " → NaoProcessado");
            log("  Motivo: " + e.getMessage());
            return null;
        }
    }

    private List<File> listarArquivosRota() {
        File pasta = new File("C:\\Teste");
        List<File> lista = new ArrayList<>();

        if (!pasta.exists()) return lista;

        File[] arquivos = pasta.listFiles((dir, nome) ->
                nome.toLowerCase().matches("rota\\d+\\.txt")
        );

        if (arquivos != null) {
            Arrays.sort(arquivos); // ordena por nome
            lista.addAll(Arrays.asList(arquivos));
        }

        return lista;
    }

    private void log(String msg) {
        if (logCallback != null) {
            logCallback.accept(msg);
        } else {
            System.out.println(msg);
        }
    }
}