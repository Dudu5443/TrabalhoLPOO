package engine;

import java.util.Collections;
import java.util.List;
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

    public WinCondition getWinCondition() {
        return winCondition;
    }

    //Retorna uma nova configuração com outras dimensões de tabuleiro.
    public GameConfig withBoardSize(int newRows, int newColumns) {
        if (newRows <= 0 || newColumns <= 0) {
            throw new IllegalArgumentException("As dimensões devem ser maiores que zero.");
        }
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
            winCondition
        );
    }

    //Retorna uma nova configuração com a quantidade de jogadores escolhida pelo usuário.
    public GameConfig withPlayerCount(int newPlayerCount) {
        if (newPlayerCount < 2 || newPlayerCount > symbols.size()) {
            throw new IllegalArgumentException(
                "A quantidade de jogadores deve estar entre 2 e " + symbols.size() + "."
            );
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
            winCondition
        );
    }
}