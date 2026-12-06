package engine;

import exceptions.InvalidMoveException;
import java.util.Collections;
import java.util.List;
import java.util.Scanner;
import model.Board;
import model.Player;
import model.Position;

//Motor genérico de execução da partida.
//Polimorfismo e Desacoplamento: Suporta tanto o modo terminal quanto interfaces gráficas sem conhecer regras específicas de nenhum jogo.

public class GameEngine {
    private final Scanner scanner;
    private GameConfig config;
    private Board board;
    private List<Player> players;
    private int currentPlayerIndex;
    private boolean finished;
    private boolean draw;
    private Player winner;

    // Construtor usado pela Interface Gráfica (UI)
    public GameEngine() {
        this.scanner = null;
    }

    // Construtor usado pelo modo Terminal
    public GameEngine(Scanner scanner) {
        this.scanner = scanner;
    }

    // Inicializa o estado de uma nova partida (usado por ambos os modos)
    public void startGame(GameConfig config, List<Player> players) {
        if (config == null || players == null || players.size() < 2) {
            throw new IllegalArgumentException("Configuração e pelo menos 2 jogadores são obrigatórios.");
        }
        this.config = config;
        this.players = Collections.unmodifiableList(players);
        this.board = new Board(config.getRows(), config.getColumns());
        this.currentPlayerIndex = 0;
        this.finished = false;
        this.draw = false;
        this.winner = null;
    }

    // Executa uma única jogada e atualiza o estado da partida (usado pela Interface Gráfica e pelo Terminal)
    public Position playMove(Position requestedPosition) throws InvalidMoveException {
        if (finished) {
            throw new InvalidMoveException("A partida já foi encerrada.");
        }

        Player currentPlayer = getCurrentPlayer();
        Position appliedPosition = config.getPlacementRule().applyMove(
                board, requestedPosition, currentPlayer.getSymbol());

        if (config.getWinCondition().checkWin(board, currentPlayer.getSymbol())) {
            finished = true;
            winner = currentPlayer;
            return appliedPosition;
        }

        if (board.isFull()) {
            finished = true;
            draw = true;
            return appliedPosition;
        }

        currentPlayerIndex = (currentPlayerIndex + 1) % players.size();
        return appliedPosition;
    }

    // Inicia e executa o loop completo da partida no terminal até haver vencedor ou empate
    public void start(GameConfig config, List<Player> players) {
        if (scanner == null) {
            throw new IllegalStateException("Scanner não configurado para execução no terminal.");
        }

        startGame(config, players);

        System.out.println("\n=== " + config.getGameName().toUpperCase() + " ===");
        System.out.println("Tabuleiro: " + config.getRows() + " x " + config.getColumns());

        while (!finished) {
            board.display();

            Player currentPlayer = getCurrentPlayer();
            System.out.printf("Vez de %s (%c)%n",
                    currentPlayer.getName(), currentPlayer.getSymbol());

            Position requestedPosition = requestPosition(config, board);

            try {
                playMove(requestedPosition);
            } catch (InvalidMoveException exception) {
                System.out.println(exception.getMessage());
            }
        }

        board.display();
        if (draw) {
            System.out.println("A PARTIDA TERMINOU EM EMPATE!");
        } else if (winner != null) {
            System.out.printf("PARABÉNS! %s (%c) VENCEU!%n",
                    winner.getName(), winner.getSymbol());
        }
    }

    public GameConfig getConfig() {
        return config;
    }

    public Board getBoard() {
        return board;
    }

    public Player getCurrentPlayer() {
        return players.get(currentPlayerIndex);
    }

    public boolean isFinished() {
        return finished;
    }

    public boolean isDraw() {
        return draw;
    }

    public Player getWinner() {
        return winner;
    }

    // Solicita a jogada no terminal conforme a mecânica definida na configuração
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

    // Garante a leitura segura de números inteiros no terminal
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