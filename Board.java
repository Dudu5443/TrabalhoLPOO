public class Board {
    private static final int SIZE = 3;
    private final char[][] cells = new char[SIZE][SIZE];

    public Board() {
        for (int row = 0; row < SIZE; row++) {
            for (int column = 0; column < SIZE; column++) {
                cells[row][column] = ' ';
            }
        }
    }

    public boolean isInside(Position position) {
        return position.getRow() >= 0 && position.getRow() < SIZE
            && position.getColumn() >= 0 && position.getColumn() < SIZE;
    }

    public boolean isEmpty(Position position) {
        return isInside(position)
            && cells[position.getRow()][position.getColumn()] == ' ';
    }

    public boolean placePiece(Position position, char symbol) {
        if (!isEmpty(position)) {
            return false;
        }
        cells[position.getRow()][position.getColumn()] = symbol;
        return true;
    }

    public boolean hasWinningLine(char symbol) {
        for (int i = 0; i < SIZE; i++) {
            if (cells[i][0] == symbol && cells[i][1] == symbol && cells[i][2] == symbol) {
                return true;
            }
            if (cells[0][i] == symbol && cells[1][i] == symbol && cells[2][i] == symbol) {
                return true;
            }
        }
        return (cells[0][0] == symbol && cells[1][1] == symbol && cells[2][2] == symbol)
            || (cells[0][2] == symbol && cells[1][1] == symbol && cells[2][0] == symbol);
    }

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
