# Board Game Engine - Checkpoint 1

Projeto desenvolvido para a disciplina de **Linguagem de Programação Orientada a Objetos (LPOO 2026.2)** — POLI/UPE[cite: 1].

Este repositório contém a primeira etapa do desenvolvimento de uma Game Engine para jogos de tabuleiro[cite: 1, 8]. Nesta fase inicial, implementamos uma versão funcional do **Jogo da Velha (Tic-Tac-Toe)** executável via terminal, com foco na aplicação dos conceitos primordiais da Programação Orientada a Objetos (POO)[cite: 2, 8].

# Arquitetura e Estrutura de Classes
A solução foi modelada com divisão clara de responsabilidades:

- `Position`: Classe imutável que representa as coordenadas `(row, column)` no tabuleiro[cite: 4].
- `Player`: Encapsula os dados do jogador (nome e símbolo `'X'` ou `'O'`)[cite: 4].
- `Board`: Gerencia a matriz do tabuleiro, validação de limites, ocupação de células, checagem de linhas vitoriosas e exibição no terminal[cite: 4, 6].
- `Main`: Ponto de entrada da aplicação que orquestra o fluxo da partida, leitura de jogadas do terminal, tratamento de exceções de entrada e alternância de turnos.