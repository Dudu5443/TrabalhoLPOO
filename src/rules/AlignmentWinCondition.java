package rules;

import model.Board;
import model.Position;

//Implementação de condição de vitória baseada no alinhamento consecutivo de N peças (horizontal, vertical ou diagonais).
//Generalização: Funciona dinamicamente para qualquer tamanho de tabuleiro e qualquer quantidade alvo (ex: 3 no Jogo da Velha, 4 no Connect Four, 5 no Gomoku).

public class AlignmentWinCondition implements WinCondition {
    private final int targetQuantity;

    public AlignmentWinCondition(int targetQuantity) {
        if (targetQuantity <= 0) {
            throw new IllegalArgumentException("A quantidade para vitória deve ser maior que zero.");
        }
        this.targetQuantity = targetQuantity;
    }

    @Override
    public boolean checkWin(Board board, char symbol) {
        int rows = board.getRows();
        int cols = board.getColumns();

        // Direções: Horizontal (0,1), Vertical (1,0), Diagonal Principal (1,1), Diagonal Secundária (1,-1)
        int[][] directions = {
            {0, 1},
            {1, 0},
            {1, 1},
            {1, -1}
        };

        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                if (board.getPiece(new Position(r, c)) != symbol) {
                    continue;
                }

                // Testa as 4 direções a partir de cada peça do jogador
                for (int[] dir : directions) {
                    if (countConsecutive(board, r, c, dir[0], dir[1], symbol) >= targetQuantity) {
                        return true;
                    }
                }
            }
        }

        return false;
    }

    //Conta quantas peças iguais existem em sequência a partir de (startRow, startCol) seguindo o vetor (dRow, dCol).
    private int countConsecutive(Board board, int startRow, int startCol, int dRow, int dCol, char symbol) {
        int count = 0;
        int r = startRow;
        int c = startCol;

        while (board.isInside(new Position(r, c)) && board.getPiece(new Position(r, c)) == symbol) {
            count++;
            r += dRow;
            c += dCol;
        }

        return count;
    }
}