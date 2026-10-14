import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        System.out.println("JOGO DA VELHA");

        System.out.print("Digite o nome do jogador 1: ");
        String nome1 = scanner.nextLine();

        System.out.print("Digite o nome do jogador 2: ");
        String nome2 = scanner.nextLine();

        Player player1 = new Player(nome1, 'X');
        Player player2 = new Player(nome2, 'O');

        Board board = new Board();

        JogoDaVelha jogo = new JogoDaVelha(
            board,
            player1,
            player2,
            scanner
        );

        jogo.iniciarJogo();

        scanner.close();
    }
}
