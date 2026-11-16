package exceptions;

//Exceção personalizada lançada quando um jogador tenta realizar uma jogada proibida pelas regras do jogo.
//Tratamento de Exceções: Permite que a Engine capture erros de jogada de forma controlada sem encerrar o programa abruptamente.

public class InvalidMoveException extends Exception {
    public InvalidMoveException(String message) {
        super(message);
    }
}