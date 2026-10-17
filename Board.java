//Classe responsável por gerenciar a estrutura, estado e validações do tabuleiro.
//A matriz 'cells' é estritamente privada. Nenhuma classe externa modifica o tabuleiro diretamente; toda alteração ocorre via métodos da própria classe.
//Validação de Regras do Espaço: O tabuleiro responde se uma posição é válida ou vazia (validação de regras do espaço).

public class Board {
    private static final int SIZE = 3;
    private final char[][] cells = new char[SIZE][SIZE];

    //Construtor do tabuleiro. Inicializa todas as células com espaço em branco.
    public Board() {
        for (int row = 0; row < SIZE; row++) {
            for (int column = 0; column < SIZE; column++) {
                cells[row][column] = ' ';
            }
        }
    }

    //Verifica se a coordenada recebida está dentro dos limites da matriz.
    public boolean isInside(Position position) {
        return position.getRow() >= 0 && position.getRow() < SIZE
            && position.getColumn() >= 0 && position.getColumn() < SIZE;
    }

    //Verifica se a posição recebida está livre para receber uma jogada.
    public boolean isEmpty(Position position) {
        return isInside(position)
            && cells[position.getRow()][position.getColumn()] == ' ';
    }

    //Insere o símbolo do jogador na posição especificada, caso esteja vazia.
    public boolean placePiece(Position position, char symbol) {
        if (!isEmpty(position)) {
            return false;
        }
        cells[position.getRow()][position.getColumn()] = symbol;
        return true;
    }

    //Checa se o símbolo informado formou uma linha, coluna ou diagonal completa.
    public boolean hasWinningLine(char symbol) {
        for (int i = 0; i < SIZE; i++) {
            // Checagem de linhas
            if (cells[i][0] == symbol && cells[i][1] == symbol && cells[i][2] == symbol) {
                return true;
            }
            // Checagem de colunas
            if (cells[0][i] == symbol && cells[1][i] == symbol && cells[2][i] == symbol) {
                return true;
            }
        }
        // Checagem das diagonais (principal e secundária)
        return (cells[0][0] == symbol && cells[1][1] == symbol && cells[2][2] == symbol)
            || (cells[0][2] == symbol && cells[1][1] == symbol && cells[2][0] == symbol);
    }

    //Verifica se todas as células do tabuleiro foram preenchidas (condição de empate).
    public boolean isFull() {
        for (int row = 0; row < SIZE; row++) {
            for (int column = 0; column < SIZE; column++) {
                if (cells[row][column] == ' ') {
                    return false;
                }
            }
        }
        return true;
    }

    //Renderiza o tabuleiro no terminal de forma visual.
    public void display() {
        System.out.println();
        System.out.println("    1   2   3");
        for (int row = 0; row < SIZE; row++) {
            System.out.printf("%d   %c | %c | %c%n", row + 1,
                printable(cells[row][0]), printable(cells[row][1]), printable(cells[row][2]));
            if (row < SIZE - 1) {
                System.out.println("   ---+---+---");
            }
        }
        System.out.println();
    }

    private char printable(char cell) {
        return cell == ' ' ? ' ' : cell;
    }
}