# Board Game Engine - Checkpoint 1

Projeto desenvolvido para a disciplina de **Linguagem de Programação Orientada a Objetos (LPOO 2026.2)** — POLI/UPE

Este repositório contém a primeira etapa do desenvolvimento de uma Game Engine para jogos de tabuleiro. Nesta fase inicial, implementamos uma versão funcional do **Jogo da Velha** executável via terminal, com foco na aplicação dos conceitos primordiais da Programação Orientada a Objetos (POO).

# Arquitetura e Estrutura de Classes

A solução foi organizada em cinco classes, com responsabilidades independentes e integradas:

- Main: ponto de entrada da aplicação. Cria os jogadores, o tabuleiro e inicia a partida.
- JogoDaVelha: controla o fluxo do jogo, solicita as jogadas, valida as entradas, alterna os jogadores e verifica as condições de encerramento.
- Player: representa os jogadores, armazenando seus nomes e símbolos ("X" ou "O").
- Board: gerencia a matriz do tabuleiro, valida posições, registra jogadas e verifica vitória ou empate.
- Position: representa as coordenadas ("row" e "column") de cada jogada.

Diagrama de Classes

O diagrama apresenta a estrutura das classes, seus principais atributos, métodos e relacionamentos.

classDiagram
    class Main {
        +main(String[] args) void
    }

    class JogoDaVelha {
        -Board board
        -Player player1
        -Player player2
        -Player currentPlayer
        -Scanner scanner
        +JogoDaVelha(Board, Player, Player, Scanner)
        +iniciarJogo() void
        -solicitarPosicao() Position
        -lerInteiro(String) int
        -alternarJogador() void
    }

    class Player {
        -String name
        -char symbol
        +Player(String, char)
        +getName() String
        +getSymbol() char
    }

    class Board {
        -int SIZE
        -char[][] cells
        +Board()
        +isInside(Position) boolean
        +isEmpty(Position) boolean
        +placePiece(Position, char) boolean
        +hasWinningLine(char) boolean
        +isFull() boolean
        +display() void
    }

    class Position {
        -int row
        -int column
        +Position(int, int)
        +getRow() int
        +getColumn() int
    }

    Main ..> JogoDaVelha : cria e inicia
    Main ..> Player : cria jogadores
    Main ..> Board : cria tabuleiro
    JogoDaVelha --> Player : controla turnos
    JogoDaVelha --> Board : controla partida
    JogoDaVelha ..> Position : cria jogadas
    Board ..> Position : valida coordenadas
