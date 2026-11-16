package engine;

import java.util.Collections;
import java.util.List;
import rules.AlignmentWinCondition;
import rules.PlacementRule;
import rules.WinCondition;

//Classe que encapsula todos os dados carregados e validados a partir do arquivo de configuração JSON.
//Separação de Responsabilidades: Separa os metadados da configuração da execução da partida na GameEngine.

public class GameConfig {
    private final String gameName;
    private final int rows;
    private final int columns;
    private final boolean allowCustomBoardSize;
    private final int playerCount;
    private final boolean allowCustomPlayerCount;
    private final List<Character> symbols;
    private final String placementType;
    private final PlacementRule placementRule;
    private final String winType;
    private final int winQuantity;
    private final WinCondition winCondition;

    public GameConfig(
            String gameName,
            int rows,
            int columns,
            boolean allowCustomBoardSize,
            int playerCount,
            boolean allowCustomPlayerCount,
            List<Character> symbols,
            String placementType,
            PlacementRule placementRule,
            String winType,
            int winQuantity,
            WinCondition winCondition) {
        this.gameName = gameName;
        this.rows = rows;
        this.columns = columns;
        this.allowCustomBoardSize = allowCustomBoardSize;
        this.playerCount = playerCount;
        this.allowCustomPlayerCount = allowCustomPlayerCount;
        this.symbols = Collections.unmodifiableList(symbols);
        this.placementType = placementType;
        this.placementRule = placementRule;
        this.winType = winType;
        this.winQuantity = winQuantity;
        this.winCondition = winCondition;
    }

    public String getGameName() {
        return gameName;
    }

    public int getRows() {
        return rows;
    }

    public int getColumns() {
        return columns;
    }

    public boolean isAllowCustomBoardSize() {
        return allowCustomBoardSize;
    }

    public int getPlayerCount() {
        return playerCount;
    }

    public boolean isAllowCustomPlayerCount() {
        return allowCustomPlayerCount;
    }

    public List<Character> getSymbols() {
        return symbols;
    }

    public String getPlacementType() {
        return placementType;
    }

    public PlacementRule getPlacementRule() {
        return placementRule;
    }

    public String getWinType() {
        return winType;
    }

    public int getWinQuantity() {
        return winQuantity;
    }

    public WinCondition getWinCondition() {
        return winCondition;
    }

    //Retorna uma nova configuração com outras dimensões de tabuleiro, ajustando a condição de vitória proporcionalmente.
    public GameConfig withBoardSize(int newRows, int newColumns) {
        if (newRows <= 0 || newColumns <= 0) {
            throw new IllegalArgumentException("As dimensões devem ser maiores que zero.");
        }

        int updatedWinQuantity = winQuantity;
        int maxPossibleAlignment = Math.min(newRows, newColumns);

        // Se o jogo padrão exige alinhar uma linha/coluna inteira (ex: Jogo da Velha 3x3 -> 3),
        // ao mudar para NxN (ex: 5x5) ajusta automaticamente para N (5).
        if (rows == columns && winQuantity == rows && newRows == newColumns) {
            updatedWinQuantity = newRows;
        } else if (updatedWinQuantity > maxPossibleAlignment) {
            // Garante que a condição de vitória nunca seja maior que o novo tabuleiro
            updatedWinQuantity = maxPossibleAlignment;
        }

        WinCondition updatedWinCondition = "ALIGNMENT".equalsIgnoreCase(winType)
                ? new AlignmentWinCondition(updatedWinQuantity)
                : winCondition;

        return new GameConfig(
            gameName,
            newRows,
            newColumns,
            allowCustomBoardSize,
            playerCount,
            allowCustomPlayerCount,
            symbols,
            placementType,
            placementRule,
            winType,
            updatedWinQuantity,
            updatedWinCondition
        );
    }

    //Retorna uma nova configuração com a quantidade de peças para vitória personalizada.
    public GameConfig withWinQuantity(int newWinQuantity) {
        int maxPossibleAlignment = Math.min(rows, columns);
        if (newWinQuantity < 2 || newWinQuantity > maxPossibleAlignment) {
            throw new IllegalArgumentException(
                "A quantidade para vitória deve estar entre 2 e " + maxPossibleAlignment + "."
            );
        }

        WinCondition updatedWinCondition = "ALIGNMENT".equalsIgnoreCase(winType)
                ? new AlignmentWinCondition(newWinQuantity)
                : winCondition;

        return new GameConfig(
            gameName,
            rows,
            columns,
            allowCustomBoardSize,
            playerCount,
            allowCustomPlayerCount,
            symbols,
            placementType,
            placementRule,
            winType,
            newWinQuantity,
            updatedWinCondition
        );
    }

    //Retorna uma nova configuração com a quantidade de jogadores escolhida pelo usuário.
    public GameConfig withPlayerCount(int newPlayerCount) {
        if (newPlayerCount < 2) {
            throw new IllegalArgumentException("A quantidade mínima de jogadores é 2.");
        }
        return new GameConfig(
            gameName,
            rows,
            columns,
            allowCustomBoardSize,
            newPlayerCount,
            allowCustomPlayerCount,
            symbols,
            placementType,
            placementRule,
            winType,
            winQuantity,
            winCondition
        );
    }
}