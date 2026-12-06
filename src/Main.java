import engine.GameConfig;
import engine.GameEngine;
import engine.GameLoader;
import exceptions.InvalidConfigurationException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Scanner;
import java.util.Set;
import java.util.stream.Stream;
import javax.swing.SwingUtilities;
import model.Player;
import ui.GameInterface;

//Ponto de entrada da aplicação.
//Responsabilidade: Permitir executar a Engine via Terminal ou Interface Gráfica (Swing), mantendo a mesma lógica central.

public class Main {
    private static final int MAX_DIMENSION = 50;
    private static final char[] FALLBACK_SYMBOLS = {'X', 'O', '#', '@', '+', '*', '%', '&'};

    public static void main(String[] args) {
        if (args.length > 0 && "--gui".equalsIgnoreCase(args[0])) {
            launchGui();
            return;
        }

        try (Scanner scanner = new Scanner(System.in)) {
            System.out.println("========== BOARD GAME ENGINE ==========");
            System.out.println("1 - Executar no Terminal");
            System.out.println("2 - Executar com Interface Gráfica (Swing)");
            System.out.println("0 - Sair");

            int mode = readInt(scanner, "Escolha o modo de execução: ");
            if (mode == 0) {
                System.out.println("Encerrando a Game Engine.");
                return;
            }
            if (mode == 2) {
                launchGui();
                return;
            }

            runTerminalMode(scanner);
        }
    }

    private static void launchGui() {
        SwingUtilities.invokeLater(() -> {
            GameInterface ui = new GameInterface();
            ui.setVisible(true);
        });
    }

    private static void runTerminalMode(Scanner scanner) {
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

            System.out.println("\n========== SELECIONE O JOGO ==========");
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

    //Permite ao jogador escolher livremente o número de linhas, colunas e peças para vencer.
    private static GameConfig customizeBoardSize(Scanner scanner, GameConfig config) {
        System.out.printf("%nTamanho padrão: %dx%d (Vitória: %d peças alinhadas)%n",
                config.getRows(), config.getColumns(), config.getWinQuantity());
        System.out.print("Deseja alterar o tamanho do tabuleiro? (s/N): ");
        String answer = scanner.nextLine().trim();

        if (!answer.equalsIgnoreCase("s") && !answer.equalsIgnoreCase("sim")) {
            return config;
        }

        int rows = readDimension(scanner, "Quantidade de linhas (1-" + MAX_DIMENSION + "): ");
        int columns = readDimension(scanner, "Quantidade de colunas (1-" + MAX_DIMENSION + "): ");

        GameConfig updated = config.withBoardSize(rows, columns);

        int maxWin = Math.min(rows, columns);
        if (maxWin >= 2) {
            System.out.printf("Peças alinhadas para vencer ajustadas para: %d%n", updated.getWinQuantity());
            System.out.print("Deseja alterar a quantidade de peças para vencer? (s/N): ");
            String changeWin = scanner.nextLine().trim();
            if (changeWin.equalsIgnoreCase("s") || changeWin.equalsIgnoreCase("sim")) {
                while (true) {
                    int qty = readInt(scanner, "Peças alinhadas para vencer (2-" + maxWin + "): ");
                    if (qty >= 2 && qty <= maxWin) {
                        updated = updated.withWinQuantity(qty);
                        break;
                    }
                    System.out.println("Valor inválido! Escolha entre 2 e " + maxWin + ".");
                }
            }
        }

        return updated;
    }

    //Permite ao jogador escolher a quantidade de participantes quando habilitado no JSON.
    private static GameConfig customizePlayerCount(Scanner scanner, GameConfig config) {
        int maxPlayers = Math.max(config.getSymbols().size(), FALLBACK_SYMBOLS.length);
        System.out.printf("%nQuantidade padrão de jogadores: %d (Máximo: %d)%n",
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

    private static int readDimension(Scanner scanner, String prompt) {
        while (true) {
            int value = readInt(scanner, prompt);
            if (value >= 1 && value <= MAX_DIMENSION) {
                return value;
            }
            System.out.println("Dimensão inválida! Escolha um valor entre 1 e " + MAX_DIMENSION + ".");
        }
    }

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

    //Cria a lista completa de N jogadores com símbolos distintos.
    private static List<Player> createPlayers(Scanner scanner, GameConfig config) {
        List<Player> players = new ArrayList<>();
        Set<Character> usedSymbols = new HashSet<>();
        System.out.println();

        for (int i = 0; i < config.getPlayerCount(); i++) {
            char defaultSymbol = resolveSymbolForIndex(i, config.getSymbols(), usedSymbols);

            System.out.print("Nome do jogador " + (i + 1) + " (símbolo padrão '" + defaultSymbol + "'): ");
            String name = scanner.nextLine().trim();
            while (name.isEmpty()) {
                System.out.print("O nome não pode ficar vazio. Digite novamente: ");
                name = scanner.nextLine().trim();
            }

            System.out.print("Símbolo para " + name + " (ENTER para '" + defaultSymbol + "'): ");
            String symbolInput = scanner.nextLine().trim();
            char chosenSymbol = defaultSymbol;

            while (!symbolInput.isEmpty()) {
                if (symbolInput.length() != 1) {
                    System.out.print("Digite apenas 1 caractere (ou ENTER para '" + defaultSymbol + "'): ");
                    symbolInput = scanner.nextLine().trim();
                    continue;
                }
                char candidate = symbolInput.charAt(0);
                if (usedSymbols.contains(candidate)) {
                    System.out.print("Símbolo '" + candidate + "' já está em uso! Escolha outro: ");
                    symbolInput = scanner.nextLine().trim();
                    continue;
                }
                chosenSymbol = candidate;
                break;
            }

            usedSymbols.add(chosenSymbol);
            players.add(new Player(name, chosenSymbol));
        }

        return players;
    }

    private static char resolveSymbolForIndex(int index, List<Character> jsonSymbols, Set<Character> usedSymbols) {
        if (index < jsonSymbols.size() && !usedSymbols.contains(jsonSymbols.get(index))) {
            return jsonSymbols.get(index);
        }
        for (char c : jsonSymbols) {
            if (!usedSymbols.contains(c)) {
                return c;
            }
        }
        for (char c : FALLBACK_SYMBOLS) {
            if (!usedSymbols.contains(c)) {
                return c;
            }
        }
        return (char) ('A' + index);
    }
}