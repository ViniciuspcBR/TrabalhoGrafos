package config;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;

public class LeitorConfiguracao {

    public Configuracao ler() throws Exception {

        // Teste 1.1
        File pastaRaiz = new File("C:\\Teste");
        if (!pastaRaiz.exists()) {
            throw new Exception("Pasta C:\\Teste não encontrada. Crie-a manualmente.");
        }
        // Teste 1.1
        File pastaConfig = new File("C:\\Teste\\Configuracao");
        if (!pastaConfig.exists()) {
            throw new Exception("Pasta C:\\Teste\\Configuracao não encontrada. Crie-a manualmente.");
        }
        // Teste 1.2
        File arquivo = new File("C:\\Teste\\Configuracao\\config.txt");
        if (!arquivo.exists()) {
            throw new Exception("Arquivo config.txt não encontrado em C:\\Teste\\Configuracao");
        }
        List<String> linhas = Files.readAllLines(Paths.get(arquivo.getPath()));
        // Teste 1.3 — arquivo em branco
        if (linhas.isEmpty()) {
            throw new Exception("Arquivo config.txt está em branco.");
        }
        // Teste 1.4 — falta linha 2
        if (linhas.size() < 2) {
            throw new Exception("Arquivo config.txt incompleto: falta a linha 'Não Processado'.");
        }

        String linha1 = linhas.get(0);
        String linha2 = linhas.get(1);
        // Teste 1.5 — separador inválido (ex: @ no lugar de =)
        if (!linha1.contains("=") || !linha2.contains("=")) {
            throw new Exception("Formato inválido no config.txt. Use '=' como separador.");
        }
        // split com limite 2 para não quebrar caminhos que contenham =
        String processado    = linha1.split("=", 2)[1].trim();
        String naoProcessado = linha2.split("=", 2)[1].trim();
        // Garante que os valores não estão vazios
        if (processado.isEmpty() || naoProcessado.isEmpty()) {
            throw new Exception("Caminho vazio no config.txt. Verifique as duas linhas.");
        }

        Configuracao config = new Configuracao();
        config.setProcessado(processado);
        config.setNaoProcessado(naoProcessado);

        criarDiretorio(processado);
        criarDiretorio(naoProcessado);

        return config;
    }

    private void criarDiretorio(String caminho) {
        File pasta = new File(caminho);
        if (!pasta.exists()) {
            pasta.mkdirs();
        }
    }
}