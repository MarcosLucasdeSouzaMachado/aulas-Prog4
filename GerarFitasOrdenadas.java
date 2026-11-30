import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class GerarFitasOrdenadas {

    private final GerenciarArquivos arquivos = new GerenciarArquivos();
    private final int quantidadeFitas;
    private final int tamanhoBloco;

    public GerarFitasOrdenadas(
            int quantidadeFitas,
            int tamanhoBloco) {

        if (quantidadeFitas < 2) {
            throw new IllegalArgumentException(
                    "É necessário utilizar pelo menos duas fitas.");
        }

        if (tamanhoBloco < 1) {
            throw new IllegalArgumentException(
                    "O tamanho do bloco deve ser maior que zero.");
        }

        this.quantidadeFitas = quantidadeFitas;
        this.tamanhoBloco = tamanhoBloco;
    }

    public List<Path> gerar(
            Path arquivoEntrada,
            Path diretorioTemporario)
            throws IOException, NumberFormatException {

        Files.createDirectories(diretorioTemporario);

        List<Path> fitas = new ArrayList<>();

        for (int i = 0; i < quantidadeFitas; i++) {
            Path fita =
                    diretorioTemporario.resolve("fita-entrada-" + i + ".txt");

            arquivos.apagar(fita);
            fitas.add(fita);
        }

        List<BufferedWriter> escritores = new ArrayList<>();

        try {
            for (Path fita : fitas) {
                escritores.add(arquivos.abrirEscrita(fita));
            }

            try (BufferedReader leitor =
                         arquivos.abrirLeitura(arquivoEntrada)) {

                int fitaAtual = 0;

                while (true) {
                    List<Integer> bloco =
                            new ArrayList<>(tamanhoBloco);

                    for (int i = 0; i < tamanhoBloco; i++) {
                        String registro = arquivos.lerRegistro(leitor);

                        if (registro == null) {
                            break;
                        }

                        bloco.add(Integer.parseInt(registro));
                    }

                    if (bloco.isEmpty()) {
                        break;
                    }

                    Collections.sort(bloco);

                    BufferedWriter escritor =
                            escritores.get(fitaAtual);

                    for (Integer numero : bloco) {
                        arquivos.escreverRegistro(escritor, numero);
                    }

                    escritor.newLine();
                    fitaAtual =
                            (fitaAtual + 1) % quantidadeFitas;
                }
            }

        } finally {
            for (BufferedWriter escritor : escritores) {
                escritor.close();
            }
        }

        return fitas;
    }
}