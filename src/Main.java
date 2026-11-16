import engine.GameConfig;
import engine.GameEngine;
import engine.GameLoader;
import engine.SquareSizeCommand;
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
    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)) {
            GameLoader loader = new GameLoader();
            SquareSizeCommand squareSizeCommand = new SquareSizeCommand();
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

                    System.out.println("\nConfiguração padrão: "
                            + config.getRows() + "x" + config.getColumns());
                    System.out.println("Para alterar, digite 'squaresize 5' "
                            + "ou 'squaresize 6x8'.");
                    System.out.print("Novo tamanho (ENTER para manter o padrão): ");

                    while (true) {
                        String command = scanner.nextLine();
                        try {
                            config = squareSizeCommand.apply(command, config);
                            break;
                        } catch (InvalidConfigurationException exception) {
                            System.out.println(exception.getMessage());
                            System.out.print("Digite novamente ou ENTER para manter o padrão: ");
                        }
                    }

                    List<Player> players = createPlayers(scanner, config);
                    engine.start(config, players);

                } catch (InvalidConfigurationException exception) {
                    System.out.println("Erro na configuração: " + exception.getMessage());
                }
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