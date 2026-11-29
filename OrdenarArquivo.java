import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class OrdenarArquivo {

    private final int quantidadeFitas;
    private final int tamanhoBloco;

    public OrdenarArquivo() {
        this(4, 1000);
    }

    public OrdenarArquivo(int quantidadeFitas, int tamanhoBloco) {
        if (quantidadeFitas < 2) {
            throw new IllegalArgumentException(
                    "São necessárias pelo menos duas fitas.");
        }

        if (tamanhoBloco < 1) {
            throw new IllegalArgumentException(
                    "O tamanho do bloco deve ser maior que zero.");
        }

        this.quantidadeFitas = quantidadeFitas;
        this.tamanhoBloco = tamanhoBloco;
    }

    public void ordenar(Path arquivoEntrada, Path arquivoSaida)
            throws IOException, NumberFormatException {

        if (!Files.isRegularFile(arquivoEntrada)) {
            throw new IOException(
                    "Arquivo de entrada não encontrado: " + arquivoEntrada);
        }

        Path diretorioTemporario =
                arquivoSaida.toAbsolutePath().getParent();

        if (diretorioTemporario == null) {
            diretorioTemporario = Paths.get(".");
        }

        diretorioTemporario =
                diretorioTemporario.resolve("ordenacao-temporaria");

        Files.createDirectories(diretorioTemporario);

        GerarFitasOrdenadas gerador =
                new GerarFitasOrdenadas(
                        quantidadeFitas,
                        tamanhoBloco);

        IntercalarFitas intercalador = new IntercalarFitas();
        GerenciarArquivos arquivos = new GerenciarArquivos();

        List<Path> fitasA = gerador.gerar(
                arquivoEntrada,
                diretorioTemporario.resolve("passo"));

        try {
            boolean podeContinuar = true;

            while (podeContinuar) {
                List<Path> fitasB = new ArrayList<>();

                for (int i = 0; i < quantidadeFitas; i++) {
                    fitasB.add(diretorioTemporario.resolve(
                            "saida-" + i + ".txt"));
                }

                for (Path fita : fitasB) {
                    arquivos.apagar(fita);
                }

                intercalador.intercalar(fitasA, fitasB);

                podeContinuar = false;

                int fitasComDados = 0;
                for (Path fita : fitasB) {
                    if (Files.size(fita) > 0) {
                        fitasComDados++;
                    }
                }

                if (fitasComDados > 1) {
                    podeContinuar = true;
                }

                for (Path fita : fitasA) {
                    arquivos.apagar(fita);
                }

                fitasA = fitasB;
            }

            Path fitaOrdenada = null;

            for (Path fita : fitasA) {
                if (Files.size(fita) > 0) {
                    if (fitaOrdenada == null) {
                        fitaOrdenada = fita;
                    }
                }
            }

            if (fitaOrdenada == null) {
                fitaOrdenada = fitasA.get(0);
            }

            Files.deleteIfExists(arquivoSaida);

            Files.move(
                    fitaOrdenada,
                    arquivoSaida,
                    java.nio.file.StandardCopyOption.REPLACE_EXISTING);

            for (Path fita : fitasA) {
                if (!fita.equals(fitaOrdenada)) {
                    arquivos.apagar(fita);
                }
            }
        } finally {
            apagarArquivosTemporarios(diretorioTemporario);
        }
    }

    private void apagarArquivosTemporarios(Path diretorio)
            throws IOException {

        if (!Files.exists(diretorio)) {
            return;
        }

        try (java.util.stream.Stream<Path> arquivos =
                     Files.walk(diretorio)) {

            arquivos.sorted((a, b) -> b.compareTo(a))
                    .forEach(arquivo -> {
                        try {
                            Files.deleteIfExists(arquivo);
                        } catch (IOException erro) {
                            throw new RuntimeException(erro);
                        }
                    });
        }
    }
}