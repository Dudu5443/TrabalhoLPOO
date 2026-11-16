package model;

//Classe que representa um jogador da partida
//Uso de encapsulamento para proteger os dados do jogador (nome e símbolo) impedindo que outras partes do código alterem esses valores após a instanciação.
//Responsabilidade Única (SRP): Apenas armazena e fornece os dados do jogador

public class Player {

    private final String name;
    private final char symbol;

    public Player(String name, char symbol) {
        this.name = name;
        this.symbol = symbol;
    }

    public String getName() {
        return name;
    }

    public char getSymbol() {
        return symbol;
    }
}