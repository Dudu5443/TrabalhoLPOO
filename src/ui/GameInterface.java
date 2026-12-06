package ui;

import engine.GameConfig;
import engine.GameEngine;
import engine.GameLoader;
import exceptions.InvalidConfigurationException;
import exceptions.InvalidMoveException;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import model.Board;
import model.Player;
import model.Position;

// Interface gráfica Swing. Toda a lógica de jogadas continua centralizada na GameEngine e nas regras existentes.
public class GameInterface extends JFrame {
    private static final int MAX_DIMENSION = 50;
    private static final char[] FALLBACK_SYMBOLS = {'X', 'O', '#', '@', '+', '*', '%', '&'};

    private final GameLoader loader = new GameLoader();
    private final GameEngine engine = new GameEngine();
    private final Path gamesDirectory = Paths.get("games");
    private final JLabel statusLabel = new JLabel("Escolha um jogo para começar.", SwingConstants.CENTER);
    private final JPanel boardPanel = new JPanel();
    private final JComboBox<Path> gameSelector = new JComboBox<>();
    private final JButton startButton = new JButton("Iniciar jogo");
    private final JButton menuButton = new JButton("Voltar ao menu");

    public GameInterface() {
        super("Board Game Engine");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(650, 500));
        setSize(900, 700);
        setLocationRelativeTo(null);
        buildWindow();
        loadAvailableGames();
    }

    private void buildWindow() {
        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        topPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 10, 15));
        JLabel title = new JLabel("BOARD GAME ENGINE", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 24));

        JPanel selectionPanel = new JPanel();
        gameSelector.setPreferredSize(new Dimension(300, 32));
        gameSelector.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(
                    JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Path path) {
                    setText(resolveGameDisplayName(path));
                }
                return this;
            }
        });

        selectionPanel.add(new JLabel("Jogo: "));
        selectionPanel.add(gameSelector);
        selectionPanel.add(startButton);
        selectionPanel.add(menuButton);
        topPanel.add(title, BorderLayout.NORTH);
        topPanel.add(selectionPanel, BorderLayout.CENTER);

        statusLabel.setFont(new Font("SansSerif", Font.BOLD, 17));
        statusLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        boardPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        add(topPanel, BorderLayout.NORTH);
        add(new JScrollPane(boardPanel), BorderLayout.CENTER);
        add(statusLabel, BorderLayout.SOUTH);

        startButton.addActionListener(event -> startSelectedGame());
        menuButton.addActionListener(event -> returnToMenu());
    }

    private String resolveGameDisplayName(Path path) {
        try {
            return loader.load(path).getGameName();
        } catch (InvalidConfigurationException e) {
            String fileName = path.getFileName().toString();
            return fileName.replaceFirst("(?i)\\.json$", "");
        }
    }

    private void loadAvailableGames() {
        gameSelector.removeAllItems();
        if (!Files.isDirectory(gamesDirectory)) {
            statusLabel.setText("Pasta 'games' não encontrada. Execute o programa na pasta principal do projeto.");
            startButton.setEnabled(false);
            return;
        }
        try (var files = Files.list(gamesDirectory)) {
            files.filter(Files::isRegularFile)
                    .filter(path -> path.toString().toLowerCase().endsWith(".json"))
                    .sorted(Comparator.comparing(path -> path.getFileName().toString()))
                    .forEach(gameSelector::addItem);
        } catch (IOException exception) {
            showError("Não foi possível listar os jogos: " + exception.getMessage());
        }
        startButton.setEnabled(gameSelector.getItemCount() > 0);
        if (gameSelector.getItemCount() == 0) {
            statusLabel.setText("Nenhum arquivo JSON foi encontrado na pasta games.");
        }
    }

    private void startSelectedGame() {
        Path selected = (Path) gameSelector.getSelectedItem();
        if (selected == null) return;

        try {
            GameConfig config = loader.load(selected);
            config = customizeBoard(config);
            if (config == null) return;
            config = customizePlayerCount(config);
            if (config == null) return;
            List<Player> players = createPlayers(config);
            if (players == null) return;

            engine.startGame(config, players);
            renderBoard();
            updateStatus();
        } catch (InvalidConfigurationException | IllegalArgumentException exception) {
            showError("Não foi possível iniciar o jogo: " + exception.getMessage());
        }
    }

    private GameConfig customizeBoard(GameConfig config) {
        if (!config.isAllowCustomBoardSize()) return config;
        int answer = JOptionPane.showConfirmDialog(this,
                "Tamanho padrão: " + config.getRows() + " x " + config.getColumns()
                        + "\nDeseja personalizar o tabuleiro?",
                "Personalizar tabuleiro", JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) return config;

        Integer rows = askInteger("Quantidade de linhas (1-" + MAX_DIMENSION + "):", 1, MAX_DIMENSION);
        if (rows == null) return null;
        Integer columns = askInteger("Quantidade de colunas (1-" + MAX_DIMENSION + "):", 1, MAX_DIMENSION);
        if (columns == null) return null;

        GameConfig updated = config.withBoardSize(rows, columns);
        int maxWin = Math.min(rows, columns);
        if (maxWin >= 2 && JOptionPane.showConfirmDialog(this,
                "A quantidade para vencer está em " + updated.getWinQuantity()
                        + ". Deseja alterá-la?", "Condição de vitória",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            Integer quantity = askInteger("Peças alinhadas para vencer (2-" + maxWin + "):", 2, maxWin);
            if (quantity == null) return null;
            updated = updated.withWinQuantity(quantity);
        }
        return updated;
    }

    private GameConfig customizePlayerCount(GameConfig config) {
        if (!config.isAllowCustomPlayerCount()) return config;
        int maxPlayers = Math.max(config.getSymbols().size(), FALLBACK_SYMBOLS.length);
        if (JOptionPane.showConfirmDialog(this,
                "Quantidade padrão de jogadores: " + config.getPlayerCount()
                        + "\nDeseja alterar a quantidade?", "Quantidade de jogadores",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return config;
        Integer count = askInteger("Quantidade de jogadores (2-" + maxPlayers + "):", 2, maxPlayers);
        return count == null ? null : config.withPlayerCount(count);
    }

    private Integer askInteger(String message, int min, int max) {
        while (true) {
            String input = JOptionPane.showInputDialog(this, message);
            if (input == null) return null;
            try {
                int value = Integer.parseInt(input.trim());
                if (value >= min && value <= max) return value;
            } catch (NumberFormatException ignored) { }
            showError("Digite um número inteiro entre " + min + " e " + max + ".");
        }
    }

    private List<Player> createPlayers(GameConfig config) {
        List<Player> players = new ArrayList<>();
        Set<Character> usedSymbols = new HashSet<>();
        for (int i = 0; i < config.getPlayerCount(); i++) {
            char defaultSymbol = resolveSymbol(i, config.getSymbols(), usedSymbols);
            String name;
            do {
                name = JOptionPane.showInputDialog(this,
                        "Nome do jogador " + (i + 1) + " (símbolo padrão '" + defaultSymbol + "'):",
                        "Jogadores", JOptionPane.QUESTION_MESSAGE);
                if (name == null) return null;
                name = name.trim();
                if (name.isEmpty()) showError("O nome não pode ficar vazio.");
            } while (name.isEmpty());

            char chosen = defaultSymbol;
            while (true) {
                String symbol = JOptionPane.showInputDialog(this,
                        "Símbolo para " + name + " (deixe vazio para '" + defaultSymbol + "'):",
                        "Símbolo do jogador", JOptionPane.QUESTION_MESSAGE);
                if (symbol == null) return null;
                symbol = symbol.trim();
                if (symbol.isEmpty()) break;
                if (symbol.length() == 1 && !usedSymbols.contains(symbol.charAt(0))) {
                    chosen = symbol.charAt(0);
                    break;
                }
                showError("Escolha um único caractere que ainda não esteja em uso.");
            }
            usedSymbols.add(chosen);
            players.add(new Player(name, chosen));
        }
        return players;
    }

    private char resolveSymbol(int index, List<Character> jsonSymbols, Set<Character> used) {
        if (index < jsonSymbols.size() && !used.contains(jsonSymbols.get(index))) return jsonSymbols.get(index);
        for (char symbol : jsonSymbols) if (!used.contains(symbol)) return symbol;
        for (char symbol : FALLBACK_SYMBOLS) if (!used.contains(symbol)) return symbol;
        return (char) ('A' + index);
    }

    private void renderBoard() {
        Board board = engine.getBoard();
        boardPanel.removeAll();
        int rows = board.getRows();
        int columns = board.getColumns();
        boardPanel.setLayout(new GridLayout(rows, columns, 5, 5));
        boolean gravity = "GRAVITY".equalsIgnoreCase(engine.getConfig().getPlacementType());

        for (int row = 0; row < rows; row++) {
            for (int column = 0; column < columns; column++) {
                final int selectedRow = row;
                final int selectedColumn = column;
                char piece = board.getPiece(new Position(row, column));
                JButton cell = new JButton(piece == ' ' ? " " : String.valueOf(piece));
                cell.setFont(new Font("SansSerif", Font.BOLD, 22));
                cell.setPreferredSize(new Dimension(62, 58));
                cell.setFocusPainted(false);
                cell.setEnabled(!engine.isFinished() && (gravity || piece == ' '));
                cell.addActionListener(event -> makeMove(selectedRow, selectedColumn));
                boardPanel.add(cell);
            }
        }
        boardPanel.revalidate();
        boardPanel.repaint();
    }

    private void makeMove(int row, int column) {
        try {
            // Na regra de gravidade, a regra existente usa a coluna e determina a linha final.
            engine.playMove(new Position(row, column));
            renderBoard();
            updateStatus();
            if (engine.isFinished()) {
                String message = engine.isDraw()
                        ? "A partida terminou em empate!"
                        : "Parabéns! " + engine.getWinner().getName() + " (" + engine.getWinner().getSymbol() + ") venceu!";
                JOptionPane.showMessageDialog(this, message, "Fim de partida", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (InvalidMoveException exception) {
            JOptionPane.showMessageDialog(this, exception.getMessage(), "Jogada inválida", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void updateStatus() {
        if (engine.isFinished()) {
            statusLabel.setText(engine.isDraw() ? "Empate!" : "Vencedor: " + engine.getWinner().getName());
        } else {
            Player current = engine.getCurrentPlayer();
            statusLabel.setText("Vez de " + current.getName() + " (" + current.getSymbol() + ")");
        }
    }

    private void returnToMenu() {
        boardPanel.removeAll();
        boardPanel.revalidate();
        boardPanel.repaint();
        statusLabel.setText("Escolha um jogo para começar.");
        loadAvailableGames();
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Atenção", JOptionPane.ERROR_MESSAGE);
    }
}