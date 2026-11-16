package rules;

import exceptions.InvalidMoveException;
import model.Board;
import model.Position;

//Interface que define o contrato para as regras de posicionamento de peças no tabuleiro.
//Polimorfismo: Permite que a GameEngine execute diferentes mecânicas de jogada (como clique livre ou gravidade) sem conhecer a implementação concreta.

public interface PlacementRule {
    //Valida e aplica a jogada no tabuleiro a partir da coordenada informada pelo usuário, retornando a posição final onde a peça foi colocada.
    Position applyMove(Board board, Position requestedPosition, char symbol) throws InvalidMoveException;
}