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
    │   └── GameLoader.java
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
| `src/Main.java` | Apresenta o menu dinâmico, carrega a configuração, aplica personalizações, cria os jogadores e inicia a engine. |
| `src/engine/GameEngine.java` | Controla o fluxo da partida, turnos, jogadas, vitória e empate, sem conter regras específicas de um jogo. |
| `src/engine/GameConfig.java` | Armazena as configurações carregadas do JSON e permite criar configurações personalizadas com novas dimensões ou quantidade de jogadores. |
| `src/engine/GameLoader.java` | Lê e valida os arquivos JSON e instancia as regras solicitadas. |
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
| `games/gamesarenacaotica.json` | Configuração inicial do Arena Caótica. |
| `games/gamesbatalhadetorres.json` | Configuração inicial do Batalha de Torres. |
| `games/gamescorredorartico.json` | Configuração inicial do Corredor Artico. |

A antiga classe `JogoDaVelha.java` foi removida. A coordenação da partida agora é feita por `GameEngine.java`.

## 2. Arquitetura e fluxo de execução

1. `Main` lê dinamicamente os arquivos `.json` da pasta `games/` e exibe o menu.
2. `GameLoader` carrega o JSON correspondente e cria um `GameConfig`.
3. Caso permitido pelo JSON (`allowCustomBoardSize` e `allowCustomPlayerCount`), o usuário pode personalizar as dimensões do tabuleiro e o número de jogadores antes da partida.
4. `Main` cria os jogadores usando a quantidade e os símbolos definidos no JSON.
5. `GameEngine` cria o `Board` e inicia o ciclo de jogadas.
6. A `PlacementRule` aplica cada jogada conforme a mecânica do jogo.
7. A `WinCondition` verifica se algum jogador venceu.
8. A engine encerra a partida em caso de vitória ou empate.

## 3. Personalização em tempo de execução

Quando habilitado no JSON do jogo, o usuário pode alterar antes do início da partida:
- **Dimensões do tabuleiro (`allowCustomBoardSize`)**: permite definir livremente a quantidade de linhas e colunas (de 1 até 50).
- **Quantidade de jogadores (`allowCustomPlayerCount`)**: permite definir livremente o número de participantes (de 2 até o total de símbolos disponíveis no JSON).

Essas alterações não modificam o arquivo JSON original: valem somente para a partida iniciada naquela execução. Pressionar `N` (ou `ENTER`) mantém os valores padrão definidos no JSON.

**Importante:** a personalização altera apenas o tamanho físico do tabuleiro e o número de jogadores. As regras de posicionamento e de vitória permanecem conforme o JSON (por exemplo, o Jogo da Velha continua exigindo alinhamento de 3 peças e o Connect Four de 4 peças).

## 4. Configurações JSON

Os arquivos JSON definem:
- nome do jogo (`game`);
- quantidade padrão de linhas e colunas (`rows`, `columns`) e permissão para redimensionamento (`allowCustomBoardSize`);
- quantidade padrão de jogadores (`count`), permissão para alterar o total de participantes (`allowCustomPlayerCount`) e lista de símbolos (`symbols`);
- regra de posicionamento (`EMPTY_POSITION` ou `GRAVITY`);
- condição de vitória (`ALIGNMENT`) e quantidade de peças alinhadas (`quantity`).

Para criar outro jogo compatível, basta adicionar um novo arquivo `.json` com essas propriedades na pasta `games/` — o menu o detectará automaticamente sem necessidade de alterar `Main.java`.

## 5. Como compilar e executar

É necessário ter o JDK instalado.

Abra o terminal na **pasta raiz do projeto** (onde ficam as pastas `src`, `bin` e `games`).

### Compilar

Para compilar o código-fonte e gerar os arquivos `.class` organizados por pacote dentro da pasta `bin`:

```bash
javac -d bin -sourcepath src src/Main.java
```

- **`-d bin`**: define `bin` como diretório de destino dos arquivos `.class`.
- **`-sourcepath src`**: indica onde localizar os pacotes internos (`engine`, `exceptions`, `model`, `rules`).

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
        -boolean allowCustomBoardSize
        -int playerCount
        -boolean allowCustomPlayerCount
        -List~Character~ symbols
        -PlacementRule placementRule
        -WinCondition winCondition
        +withBoardSize(int, int) GameConfig
        +withPlayerCount(int) GameConfig
    }
    class GameLoader {
        +load(Path) GameConfig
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