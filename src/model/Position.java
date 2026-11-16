package model;

//Classe que representa uma coordenada espacial (linha, coluna) dentro do tabuleiro
//Os atributos row e column são 'final', garantindo que uma posição criada não seja alterada indesejadamente.
//Uso do encapsulamento, isto é, atributos privados acessíveis apenas por getters.

public class Position {
    private final int row;
    private final int column;

    public Position(int row, int column) {
        this.row = row;
        this.column = column;
    }

    public int getRow() { 
        return row; 
    }
    
    public int getColumn() { 
        return column; 
    }
}