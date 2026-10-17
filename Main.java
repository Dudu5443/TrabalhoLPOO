import java.util.Scanner;

//Ponto de entrada da aplicação.
//Separação de Responsabilidades: A classe Main apenas cria os objetos necessários (instanciação) e inicia a execução, sem conter lógica do jogo.

public class Main {

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        System.out.println("JOGO DA VELHA");

        System.out.print("Digite o nome do jogador 1: ");
        String nome1 = scanner.nextLine();

        System.out.print("Digite o nome do jogador 2: ");
        String nome2 = scanner.nextLine();

        // Instanciação dos objetos de domínio
        Player player1 = new Player(nome1, 'X');
        Player player2 = new Player(nome2, 'O');

        Board board = new Board();

        // Instanciação do orquestrador do jogo via Injeção de Dependência
        JogoDaVelha jogo = new JogoDaVelha(
            board,
            player1,
            player2,
            scanner
        );

        // Início da partida
        jogo.iniciarJogo();

        scanner.close();
    }
}