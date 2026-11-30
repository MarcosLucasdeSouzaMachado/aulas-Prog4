import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class IntercalarFitas {

    private final GerenciarArquivos arquivos = new GerenciarArquivos();

    private boolean arquivoNaoEstaVazio(Path fita) {
        try {
            return Files.size(fita) > 0;
        } catch (IOException erro) {
            return false;
        }
    }

    public boolean precisaMaisUmPasso(
            List<Path> fitas,
            int quantidadeFitasEntrada) {

        int fitasComDados = 0;

        for (Path fita : fitas) {
            if (arquivoNaoEstaVazio(fita)) {
                fitasComDados++;
            }
        }

        return fitasComDados > quantidadeFitasEntrada
                || fitasComDados > 1;
    }

    public Path intercalar(
            List<Path> fitasEntrada,
            List<Path> fitasSaida)
            throws IOException, NumberFormatException {

        if (fitasEntrada == null || fitasEntrada.isEmpty()) {
            throw new IllegalArgumentException(
                    "É necessário informar fitas de entrada.");
        }

        if (fitasSaida == null || fitasSaida.isEmpty()) {
            throw new IllegalArgumentException(
                    "É necessário informar fitas de saída.");
        }

        List<BufferedReader> leitores = new ArrayList<>();
        List<BufferedWriter> escritores = new ArrayList<>();

        List<Integer> atual = new ArrayList<>();
        List<Boolean> fimDaFita = new ArrayList<>();
        List<Boolean> fimDaSequencia = new ArrayList<>();

        try {
            for (Path fita : fitasEntrada) {
                leitores.add(arquivos.abrirLeitura(fita));
                atual.add(null);
                fimDaFita.add(false);
                fimDaSequencia.add(false);
            }

            for (Path fita : fitasSaida) {
                arquivos.apagar(fita);
                escritores.add(arquivos.abrirEscrita(fita));
            }

            boolean existeSequencia = true;
            int fitaSaidaAtual = 0;

            while (existeSequencia) {
                existeSequencia = false;

                for (int i = 0; i < leitores.size(); i++) {
                    fimDaSequencia.set(i, false);

                    String linha = leitores.get(i).readLine();

                    if (linha == null) {
                        fimDaFita.set(i, true);
                        atual.set(i, null);
                        continue;
                    }

                    if (linha.trim().isEmpty()) {
                        fimDaSequencia.set(i, true);
                        atual.set(i, null);
                        continue;
                    }

                    atual.set(i, Integer.parseInt(linha.trim()));
                    fimDaFita.set(i, false);
                    existeSequencia = true;
                }

                if (!existeSequencia) {
                    break;
                }

                while (true) {
                    Integer menor = null;
                    int indiceMenor = -1;

                    for (int i = 0; i < atual.size(); i++) {
                        if (fimDaFita.get(i)
                                || fimDaSequencia.get(i)
                                || atual.get(i) == null) {
                            continue;
                        }

                        if (menor == null
                                || atual.get(i) < menor) {
                            menor = atual.get(i);
                            indiceMenor = i;
                        }
                    }

                    if (indiceMenor == -1) {
                        break;
                    }

                    arquivos.escreverRegistro(
                            escritores.get(fitaSaidaAtual),
                            menor);

                    String linha =
                            leitores.get(indiceMenor).readLine();

                    if (linha == null) {
                        fimDaFita.set(indiceMenor, true);
                        atual.set(indiceMenor, null);

                    } else if (linha.trim().isEmpty()) {
                        fimDaSequencia.set(indiceMenor, true);
                        atual.set(indiceMenor, null);

                    } else {
                        int proximo =
                                Integer.parseInt(linha.trim());

                        atual.set(indiceMenor, proximo);

                        if (proximo < menor) {
                            fimDaSequencia.set(indiceMenor, true);
                        }
                    }
                }

                escritores.get(fitaSaidaAtual).newLine();
                fitaSaidaAtual =
                        (fitaSaidaAtual + 1) % escritores.size();
            }

            return fitasSaida.get(0);

        } finally {
            for (BufferedReader leitor : leitores) {
                leitor.close();
            }

            for (BufferedWriter escritor : escritores) {
                escritor.close();
            }
        }
    }
}