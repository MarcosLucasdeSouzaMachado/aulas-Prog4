import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

public class GerenciarArquivos {

    public BufferedReader abrirLeitura(Path arquivo) throws IOException {
        return Files.newBufferedReader(arquivo, StandardCharsets.UTF_8);
    }

    public BufferedWriter abrirEscrita(Path arquivo) throws IOException {
        return Files.newBufferedWriter(
                arquivo,
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE,
                StandardOpenOption.TRUNCATE_EXISTING,
                StandardOpenOption.WRITE
        );
    }

    public String lerRegistro(BufferedReader leitor) throws IOException {
        String linha;

        do {
            linha = leitor.readLine();
        } while (linha != null && linha.trim().isEmpty());

        return linha;
    }

    public void escreverRegistro(BufferedWriter escritor, Integer numero)
            throws IOException {
        escritor.write(numero.toString());
        escritor.newLine();
    }

    public void apagar(Path arquivo) throws IOException {
        Files.deleteIfExists(arquivo);
    }
}