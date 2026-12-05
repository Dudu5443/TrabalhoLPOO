package engine;

import exceptions.InvalidMoveException;
import java.util.List;
import java.util.Scanner;
import model.Board;
import model.Player;
import model.Position;

// Motor genérico de execução da partida.
// Pode ser utilizado pelo terminal ou por uma interface gráfica, sem duplicar as regras.
public class GameEngine {
    private final Scanner scanner;
    private Board board;
    private GameConfig config;
    private List<Player> players;
    private int currentPlayerIndex;
    private Player winner;
    private boolean finished;
    private boolean draw;

    // Construtor utilizado pelo modo de terminal.
    public GameEngine(Scanner scanner) {
        this.scanner = scanner;
    }

    // Construtor utilizado pela interface gráfica.
    public GameEngine() {
        this.scanner = null;
    }

    // Prepara uma partida sem iniciar um loop bloqueante; a interface controla as jogadas.
    public void startGame(GameConfig config, List<Player> players) {
        if (config == null || players == null || players.size() < 2) {
            throw new IllegalArgumentException("A partida precisa de uma configuração e pelo menos dois jogadores.");
        }
        this.config = config;
        this.players = List.copyOf(players);
        this.board = new Board(config.getRows(), config.getColumns());
        this.currentPlayerIndex = 0;
        this.winner = null;
        this.finished = false;
        this.draw = false;
    }

    // Executa uma jogada aplicando as mesmas regras configuradas no JSON.
    public void playMove(Position requestedPosition) throws InvalidMoveException {
        if (board == null || finished) {
            throw new IllegalStateException("Não existe uma partida em andamento.");
        }

        Player current = getCurrentPlayer();
        config.getPlacementRule().applyMove(board, requestedPosition, current.getSymbol());

        if (config.getWinCondition().checkWin(board, current.getSymbol())) {
            winner = current;
            finished = true;
            return;
        }

        if (board.isFull()) {
            draw = true;
            finished = true;
            return;
        }

        currentPlayerIndex = (currentPlayerIndex + 1) % players.size();
    }

    public Board getBoard() { return board; }
    public GameConfig getConfig() { return config; }
    public List<Player> getPlayers() { return players; }
    public Player getCurrentPlayer() { return players == null || players.isEmpty() ? null : players.get(currentPlayerIndex); }
    public Player getWinner() { return winner; }
    public boolean isFinished() { return finished; }
    public boolean isDraw() { return draw; }

    // Mantém a execução tradicional pelo terminal.
    public void start(GameConfig config, List<Player> players) {
        if (scanner == null) {
            throw new IllegalStateException("Este GameEngine foi criado para uso gráfico.");
        }
        startGame(config, players);
        System.out.println("\n=== " + config.getGameName().toUpperCase() + " ===");
        System.out.println("Tabuleiro: " + config.getRows() + " x " + config.getColumns());

        while (!finished) {
            board.display();
            Player current = getCurrentPlayer();
            System.out.printf("Vez de %s (%c)%n", current.getName(), current.getSymbol());
            Position position = requestPosition(config, board);
            try {
                playMove(position);
            } catch (InvalidMoveException exception) {
                System.out.println(exception.getMessage());
            }
        }

        board.display();
        if (winner != null) {
            System.out.printf("PARABÉNS! %s (%c) VENCEU!%n", winner.getName(), winner.getSymbol());
        } else {
            System.out.println("A PARTIDA TERMINOU EM EMPATE!");
        }
    }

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
