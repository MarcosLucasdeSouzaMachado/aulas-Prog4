import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class IntercalarFitas {

    private final GerenciarArquivos arquivos = new GerenciarArquivos();

    public boolean precisaMaisUmPasso(List<Path> fitas,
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

    private boolean arquivoNaoEstaVazio(Path fita) {
        try {
            return java.nio.file.Files.size(fita) > 0;
        } catch (IOException erro) {
            return false;
        }
    }

    public Path intercalar(List<Path> fitasEntrada,
                           List<Path> fitasSaida)
            throws IOException, NumberFormatException {

        List<BufferedReader> leitores = new ArrayList<>();
        List<BufferedWriter> escritores = new ArrayList<>();

        try {
            for (Path fita : fitasEntrada) {
                leitores.add(arquivos.abrirLeitura(fita));
            }

            for (Path fita : fitasSaida) {
                escritores.add(arquivos.abrirEscrita(fita));
            }

            List<Integer> atual = new ArrayList<>();
            List<Boolean> fimDaFita = new ArrayList<>();
            List<Boolean> fimDaSequencia = new ArrayList<>();

            //for (BufferedReader leitor : leitores) {
            //    atual.add(null);
            //    fimDaFita.add(false);
            //    fimDaSequencia.add(false);
            //}

            int saidaAtual = 0;
            boolean existeSequencia = true;

            while (existeSequencia) {
                existeSequencia = false;

                for (int i = 0; i < leitores.size(); i++) {
                    fimDaSequencia.set(i, false);
                    String linha = arquivos.lerRegistro(leitores.get(i));

                    if (linha == null) {
                        fimDaFita.set(i, true);
                        atual.set(i, null);
                    } else {
                        atual.set(i, Integer.parseInt(linha.trim()));
                        existeSequencia = true;
                        fimDaFita.set(i, false);
                    }
                }

                if (!existeSequencia) {
                    break;
                }

                while (true) {
                    Integer menor = null;
                    int indiceMenor = -1;

                    for (int i = 0; i < atual.size(); i++) {
                        Integer valor = atual.get(i);

                        if (fimDaFita.get(i)
                                || fimDaSequencia.get(i)
                                || valor == null) {
                            continue;
                        }

                        if (menor == null || valor < menor) {
                            menor = valor;
                            indiceMenor = i;
                        }
                    }

                    if (indiceMenor == -1) {
                        break;
                    }

                    arquivos.escreverRegistro(
                            escritores.get(saidaAtual),
                            menor);

                    String linha =
                            arquivos.lerRegistro(leitores.get(indiceMenor));

                    if (linha == null) {
                        fimDaFita.set(indiceMenor, true);
                        atual.set(indiceMenor, null);
                    } else {
                        atual.set(indiceMenor,
                                Integer.parseInt(linha.trim()));

                        if (atual.get(indiceMenor) < menor) {
                            fimDaSequencia.set(indiceMenor, true);
                        }
                    }
                }

                escritores.get(saidaAtual).newLine();
                saidaAtual = (saidaAtual + 1) % escritores.size();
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