import engine.*;
import exceptions.InvalidConfigurationException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Scanner;
import java.util.stream.Stream;
import model.Player;

//Ponto de entrada da aplicação.
//Responsabilidade: Listar dinamicamente os jogos da pasta 'games/', permitir personalizar as dimensões do tabuleiro e iniciar a GameEngine.

public class Main {
    private static final int MAX_DIMENSION = 50;

    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)) {
            GameLoader loader = new GameLoader();
            GameEngine engine = new GameEngine(scanner);
            Path gamesDir = Paths.get("games");

            boolean running = true;
            while (running) {
                List<Path> gameFiles = listGameFiles(gamesDir);
                if (gameFiles.isEmpty()) {
                    System.out.println("Nenhum arquivo .json encontrado na pasta 'games/'.");
                    break;
                }

                System.out.println("\n========== BOARD GAME ENGINE ==========");
                for (int i = 0; i < gameFiles.size(); i++) {
                    System.out.printf("%d - %s%n", i + 1, gameFiles.get(i).getFileName().toString());
                }
                System.out.println("0 - Sair");

                int option = readOption(scanner);
                if (option == 0) {
                    running = false;
                    System.out.println("Encerrando a Game Engine.");
                    continue;
                }

                if (option < 1 || option > gameFiles.size()) {
                    System.out.println("Opção inválida.");
                    continue;
                }

                Path selectedFile = gameFiles.get(option - 1);

                try {
                    GameConfig config = loader.load(selectedFile);
                    config = customizeBoardSize(scanner, config);

                    List<Player> players = createPlayers(scanner, config);
                    engine.start(config, players);

                } catch (InvalidConfigurationException exception) {
                    System.out.println("Erro na configuração: " + exception.getMessage());
                }
            }
        }
    }

    //Permite que o jogador escolha livremente a quantidade de linhas e colunas ou mantenha o padrão do JSON.
    private static GameConfig customizeBoardSize(Scanner scanner, GameConfig config) {
        System.out.printf("%nTamanho padrão do tabuleiro: %dx%d%n", config.getRows(), config.getColumns());
        System.out.print("Deseja alterar o tamanho do tabuleiro? (s/N): ");
        String answer = scanner.nextLine().trim();

        if (!answer.equalsIgnoreCase("s") && !answer.equalsIgnoreCase("sim")) {
            return config;
        }

        int rows = readDimension(scanner, "Informe o número de linhas (1-" + MAX_DIMENSION + "): ");
        int columns = readDimension(scanner, "Informe o número de colunas (1-" + MAX_DIMENSION + "): ");

        return config.withBoardSize(rows, columns);
    }

    //Lê e valida uma dimensão inteira entre 1 e MAX_DIMENSION.
    private static int readDimension(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                int value = Integer.parseInt(input);
                if (value >= 1 && value <= MAX_DIMENSION) {
                    return value;
                }
                System.out.println("O valor deve estar entre 1 e " + MAX_DIMENSION + ".");
            } catch (NumberFormatException exception) {
                System.out.println("Entrada inválida. Digite um número inteiro.");
            }
        }
    }

    //Lista todos os arquivos .json disponíveis no diretório de jogos sem hardcode de nomes.
    private static List<Path> listGameFiles(Path dir) {
        if (!Files.exists(dir) || !Files.isDirectory(dir)) {
            return List.of();
        }
        try (Stream<Path> stream = Files.list(dir)) {
            return stream
                    .filter(Files::isRegularFile)
                    .filter(p -> p.toString().toLowerCase().endsWith(".json"))
                    .sorted(Comparator.comparing(p -> p.getFileName().toString()))
                    .toList();
        } catch (IOException e) {
            return List.of();
        }
    }

    //Garante a leitura segura da opção numérica no menu.
    private static int readOption(Scanner scanner) {
        while (true) {
            System.out.print("Selecione uma opção: ");
            String input = scanner.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException exception) {
                System.out.println("Digite um número válido.");
            }
        }
    }

    //Cria a lista de jogadores com nomes validados e os símbolos definidos no JSON.
    private static List<Player> createPlayers(Scanner scanner, GameConfig config) {
        List<Player> players = new ArrayList<>();

        for (int i = 0; i < config.getPlayerCount(); i++) {
            System.out.print("Nome do jogador " + (i + 1)
                    + " (" + config.getSymbols().get(i) + "): ");
            String name = scanner.nextLine().trim();

            while (name.isEmpty()) {
                System.out.print("O nome não pode ficar vazio. Digite novamente: ");
                name = scanner.nextLine().trim();
            }

            players.add(new Player(name, config.getSymbols().get(i)));
        }

        return players;
    }
}