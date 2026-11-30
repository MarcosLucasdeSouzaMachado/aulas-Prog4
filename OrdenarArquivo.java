import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class OrdenarArquivo {

    private static class Registro {
        final String linha;
        final int chave;

        Registro(String linha, int chave) {
            this.linha = linha;
            this.chave = chave;
        }
    }

    private static class Cabeca {
        final Registro registro;
        final int indiceLeitor;

        Cabeca(Registro registro, int indiceLeitor) {
            this.registro = registro;
            this.indiceLeitor = indiceLeitor;
        }
    }

    private final int tamanhoBloco;
    private final int quantidadeFitas;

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

    public void ordenar(List<Path> entradas, Path saida) throws IOException {
        if (entradas == null || entradas.isEmpty()) {
            throw new IllegalArgumentException(
                    "Informe pelo menos um arquivo de entrada.");
        }

        for (Path entrada : entradas) {
            if (!Files.isRegularFile(entrada)) {
                throw new IOException(
                        "Arquivo de entrada não encontrado: " + entrada);
            }
        }

        Path saidaAbsoluta = saida.toAbsolutePath();
        Path diretorio = saidaAbsoluta.getParent();
        Files.createDirectories(diretorio);

        Path temporario = Files.createTempDirectory(
                diretorio, "ordenacao-temporaria-");

        try {
            List<Path> corridas = gerarCorridas(entradas, temporario);

            if (corridas.isEmpty()) {
                Files.write(saidaAbsoluta, new byte[0]);
                return;
            }

            int passo = 0;

            while (corridas.size() > 1) {
                List<Path> proximas = new ArrayList<>();

                for (int inicio = 0; inicio < corridas.size();
                     inicio += quantidadeFitas) {

                    int fim = Math.min(
                            inicio + quantidadeFitas,
                            corridas.size());

                    List<Path> grupo =
                            new ArrayList<>(corridas.subList(inicio, fim));

                    if (grupo.size() == 1) {
                        proximas.add(grupo.get(0));
                    } else {
                        Path corridaSaida = temporario.resolve(
                                "passo-" + passo + "-corrida-"
                                        + proximas.size() + ".txt");

                        intercalar(grupo, corridaSaida);
                        proximas.add(corridaSaida);
                    }
                }

                corridas = proximas;
                passo++;
            }

            Files.move(
                    corridas.get(0),
                    saidaAbsoluta,
                    StandardCopyOption.REPLACE_EXISTING);

        } finally {
            apagarDiretorio(temporario);
        }
    }

    private List<Path> gerarCorridas(
            List<Path> entradas,
            Path temporario) throws IOException {

        List<Path> corridas = new ArrayList<>();
        List<Registro> bloco = new ArrayList<>(tamanhoBloco);

        for (Path entrada : entradas) {
            try (BufferedReader leitor = Files.newBufferedReader(
                    entrada, StandardCharsets.UTF_8)) {

                String linha;

                while ((linha = leitor.readLine()) != null) {
                    if (linha.trim().isEmpty()) {
                        continue;
                    }

                    bloco.add(parseRegistro(linha));

                    if (bloco.size() == tamanhoBloco) {
                        corridas.add(escreverCorrida(bloco, temporario,
                                corridas.size()));
                        bloco.clear();
                    }
                }
            }
        }

        if (!bloco.isEmpty()) {
            corridas.add(escreverCorrida(
                    bloco, temporario, corridas.size()));
        }

        return corridas;
    }

    private Path escreverCorrida(
            List<Registro> bloco,
            Path temporario,
            int numeroCorrida) throws IOException {

        bloco.sort(Comparator.comparingInt(registro -> registro.chave));

        Path arquivo = temporario.resolve(
                "corrida-" + numeroCorrida + ".txt");

        try (BufferedWriter escritor = Files.newBufferedWriter(
                arquivo, StandardCharsets.UTF_8)) {
            for (Registro registro : bloco) {
                escritor.write(registro.linha);
                escritor.newLine();
            }
        }

        return arquivo;
    }

    private void intercalar(List<Path> entradas, Path saida)
            throws IOException {

        List<BufferedReader> leitores = new ArrayList<>();

        PriorityQueue<Cabeca> fila = new PriorityQueue<>(
                Comparator
                        .comparingInt((Cabeca c) -> c.registro.chave)
                        .thenComparingInt(c -> c.indiceLeitor));

        try {
            for (int i = 0; i < entradas.size(); i++) {
                BufferedReader leitor = Files.newBufferedReader(
                        entradas.get(i), StandardCharsets.UTF_8);
                leitores.add(leitor);

                Registro primeiro = lerRegistro(leitor);
                if (primeiro != null) {
                    fila.add(new Cabeca(primeiro, i));
                }
            }

            try (BufferedWriter escritor = Files.newBufferedWriter(
                    saida, StandardCharsets.UTF_8)) {

                while (!fila.isEmpty()) {
                    Cabeca menor = fila.remove();

                    escritor.write(menor.registro.linha);
                    escritor.newLine();

                    Registro proximo =
                            lerRegistro(leitores.get(menor.indiceLeitor));

                    if (proximo != null) {
                        fila.add(new Cabeca(proximo, menor.indiceLeitor));
                    }
                }
            }
        } finally {
            for (BufferedReader leitor : leitores) {
                leitor.close();
            }
        }
    }

    private Registro lerRegistro(BufferedReader leitor)
            throws IOException {

        String linha;

        while ((linha = leitor.readLine()) != null) {
            if (!linha.trim().isEmpty()) {
                return parseRegistro(linha);
            }
        }

        return null;
    }

    private Registro parseRegistro(String linha) throws IOException {
        String texto = linha.trim();

        int separador = texto.lastIndexOf(' ');
        if (separador < 0 || separador == texto.length() - 1) {
            throw new IOException(
                    "Registro inválido; esperava-se uma URL seguida "
                            + "por um número: " + linha);
        }

        try {
            int numero = Integer.parseInt(
                    texto.substring(separador + 1).trim());

            return new Registro(texto, numero);
        } catch (NumberFormatException erro) {
            throw new IOException(
                    "O valor no fim do registro não é um inteiro: " + linha,
                    erro);
        }
    }

    private void apagarDiretorio(Path diretorio) throws IOException {
        if (!Files.exists(diretorio)) {
            return;
        }

        List<Path> caminhos;
        try (Stream<Path> stream = Files.walk(diretorio)) {
            caminhos = stream
                    .sorted((a, b) -> b.compareTo(a))
                    .collect(Collectors.toList());
        }

        for (Path caminho : caminhos) {
            Files.deleteIfExists(caminho);
        }
    }
}