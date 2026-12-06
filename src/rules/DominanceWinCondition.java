package rules;

import model.Board;
import model.Position;

// Condição de vitória: quando o tabuleiro enche, vence quem tiver mais peças que todos os adversários.
public class DominanceWinCondition implements WinCondition {

    @Override
    public boolean checkWin(Board board, char symbol) {
        if (!board.isFull()) {
            return false;
        }

        int[] counts = new int[Character.MAX_VALUE + 1];
        int targetCount = 0;

        for (int row = 0; row < board.getRows(); row++) {
            for (int col = 0; col < board.getColumns(); col++) {
                char piece = board.getPiece(new Position(row, col));
                if (piece != ' ') {
                    counts[piece]++;
                    if (piece == symbol) {
                        targetCount++;
                    }
                }
            }
        }

        if (targetCount == 0) {
            return false;
        }

        for (int piece = 0; piece < counts.length; piece++) {
            if (piece != symbol && counts[piece] >= targetCount) {
                return false;
            }
        }
        return true;
    }
}