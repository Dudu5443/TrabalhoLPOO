# Board Game Engine - LPOO

Projeto desenvolvido para a disciplina de **Linguagem de Programação Orientada a Objetos (LPOO)**.

A aplicação é uma engine genérica de jogos de tabuleiro executada no terminal. Ela carrega as características de cada jogo por arquivos JSON e utiliza regras configuráveis para posicionamento de peças e condição de vitória.

A engine atualmente inclui:
- **Jogo da Velha**: posicionamento livre e alinhamento de 3 peças.
- **Connect Four (Lig 4)**: posicionamento por gravidade e alinhamento de 4 peças.

## 1. Estrutura de arquivos

O projeto está organizado em pacotes dentro de `src/`, enquanto os arquivos compilados (`.class`) são direcionados para `bin/`:

```text
.
├── .gitignore
├── README.md
├── bin/
├── games/
│   ├── gamesconnectfour.json
│   └── gamesjogodavelha.json
└── src/
    ├── Main.java
    ├── engine/
    │   ├── GameConfig.java
    │   ├── GameEngine.java
    │   ├── GameLoader.java
    │   └── SquareSizeCommand.java
    ├── exceptions/
    │   ├── InvalidConfigurationException.java
    │   └── InvalidMoveException.java
    ├── model/
    │   ├── Board.java
    │   ├── Player.java
    │   └── Position.java
    └── rules/
        ├── AlignmentWinCondition.java
        ├── EmptyCellPlacementRule.java
        ├── GravityPlacementRule.java
        ├── PlacementRule.java
        └── WinCondition.java
```

| Arquivo / Pacote | Responsabilidade |
|---|---|
| `src/Main.java` | Apresenta o menu, carrega a configuração, cria os jogadores e inicia a engine. |
| `src/engine/GameEngine.java` | Controla o fluxo da partida, turnos, jogadas, vitória e empate, sem conter regras específicas de um jogo. |
| `src/engine/GameConfig.java` | Armazena as configurações carregadas do JSON e permite criar uma configuração com novas dimensões. |
| `src/engine/GameLoader.java` | Lê e valida os arquivos JSON e instancia as regras solicitadas. |
| `src/engine/SquareSizeCommand.java` | Interpreta o comando `squaresize` para alterar o tamanho do tabuleiro. |
| `src/model/Board.java` | Gerencia a matriz, as posições, as peças e a exibição do tabuleiro. |
| `src/model/Position.java` | Representa as coordenadas de uma jogada. |
| `src/model/Player.java` | Representa um jogador, seu nome e seu símbolo. |
| `src/rules/PlacementRule.java` | Contrato para regras de posicionamento. |
| `src/rules/EmptyCellPlacementRule.java` | Permite colocar uma peça em uma célula livre escolhida pelo jogador. |
| `src/rules/GravityPlacementRule.java` | Faz a peça cair para a posição vazia mais baixa da coluna escolhida. |
| `src/rules/WinCondition.java` | Contrato para condições de vitória. |
| `src/rules/AlignmentWinCondition.java` | Verifica alinhamentos horizontais, verticais e diagonais de N peças. |
| `src/exceptions/InvalidConfigurationException.java` | Representa erros encontrados nas configurações dos jogos. |
| `src/exceptions/InvalidMoveException.java` | Representa jogadas que não respeitam as regras. |
| `games/gamesjogodavelha.json` | Configuração inicial do Jogo da Velha. |
| `games/gamesconnectfour.json` | Configuração inicial do Connect Four. |

A antiga classe `JogoDaVelha.java` foi removida. A coordenação da partida agora é feita por `GameEngine.java`.

## 2. Arquitetura e fluxo de execução

1. `Main` apresenta o menu e recebe a escolha do jogo.
2. `GameLoader` carrega o JSON correspondente e cria um `GameConfig`.
3. `SquareSizeCommand` pode modificar as dimensões antes da partida.
4. `Main` cria os jogadores usando a quantidade e os símbolos definidos no JSON.
5. `GameEngine` cria o `Board` e inicia o ciclo de jogadas.
6. A `PlacementRule` aplica cada jogada conforme a mecânica do jogo.
7. A `WinCondition` verifica se algum jogador venceu.
8. A engine encerra a partida em caso de vitória ou empate.

## 3. Comando squaresize

