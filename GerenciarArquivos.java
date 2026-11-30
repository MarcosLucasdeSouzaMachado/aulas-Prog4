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

        while ((linha = leitor.readLine()) != null) {
            linha = linha.trim();

            if (!linha.isEmpty()) {
                return linha;
            }
        }

        return null;
    }

    public void escreverRegistro(BufferedWriter escritor, Integer numero)
            throws IOException {

        if (numero == null) {
            throw new IllegalArgumentException(
                    "Não é possível escrever um número nulo.");
        }

        escritor.write(numero.toString());
        escritor.newLine();
    }

    public void apagar(Path arquivo) throws IOException {
        Files.deleteIfExists(arquivo);
    }
}