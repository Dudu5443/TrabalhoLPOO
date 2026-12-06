# Board Game Engine - LPOO

Projeto desenvolvido para a disciplina de **Linguagem de Programação Orientada a Objetos (LPOO)**.

A aplicação é uma engine genérica de jogos de tabuleiro executada no terminal e também com suporte opcional a interface gráfica (Swing). Ela carrega as características de cada jogo por arquivos JSON e utiliza regras configuráveis e polimórficas para posicionamento de peças e condição de vitória.

A engine atualmente inclui:
- **Jogo da Velha**: posicionamento livre e alinhamento de 3 peças.
- **Connect Four (Lig 4)**: posicionamento por gravidade e alinhamento de 4 peças.
- **Arena Caótica**: tabuleiro largo para até 5 jogadores simultâneos e alinhamento de 4 peças.
- **Batalha de Torres**: tabuleiro vertical `10x3` com gravidade e alinhamento de 3 peças.
- **Corredor Tático**: tabuleiro horizontal `3x12` com alinhamento de 4 peças.
- **Conquista dos Cantos**: tabuleiro `4x4` onde vence quem conquistar os 4 cantos extremos simultaneamente (`CORNERS`).

## 1. Estrutura de arquivos

O projeto está organizado em pacotes dentro de `src/`, enquanto os arquivos compilados (`.class`) são direcionados para `bin/`:

```text
.
├── .gitignore
├── README.md
├── bin/
├── games/
│   ├── gamesarenacaotica.json
│   ├── gamesbatalhadetorres.json
│   ├── gamesconnectfour.json
│   ├── gamesconquistacantos.json
│   ├── gamescorredortatico.json
│   └── gamesjogodavelha.json
└── src/
    ├── Main.java
    ├── engine/
    │   ├── GameConfig.java
    │   ├── GameEngine.java
    │   └── GameLoader.java
    ├── exceptions/
    │   ├── InvalidConfigurationException.java
    │   └── InvalidMoveException.java
    ├── model/
    │   ├── Board.java
    │   ├── Player.java
    │   └── Position.java
    ├── rules/
    │   ├── AlignmentWinCondition.java
    │   ├── CornersWinCondition.java
    │   ├── DominanceWinCondition.java
    │   ├── EmptyCellPlacementRule.java
    │   ├── GravityPlacementRule.java
    │   ├── PlacementRule.java
    │   └── WinCondition.java
    └── ui/
        └── GameInterface.java
```

| Arquivo / Pacote | Responsabilidade |
|---|---|
| `src/Main.java` | Apresenta o menu inicial (Terminal ou Interface Gráfica), carrega a configuração, aplica personalizações, cria os jogadores e inicia a engine. |
| `src/engine/GameEngine.java` | Controla o fluxo da partida, turnos, jogadas, vitória e empate, sem conter regras específicas de um jogo. |
| `src/engine/GameConfig.java` | Armazena as configurações carregadas do JSON e permite criar configurações personalizadas com novas dimensões, quantidade de jogadores ou condição de vitória. |
| `src/engine/GameLoader.java` | Lê e valida os arquivos JSON e instancia as regras polimórficas via registro dinâmico. |
| `src/model/Board.java` | Gerencia a matriz, as posições, as peças e a exibição do tabuleiro. |
| `src/model/Position.java` | Representa as coordenadas de uma jogada. |
| `src/model/Player.java` | Representa um jogador, seu nome e seu símbolo. |
| `src/rules/PlacementRule.java` | Contrato para regras de posicionamento. |
| `src/rules/EmptyCellPlacementRule.java` | Permite colocar uma peça em uma célula livre escolhida pelo jogador. |
| `src/rules/GravityPlacementRule.java` | Faz a peça cair para a posição vazia mais baixa da coluna escolhida. |
| `src/rules/WinCondition.java` | Contrato para condições de vitória. |
| `src/rules/AlignmentWinCondition.java` | Verifica alinhamentos horizontais, verticais e diagonais de N peças (`ALIGNMENT`). |
| `src/rules/CornersWinCondition.java` | Verifica se o jogador conquistou os quatro cantos extremos do tabuleiro (`CORNERS`). |
| `src/rules/DominanceWinCondition.java` | Verifica se o jogador possui a maior quantidade de peças quando o tabuleiro enche (`DOMINANCE`). |
| `src/exceptions/InvalidConfigurationException.java` | Representa erros encontrados nas configurações dos jogos. |
| `src/exceptions/InvalidMoveException.java` | Representa jogadas que não respeitam as regras. |
| `src/ui/GameInterface.java` | Interface gráfica opcional em Java Swing desacoplada das regras da Engine. |
| `games/gamesjogodavelha.json` | Configuração inicial do Jogo da Velha. |
| `games/gamesconnectfour.json` | Configuração inicial do Connect Four. |
| `games/gamesarenacaotica.json` | Configuração inicial do Arena Caótica. |
| `games/gamesbatalhadetorres.json` | Configuração inicial do Batalha de Torres. |
| `games/gamescorredortatico.json` | Configuração inicial do Corredor Tático. |
| `games/gamesconquistacantos.json` | Configuração inicial do Conquista dos Cantos. |

A antiga classe `JogoDaVelha.java` foi removida. A coordenação da partida agora é feita por `GameEngine.java`.

## 2. Arquitetura e fluxo de execução

