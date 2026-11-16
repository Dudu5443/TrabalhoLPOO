package rules;

import model.Board;

//Interface que define o contrato para as condições de vitória da Engine.
//Polimorfismo: Desacopla a verificação de vitória do tabuleiro, permitindo suportar diferentes objetivos de jogo no futuro.

public interface WinCondition {
    //Verifica se o símbolo informado atingiu a condição de vitória no estado atual do tabuleiro.
    boolean checkWin(Board board, char symbol);
}