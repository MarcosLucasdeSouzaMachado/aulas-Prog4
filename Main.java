import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class Main {

    public static void main(String[] args) {
        if (args.length < 3) {
            System.err.println(
                    "Uso: java Main <arquivo-saida> <tamanho-bloco> "
                            + "<entrada1> [entrada2 ...]");
            System.exit(1);
        }

        try {
            Path saida = Paths.get(args[0]);
            int tamanhoBloco = Integer.parseInt(args[1]);

            List<Path> entradas = new ArrayList<>();
            for (int i = 2; i < args.length; i++) {
                entradas.add(Paths.get(args[i]));
            }

            OrdenarArquivo ordenar =
                    new OrdenarArquivo(4, tamanhoBloco);

            ordenar.ordenar(entradas, saida);

            System.out.println(
                    "Arquivo ordenado com sucesso: " + saida);

        } catch (Exception erro) {
            System.err.println(
                    "Erro durante a ordenação: " + erro.getMessage());
            erro.printStackTrace();
        }
    }
}