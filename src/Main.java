import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/** Ponto de entrada: seleciona a configuração e inicia a GameEngine. */
public class Main {
    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)) {
            GameLoader loader = new GameLoader();
            SquareSizeCommand squareSizeCommand = new SquareSizeCommand();
            GameEngine engine = new GameEngine(scanner);

            boolean running = true;
            while (running) {
                System.out.println("\n========== BOARD GAME ENGINE ==========");
                System.out.println("1 - Jogo da Velha");
                System.out.println("2 - Connect Four");
                System.out.println("0 - Sair");

                int option = readOption(scanner);
                if (option == 0) {
                    running = false;
                    System.out.println("Encerrando a Game Engine.");
                    continue;
                }

                String configFile;
                if (option == 1) {
                    configFile = "games/gamesjogodavelha.json";
                } else if (option == 2) {
                    configFile = "games/gamesconnectfour.json";
                } else {
                    System.out.println("Opção inválida.");
                    continue;
                }

                try {
                    GameConfig config = loader.load(Path.of(configFile));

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
