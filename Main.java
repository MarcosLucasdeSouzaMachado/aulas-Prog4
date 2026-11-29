import java.nio.file.Path;
import java.nio.file.Paths;

public class main {
    //queria fazer em BIRL ou brainf*ck mas como não pode vai em Java mesmo ;-;

    public static void Main(String[] args) {
        if (args.length < 2) {
            System.err.println(
                    "Uso: java Main <arquivo-entrada> <arquivo-saida> "
                            + "[tamanho-bloco] [quantidade-fitas]");
            System.exit(1);
        }

        Path entrada = Paths.get(args[0]);
        Path saida = Paths.get(args[1]);

        int tamanhoBloco = 1000;
        int quantidadeFitas = 4;

        try {
            if (args.length >= 3) {
                tamanhoBloco = Integer.parseInt(args[2]);
            }

            if (args.length >= 4) {
                quantidadeFitas = Integer.parseInt(args[3]);
            }

            OrdenarArquivo ordenarArquivo =
                    new OrdenarArquivo(
                            quantidadeFitas,
                            tamanhoBloco);

            ordenarArquivo.ordenar(entrada, saida);

            System.out.println(
                    "Arquivo ordenado com sucesso: " + saida);

        } catch (NumberFormatException erro) {
            System.err.println(
                    "Quantidade de fitas e tamanho do bloco "
                            + "devem ser números inteiros.");
        } catch (IllegalArgumentException erro) {
            System.err.println("Erro: " + erro.getMessage());
        } catch (Exception erro) {
            System.err.println(
                    "Erro durante a ordenação: " + erro.getMessage());
            erro.printStackTrace();
        }
    }
}