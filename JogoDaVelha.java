
import java.util.Scanner;

public class JogoDaVelha {

    private Board board;
    private Player player1;
    private Player player2;
    private Player currentPlayer;
    private Scanner scanner;

    public JogoDaVelha(Board board, Player player1,
                       Player player2, Scanner scanner) {

        this.board = board;
        this.player1 = player1;
        this.player2 = player2;
        this.scanner = scanner;

        this.currentPlayer = player1;
    }

    public void iniciarJogo() {

        System.out.println("BOARD GAME ENGINE");
        System.out.println("Jogo: Jogo da Velha");

        while (true) {

            board.display();

            System.out.printf(
                "Turno de %s (%c)%n",
                currentPlayer.getName(),
                currentPlayer.getSymbol()
            );

            Position position = solicitarPosicao();

            board.placePiece(
                position,
                currentPlayer.getSymbol()
            );

            if (board.hasWinningLine(currentPlayer.getSymbol())) {

                board.display();

                System.out.printf(
                    "PARABÉNS! %s (%c) VENCEU O JOGO!%n",
                    currentPlayer.getName(),
                    currentPlayer.getSymbol()
                );

                break;
            }

            if (board.isFull()) {

                board.display();

                System.out.println("O JOGO TERMINOU EM EMPATE!");

                break;
            }

            alternarJogador();
        }
    }

    private Position solicitarPosicao() {

        while (true) {

            int row = lerInteiro("Informe a linha (1-3): ");
            int column = lerInteiro("Informe a coluna (1-3): ");

            Position position = new Position(row - 1, column - 1);

            if (!board.isInside(position)) {

                System.out.println(
                    "Posição fora dos limites do tabuleiro! Tente novamente.\n"
                );

            } else if (!board.isEmpty(position)) {

                System.out.println(
                    "Essa posição já está ocupada! Escolha outra.\n"
                );

            } else {

                return position;
            }
        }
    }

    private int lerInteiro(String mensagem) {

        while (true) {

            System.out.print(mensagem);

            String entrada = scanner.nextLine();

            try {

                return Integer.parseInt(entrada.trim());

            } catch (NumberFormatException e) {

                System.out.println(
                    "Entrada inválida! Digite um número inteiro.\n"
                );
            }
        }
    }

    private void alternarJogador() {

        if (currentPlayer == player1) {

            currentPlayer = player2;

        } else {

            currentPlayer = player1;
        }
    }
}
