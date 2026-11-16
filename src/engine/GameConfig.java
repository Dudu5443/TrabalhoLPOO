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
    private final int playerCount;
    private final List<Character> symbols;
    private final String placementType;
    private final PlacementRule placementRule;
    private final WinCondition winCondition;

    public GameConfig(
            String gameName,
            int rows,
            int columns,
            int playerCount,
            List<Character> symbols,
            String placementType,
            PlacementRule placementRule,
            WinCondition winCondition) {
        this.gameName = gameName;
        this.rows = rows;
        this.columns = columns;
        this.playerCount = playerCount;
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

    public int getPlayerCount() {
        return playerCount;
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

    //Retorna uma nova configuração com outras dimensões de tabuleiro, preservando jogadores, símbolos e regras do jogo.
    public GameConfig withBoardSize(int newRows, int newColumns) {
        if (newRows <= 0 || newColumns <= 0) {
            throw new IllegalArgumentException("As dimensões devem ser maiores que zero.");
        }
        return new GameConfig(
            gameName,
            newRows,
            newColumns,
            playerCount,
            symbols,
            placementType,
            placementRule,
            winCondition
        );
    }
}