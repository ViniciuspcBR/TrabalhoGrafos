package service;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

public class MovimentadorArquivo {

    public static void mover(File arquivo, String pastaDestino) throws Exception {

        File destino = new File(pastaDestino);

        // cria a pasta destino se não existir
        if (!destino.exists()) {
            destino.mkdirs();
        }

        File arquivoDestino = new File(destino, arquivo.getName());

        // se já existe um arquivo com esse nome no destino, adiciona timestamp
        if (arquivoDestino.exists()) {
            String nome = arquivo.getName().replace(".txt", "");
            arquivoDestino = new File(destino, nome + "_" + System.currentTimeMillis() + ".txt");
        }

        // tenta mover direto
        boolean movido = arquivo.renameTo(arquivoDestino);

        // se não conseguiu (ex: pastas em drives diferentes), copia e deleta
        if (!movido) {
            Files.copy(arquivo.toPath(), arquivoDestino.toPath(),
                    StandardCopyOption.REPLACE_EXISTING);
            arquivo.delete();
        }
    }
}