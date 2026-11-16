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
//Responsabilidade: Listar dinamicamente os jogos da pasta 'games/', aplicar personalizações e iniciar a GameEngine.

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

                int option = readInt(scanner, "Selecione uma opção: ");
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

                    if (config.isAllowCustomBoardSize()) {
                        config = customizeBoardSize(scanner, config);
                    }

                    if (config.isAllowCustomPlayerCount()) {
                        config = customizePlayerCount(scanner, config);
                    }

                    List<Player> players = createPlayers(scanner, config);
                    engine.start(config, players);

                } catch (InvalidConfigurationException exception) {
                    System.out.println("Erro na configuração: " + exception.getMessage());
                }
            }
        }
    }

    //Permite ao jogador escolher livremente o número de linhas e colunas quando habilitado no JSON.
    private static GameConfig customizeBoardSize(Scanner scanner, GameConfig config) {
        System.out.printf("%nTamanho padrão do tabuleiro: %dx%d%n", config.getRows(), config.getColumns());
        System.out.print("Deseja alterar o tamanho do tabuleiro? (s/N): ");
        String answer = scanner.nextLine().trim();

        if (!answer.equalsIgnoreCase("s") && !answer.equalsIgnoreCase("sim")) {
            return config;
        }

        int rows = readDimension(scanner, "Quantidade de linhas (1-" + MAX_DIMENSION + "): ");
        int columns = readDimension(scanner, "Quantidade de colunas (1-" + MAX_DIMENSION + "): ");

        return config.withBoardSize(rows, columns);
    }

    //Permite ao jogador escolher a quantidade de participantes quando habilitado no JSON.
    private static GameConfig customizePlayerCount(Scanner scanner, GameConfig config) {
        int maxPlayers = config.getSymbols().size();
        System.out.printf("%nQuantidade padrão de jogadores: %d (Máximo suportado: %d)%n",
                config.getPlayerCount(), maxPlayers);
        System.out.print("Deseja alterar a quantidade de jogadores? (s/N): ");
        String answer = scanner.nextLine().trim();

        if (!answer.equalsIgnoreCase("s") && !answer.equalsIgnoreCase("sim")) {
            return config;
        }

        while (true) {
            int count = readInt(scanner, "Quantidade de jogadores (2-" + maxPlayers + "): ");
            if (count >= 2 && count <= maxPlayers) {
                return config.withPlayerCount(count);
            }
            System.out.println("Quantidade inválida! Escolha um número entre 2 e " + maxPlayers + ".");
        }
    }

    //Lê e valida uma dimensão dentro dos limites permitidos.
    private static int readDimension(Scanner scanner, String prompt) {
        while (true) {
            int value = readInt(scanner, prompt);
            if (value >= 1 && value <= MAX_DIMENSION) {
                return value;
            }
            System.out.println("Dimensão inválida! Escolha um valor entre 1 e " + MAX_DIMENSION + ".");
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

    //Garante a leitura segura de um número inteiro no terminal.
    private static int readInt(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException exception) {
                System.out.println("Digite um número inteiro válido.");
            }
        }
    }

    //Cria a lista de jogadores com nomes validados e os símbolos definidos no JSON.
    private static List<Player> createPlayers(Scanner scanner, GameConfig config) {
        List<Player> players = new ArrayList<>();
        System.out.println();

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