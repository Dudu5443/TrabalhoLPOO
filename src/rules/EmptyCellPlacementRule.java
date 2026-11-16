package rules;

import exceptions.InvalidMoveException;
import model.Board;
import model.Position;

//Implementação da regra de posicionamento livre (ex: Jogo da Velha, Gomoku).
//A peça é colocada exatamente na linha e coluna solicitadas, desde que a célula esteja dentro dos limites e vazia.

public class EmptyCellPlacementRule implements PlacementRule {

    @Override
    public Position applyMove(Board board, Position requestedPosition, char symbol) throws InvalidMoveException {
        if (!board.isInside(requestedPosition)) {
            throw new InvalidMoveException("Posição fora dos limites do tabuleiro! Tente novamente.");
        }

        if (!board.isEmpty(requestedPosition)) {
            throw new InvalidMoveException("Essa posição já está ocupada! Escolha outra.");
        }

        board.placePiece(requestedPosition, symbol);
        return requestedPosition;
    }
}