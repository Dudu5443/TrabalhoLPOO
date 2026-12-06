package rules;

import model.Board;
import model.Position;

// Condição de vitória: vence quem ocupar os quatro cantos do tabuleiro.
public class CornersWinCondition implements WinCondition {

    @Override
    public boolean checkWin(Board board, char symbol) {
        int rows = board.getRows();
        int columns = board.getColumns();
        if (rows < 2 || columns < 2) {
            return false;
        }

        return board.getPiece(new Position(0, 0)) == symbol
                && board.getPiece(new Position(0, columns - 1)) == symbol
                && board.getPiece(new Position(rows - 1, 0)) == symbol
                && board.getPiece(new Position(rows - 1, columns - 1)) == symbol;
    }
}