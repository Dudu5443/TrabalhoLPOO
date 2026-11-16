import java.util.List;
import java.util.Scanner;

/**
 * Motor genérico de execução.
 * Não implementa regras de um jogo específico: utiliza as regras recebidas
 * por meio de GameConfig, PlacementRule e WinCondition.
 */
public class GameEngine {
    private final Scanner scanner;

    public GameEngine(Scanner scanner) {
        this.scanner = scanner;
    }

    public void start(GameConfig config, List<Player> players) {
        Board board = new Board(config.getRows(), config.getColumns());
        int currentPlayerIndex = 0;

        System.out.println("\n=== " + config.getGameName().toUpperCase() + " ===");
        System.out.println("Tabuleiro: " + config.getRows() + " x " + config.getColumns());

        while (true) {
            board.display();

            Player currentPlayer = players.get(currentPlayerIndex);
            System.out.printf("Vez de %s (%c)%n",
                    currentPlayer.getName(), currentPlayer.getSymbol());

            Position requestedPosition = requestPosition(config, board);

            try {
                config.getPlacementRule().applyMove(
                        board, requestedPosition, currentPlayer.getSymbol());
            } catch (InvalidMoveException exception) {
                System.out.println(exception.getMessage());
                continue;
            }

            if (config.getWinCondition().checkWin(board, currentPlayer.getSymbol())) {
                board.display();
                System.out.printf("PARABÉNS! %s (%c) VENCEU!%n",
                        currentPlayer.getName(), currentPlayer.getSymbol());
                return;
            }

            if (board.isFull()) {
                board.display();
                System.out.println("A PARTIDA TERMINOU EM EMPATE!");
                return;
            }

            currentPlayerIndex = (currentPlayerIndex + 1) % players.size();
        }
    }

    /**
     * Solicita a jogada de acordo com a mecânica definida na configuração:
     * posicionamento livre recebe linha e coluna; gravidade recebe coluna.
     */
    private Position requestPosition(GameConfig config, Board board) {
        while (true) {
            if ("GRAVITY".equalsIgnoreCase(config.getPlacementType())) {
                int column = readInteger("Escolha a coluna (1-" + board.getColumns() + "): ");
                return new Position(0, column - 1);
            }

            int row = readInteger("Escolha a linha (1-" + board.getRows() + "): ");
            int column = readInteger("Escolha a coluna (1-" + board.getColumns() + "): ");
            return new Position(row - 1, column - 1);
        }
    }

    private int readInteger(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException exception) {
                System.out.println("Entrada inválida. Digite um número inteiro.");
            }
        }
    }
}
