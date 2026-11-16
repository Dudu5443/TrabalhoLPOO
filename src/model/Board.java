package model;

//Classe responsável por gerenciar a estrutura, estado e validações de um tabuleiro genérico (NxM).
//A matriz 'cells' é estritamente privada. Nenhuma classe externa modifica o tabuleiro diretamente; toda alteração ocorre via métodos da própria classe.
//Desacoplamento: Não possui regras específicas de nenhum jogo (como condições de vitória), apenas gerencia o espaço e as peças.

public class Board {
    private final int rows;
    private final int columns;
    private final char[][] cells;

    //Construtor do tabuleiro dinâmico. Inicializa a matriz com as dimensões informadas e preenche com espaços em branco.
    public Board(int rows, int columns) {
        if (rows <= 0 || columns <= 0) {
            throw new IllegalArgumentException("As dimensões do tabuleiro devem ser maiores que zero.");
        }
        this.rows = rows;
        this.columns = columns;
        this.cells = new char[rows][columns];

        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < columns; c++) {
                cells[r][c] = ' ';
            }
        }
    }

    //Retorna a quantidade de linhas do tabuleiro.
    public int getRows() {
        return rows;
    }

    //Retorna a quantidade de colunas do tabuleiro.
    public int getColumns() {
        return columns;
    }

    //Verifica se a coordenada recebida está dentro dos limites da matriz.
    public boolean isInside(Position position) {
        if (position == null) {
            return false;
        }
        return position.getRow() >= 0 && position.getRow() < rows
            && position.getColumn() >= 0 && position.getColumn() < columns;
    }

    //Verifica se a posição recebida está dentro dos limites e livre para receber uma jogada.
    public boolean isEmpty(Position position) {
        return isInside(position)
            && cells[position.getRow()][position.getColumn()] == ' ';
    }

    //Retorna o símbolo armazenado na posição informada (ou espaço em branco se estiver vazia).
    public char getPiece(Position position) {
        if (!isInside(position)) {
            throw new IndexOutOfBoundsException("Posição fora dos limites do tabuleiro.");
        }
        return cells[position.getRow()][position.getColumn()];
    }

    //Insere o símbolo do jogador na posição especificada, caso esteja vazia.
    public boolean placePiece(Position position, char symbol) {
        if (!isEmpty(position)) {
            return false;
        }
        cells[position.getRow()][position.getColumn()] = symbol;
        return true;
    }

    //Verifica se todas as células do tabuleiro foram preenchidas (condição de empate).
    public boolean isFull() {
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < columns; c++) {
                if (cells[r][c] == ' ') {
                    return false;
                }
            }
        }
        return true;
    }

    //Renderiza o tabuleiro no terminal adaptando-se dinamicamente a qualquer tamanho (rows x columns).
    public void display() {
        System.out.println();

        // Cabeçalho dinâmico com os índices das colunas
        System.out.print("    ");
        for (int c = 1; c <= columns; c++) {
            System.out.printf("%-4d", c);
        }
        System.out.println();

        for (int r = 0; r < rows; r++) {
            // Linha separadora superior
            System.out.print("  +");
            for (int c = 0; c < columns; c++) {
                System.out.print("---+");
            }
            System.out.println();

            // Conteúdo da linha com índice à esquerda
            System.out.printf("%-2d|", r + 1);
            for (int c = 0; c < columns; c++) {
                System.out.printf(" %c |", cells[r][c]);
            }
            System.out.println();
        }

        // Linha separadora inferior
        System.out.print("  +");
        for (int c = 0; c < columns; c++) {
            System.out.print("---+");
        }
        System.out.println("\n");
    }
}