import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        // Criando o tabuleiro e os jogadores
        Board board = new Board();
        Player player1 = new Player("Jogador 1", 'X');
        Player player2 = new Player("Jogador 2", 'O');

        Player currentPlayer = player1;
        boolean gameEnded = false;

        System.out.println("=================================");
        System.out.println("       BOARD GAME ENGINE         ");
        System.out.println("       Jogo: Jogo da Velha       ");
        System.out.println("=================================");

        while (!gameEnded) {
            board.display();
            System.out.printf("Turno de %s (%c)%n", currentPlayer.getName(), currentPlayer.getSymbol());

            int row = -1;
            int col = -1;
            boolean validMove = false;

            // Loop para garantir uma entrada válida do jogador
            while (!validMove) {
                try {
                    System.out.print("Informe a linha (1-3): ");
                    row = scanner.nextInt() - 1;

                    System.out.print("Informe a coluna (1-3): ");
                    col = scanner.nextInt() - 1;

                    Position position = new Position(row, col);

                    if (!board.isInside(position)) {
                        System.out.println("  Posição fora dos limites do tabuleiro! Tente novamente.\n");
                    } else if (!board.isEmpty(position)) {
                        System.out.println("  Essa posição já está ocupada! Escolha outra.\n");
                    } else {
                        board.placePiece(position, currentPlayer.getSymbol());
                        validMove = true;
                    }
                } catch (Exception e) {
                    System.out.println(" Entrada inválida! Digite apenas números inteiros entre 1 e 3.\n");
                    scanner.nextLine(); // Limpa o buffer do teclado em caso de texto
                }
            }

            // Checagem de Condição de Vitória
            if (board.hasWinningLine(currentPlayer.getSymbol())) {
                board.display();
                System.out.printf(" PARABÉNS! %s (%c) VENCEU O JOGO!%n", currentPlayer.getName(), currentPlayer.getSymbol());
                gameEnded = true;
            } 
            // Checagem de Empate
            else if (board.isFull()) {
                board.display();
                System.out.println(" O JOGO TERMINOU EM EMPATE!");
                gameEnded = true;
            } 
            // Alternar Turno
            else {
                currentPlayer = (currentPlayer == player1) ? player2 : player1;
            }
        }

        scanner.close();
    }
}