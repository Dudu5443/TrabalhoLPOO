package rules;

import exceptions.InvalidMoveException;
import model.Board;
import model.Position;

//Implementação da regra de posicionamento com gravidade (ex: Connect Four / Ligue 4).
//O jogador escolhe apenas a coluna desejada e a peça cai automaticamente até a linha vazia mais baixa disponível.

public class GravityPlacementRule implements PlacementRule {

    @Override
    public Position applyMove(Board board, Position requestedPosition, char symbol) throws InvalidMoveException {
        int col = requestedPosition.getColumn();

        if (col < 0 || col >= board.getColumns()) {
            throw new InvalidMoveException("Coluna fora dos limites do tabuleiro! Tente novamente.");
        }

        // Percorre a coluna de baixo para cima procurando a primeira célula vazia
        for (int row = board.getRows() - 1; row >= 0; row--) {
            Position candidate = new Position(row, col);
            if (board.isEmpty(candidate)) {
                board.placePiece(candidate, symbol);
                return candidate;
            }
        }

        throw new InvalidMoveException("Esta coluna já está completamente cheia! Escolha outra.");
    }
}