O comando `squaresize` permite alterar as dimensões do tabuleiro antes do início da partida. Ele não altera o arquivo JSON original: a mudança vale somente para a partida iniciada naquela execução.

### Formatos aceitos

| Comando | Resultado |
|---|---|
| `squaresize 5` | Tabuleiro quadrado de 5 linhas por 5 colunas. |
| `squaresize 8` | Tabuleiro quadrado de 8 linhas por 8 colunas. |
| `squaresize 6x8` | Tabuleiro retangular de 6 linhas por 8 colunas. |
| `squaresize 6 8` | Tabuleiro retangular de 6 linhas por 8 colunas. |

As dimensões aceitas vão de 1 até 50 em cada lado. Pressionar ENTER mantém o tamanho padrão definido no JSON.

**Importante:** o comando altera somente o tamanho físico do tabuleiro. As demais regras permanecem conforme o JSON. Por exemplo, o Jogo da Velha continua exigindo alinhamento de 3 peças e o Connect Four continua exigindo alinhamento de 4 peças.

## 4. Configurações JSON

Os arquivos JSON definem:
- nome do jogo;
- quantidade de linhas e colunas;
- quantidade de jogadores e símbolos;
- regra de posicionamento (`EMPTY_POSITION` ou `GRAVITY`);
- condição de vitória (`ALIGNMENT`) e quantidade de peças alinhadas.

Para criar outro jogo compatível, pode-se adicionar um novo JSON com essas propriedades na pasta `games/` e incluir sua opção no menu de `Main.java`, desde que utilize regras já implementadas.

## 5. Como compilar e executar

É necessário ter o JDK instalado.

Abra o terminal na **pasta raiz do projeto** (onde ficam as pastas `src`, `bin` e `games`).

### Compilar

Para compilar o código-fonte e gerar os arquivos `.class` organizados por pacote dentro da pasta `bin`:

```bash
javac -d bin -sourcepath src src/Main.java
```

* **`-d bin`**: define `bin` como diretório de destino dos arquivos `.class`.
* **`-sourcepath src`**: indica onde localizar os pacotes internos (`engine`, `exceptions`, `model`, `rules`).

**Alternativas no Windows (compilando todos os `.java` explicitamente):**

* **PowerShell:**
  ```powershell
  javac -d bin (Get-ChildItem -Recurse -Filter *.java src).FullName
  ```
* **CMD (Prompt de Comando):**
  ```cmd
  dir /s /B src\*.java > sources.txt && javac -d bin @sources.txt && del sources.txt
  ```

### Executar

Ainda na **pasta raiz do projeto** (para que os caminhos relativos da pasta `games/` funcionem corretamente), execute:

```bash
java -cp bin Main
```

* **`-cp bin`**: informa à JVM onde encontrar a classe `Main` e os pacotes compilados.

## 6. Diagrama de classes

```mermaid
classDiagram
    class Main {
        +main(String[] args) void
    }
    class GameEngine {
        -Scanner scanner
        +start(GameConfig, List~Player~) void
    }
    class GameConfig {
        -String gameName
        -int rows
        -int columns
        -int playerCount
        -List~Character~ symbols
        -PlacementRule placementRule
        -WinCondition winCondition
        +withBoardSize(int, int) GameConfig
    }
    class GameLoader {
        +load(Path) GameConfig
    }
    class SquareSizeCommand {
        +apply(String, GameConfig) GameConfig
    }
    class Board {
        -int rows
        -int columns
        -char[][] cells
        +display() void
        +placePiece(Position, char) boolean
        +isFull() boolean
    }
    class Player {
        -String name
        -char symbol
    }
    class Position {
        -int row
        -int column
    }
    class PlacementRule {
        <<interface>>
        +applyMove(Board, Position, char) Position
    }
    class EmptyCellPlacementRule
    class GravityPlacementRule
    class WinCondition {
        <<interface>>
        +checkWin(Board, char) boolean
    }
    class AlignmentWinCondition

    Main --> GameLoader
    Main --> SquareSizeCommand
    Main --> GameEngine
    Main --> Player
    GameLoader --> GameConfig
    GameConfig --> PlacementRule
    GameConfig --> WinCondition
    GameEngine --> GameConfig
    GameEngine --> Board
    GameEngine --> Player
    PlacementRule <|.. EmptyCellPlacementRule
    PlacementRule <|.. GravityPlacementRule
    WinCondition <|.. AlignmentWinCondition
    Board --> Position
```