1. `Main` permite escolher o modo de execução (Terminal ou Interface Gráfica Swing) e lê dinamicamente os arquivos `.json` da pasta `games/`.
2. `GameLoader` carrega o JSON correspondente, instancia as regras registradas e cria um `GameConfig`.
3. Caso permitido pelo JSON (`allowCustomBoardSize` e `allowCustomPlayerCount`), o usuário pode personalizar as dimensões do tabuleiro, a quantidade de peças para vencer e o número de jogadores antes da partida.
4. Os jogadores são criados com nomes e símbolos distintos (usando os padrões do JSON ou símbolos personalizados).
5. `GameEngine` cria o `Board` e controla o ciclo de jogadas (tanto no loop do terminal quanto passo a passo via interface gráfica).
6. A `PlacementRule` aplica cada jogada conforme a mecânica do jogo.
7. A `WinCondition` verifica se algum jogador venceu.
8. A engine encerra a partida em caso de vitória ou empate.

## 3. Personalização em tempo de execução

Quando habilitado no JSON do jogo, o usuário pode alterar antes do início da partida:
- **Dimensões do tabuleiro (`allowCustomBoardSize`)**: permite definir livremente a quantidade de linhas e colunas (de 1 até 50), ajustando automaticamente ou manualmente a quantidade de peças alinhadas necessárias para vencer.
- **Quantidade de jogadores (`allowCustomPlayerCount`)**: permite definir livremente o número de participantes e escolher símbolos distintos para cada jogador.

Essas alterações não modificam o arquivo JSON original: valem somente para a partida iniciada naquela execução. Pressionar `N` (ou `ENTER`) mantém os valores padrão definidos no JSON.

## 4. Configurações JSON

Os arquivos JSON definem:
- nome do jogo (`game`);
- quantidade padrão de linhas e colunas (`rows`, `columns`) e permissão para redimensionamento (`allowCustomBoardSize`);
- quantidade padrão de jogadores (`count`), permissão para alterar o total de participantes (`allowCustomPlayerCount`) e lista de símbolos (`symbols`);
- regra de posicionamento (`EMPTY_POSITION` ou `GRAVITY`);
- condição de vitória (`ALIGNMENT`, `CORNERS` ou `DOMINANCE`) e quantidade de peças alinhadas (`quantity`, quando aplicável).

Para criar outro jogo compatível, basta adicionar um novo arquivo `.json` com essas propriedades na pasta `games/` — o menu (tanto no terminal quanto na interface gráfica) o detectará automaticamente sem necessidade de alterar o código-fonte.

## 5. Como compilar e executar

É necessário ter o JDK instalado.

Abra o terminal na **pasta raiz do projeto** (onde ficam as pastas `src`, `bin` e `games`).

### Compilar

Para compilar o código-fonte e gerar os arquivos `.class` organizados por pacote dentro da pasta `bin`:

```bash
javac -d bin -sourcepath src src/Main.java
```

- **`-d bin`**: define `bin` como diretório de destino dos arquivos `.class`.
- **`-sourcepath src`**: indica onde localizar os pacotes internos (`engine`, `exceptions`, `model`, `rules`, `ui`).

**Alternativas no Windows (compilando todos os `.java` explicitamente):**

- **PowerShell:**
  ```powershell
  javac -d bin (Get-ChildItem -Recurse -Filter *.java src).FullName
  ```
- **CMD (Prompt de Comando):**
  ```cmd
  dir /s /B src\*.java > sources.txt && javac -d bin @sources.txt && del sources.txt
  ```

### Executar

Ainda na **pasta raiz do projeto** (para que os caminhos relativos da pasta `games/` funcionem corretamente), execute:

```bash
java -cp bin Main
```

- **`-cp bin`**: informa à JVM onde encontrar a classe `Main` e os pacotes compilados.
- No menu inicial, escolha **`1`** para executar no Terminal ou **`2`** para abrir a Interface Gráfica (também é possível abrir diretamente a interface com `java -cp bin Main --gui`).

## 6. Diagrama de classes

```mermaid
classDiagram
    class Main {
        +main(String[] args) void
    }
    class GameInterface {
        -GameLoader loader
        -GameEngine engine
    }
    class GameEngine {
        -Scanner scanner
        +start(GameConfig, List~Player~) void
        +startGame(GameConfig, List~Player~) void
        +playMove(Position) Position
    }
    class GameConfig {
        -String gameName
        -int rows
        -int columns
        -boolean allowCustomBoardSize
        -int playerCount
        -boolean allowCustomPlayerCount
        -List~Character~ symbols
        -PlacementRule placementRule
        -WinCondition winCondition
        +withBoardSize(int, int) GameConfig
        +withWinQuantity(int) GameConfig
        +withPlayerCount(int) GameConfig
    }
    class GameLoader {
        +load(Path) GameConfig
        +registerPlacementRule(String, Supplier~PlacementRule~) void
        +registerWinCondition(String, Function~Integer, WinCondition~) void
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
    class CornersWinCondition
    class DominanceWinCondition

    Main --> GameLoader
    Main --> GameEngine
    Main --> GameInterface
    Main --> Player
    GameInterface --> GameLoader
    GameInterface --> GameEngine
    GameInterface --> Player
    GameLoader --> GameConfig
    GameConfig --> PlacementRule
    GameConfig --> WinCondition
    GameEngine --> GameConfig
    GameEngine --> Board
    GameEngine --> Player
    PlacementRule <|.. EmptyCellPlacementRule
    PlacementRule <|.. GravityPlacementRule
    WinCondition <|.. AlignmentWinCondition
    WinCondition <|.. CornersWinCondition
    WinCondition <|.. DominanceWinCondition
    Board --> Position
```