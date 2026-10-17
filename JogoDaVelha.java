import java.util.Scanner;

//Classe responsável pela orquestração do jogo: controle de turnos, fluxo de partidas, solicitação de jogadas e verificação das condições de encerramento.
//Recebe o Board, Players e Scanner pelo construtor, aumentando o desacoplamento e facilitando a reutilização dos componentes(Injeção de dependência.)
//Controle de Fluxo: Isola a regra do loop do jogo da classe Main.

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

    //Inicia o loop principal do jogo no terminal.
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

            // Solicita e valida uma coordenada válida do usuário
            Position position = solicitarPosicao();

            // Aplica a jogada no tabuleiro
            board.placePiece(
                position,
                currentPlayer.getSymbol()
            );

            // Verifica se a jogada atual resultou em vitória
            if (board.hasWinningLine(currentPlayer.getSymbol())) {

                board.display();

                System.out.printf(
                    "PARABÉNS! %s (%c) VENCEU O JOGO!%n",
                    currentPlayer.getName(),
                    currentPlayer.getSymbol()
                );

                break;
            }

            // Verifica se o tabuleiro preencheu totalmente sem vencedores (empate)
            if (board.isFull()) {

                board.display();

                System.out.println("O JOGO TERMINOU EM EMPATE!");

                break;
            }

            // Transfere a vez para o próximo jogador
            alternarJogador();
        }
    }

    //Solicita repetidamente a linha e coluna até o jogador fornecer uma posição válida e livre.
    private Position solicitarPosicao() {

        while (true) {

            int row = lerInteiro("Informe a linha (1-3): ");
            int column = lerInteiro("Informe a coluna (1-3): ");

            // Converte de índice 1-based (visão do usuário) para 0-based (matriz em Java)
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

    //Trata a leitura do terminal garantindo resiliência contra entradas não numéricas (evita NumberFormatException e travamento do programa).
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

    //Alterna a vez entre player1 e player2.
    private void alternarJogador() {

        if (currentPlayer == player1) {

            currentPlayer = player2;

        } else {

            currentPlayer = player1;
        }
    }
}