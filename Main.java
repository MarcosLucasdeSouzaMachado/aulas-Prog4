import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class Main {
    private static final Path PENDRIVE = Paths.get("D:\\");

    public static void main(String[] args) {
        if (args.length < 3) {
            System.err.println(
                    "Uso: java Main <arquivo-saida-em-D> <tamanho-bloco> "
                            + "<entrada1-em-D> [entrada2-em-D ...]");
            System.exit(1);
        }

        try {
            Path saida = resolverNoPendrive(args[0]);
            int tamanhoBloco = Integer.parseInt(args[1]);

            List<Path> entradas = new ArrayList<>();
            for (int i = 2; i < args.length; i++) {
                entradas.add(resolverNoPendrive(args[i]));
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

    private static Path resolverNoPendrive(String caminho) {
        Path path = Paths.get(caminho);
        return path.isAbsolute() ? path : PENDRIVE.resolve(path);
    }
}