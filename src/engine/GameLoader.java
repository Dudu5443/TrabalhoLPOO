package engine;

import exceptions.InvalidConfigurationException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import rules.AlignmentWinCondition;
import rules.EmptyCellPlacementRule;
import rules.GravityPlacementRule;
import rules.PlacementRule;
import rules.WinCondition;

//Classe responsável por ler o arquivo JSON, validar seus parâmetros e instanciar as regras polimórficas correspondentes.
//Fábrica / Carregador: Traduz texto estruturado (JSON) em objetos de domínio prontos para a Engine.

public class GameLoader {

    //Lê o arquivo JSON no caminho informado e retorna um objeto GameConfig validado.
    public GameConfig load(Path filePath) throws InvalidConfigurationException {
        String content;
        try {
            content = Files.readString(filePath);
        } catch (IOException e) {
            throw new InvalidConfigurationException("Não foi possível ler o arquivo: " + filePath);
        }

        String gameName = extractString(content, "game");
        int rows = extractInt(content, "rows");
        int columns = extractInt(content, "columns");
        boolean allowCustomBoardSize = extractBoolean(content, "allowCustomBoardSize", false);
        int playerCount = extractInt(content, "count");
        boolean allowCustomPlayerCount = extractBoolean(content, "allowCustomPlayerCount", false);
        List<Character> symbols = extractSymbols(content);
        String placementType = extractString(content, "placement");
        String winType = extractString(content, "type");
        int winQuantity = extractInt(content, "quantity");

        // Validações de integridade da configuração
        if (gameName.isBlank()) {
            throw new InvalidConfigurationException("O nome do jogo ('game') não pode estar vazio.");
        }
        if (rows <= 0 || columns <= 0) {
            throw new InvalidConfigurationException(
                "Dimensões inválidas (" + rows + "x" + columns + "): linhas e colunas devem ser maiores que zero."
            );
        }
        if (playerCount < 2 || symbols.size() < playerCount) {
            throw new InvalidConfigurationException(
                "Configuração de jogadores inválida: são necessários pelo menos 2 jogadores com símbolos correspondentes."
            );
        }

        PlacementRule placementRule = createPlacementRule(placementType);
        WinCondition winCondition = createWinCondition(winType, winQuantity);

        return new GameConfig(
            gameName,
            rows,
            columns,
            allowCustomBoardSize,
            playerCount,
            allowCustomPlayerCount,
            symbols,
            placementType,
            placementRule,
            winCondition
        );
    }

    //Instancia a regra de posicionamento de acordo com o identificador textual do JSON.
    private PlacementRule createPlacementRule(String type) throws InvalidConfigurationException {
        return switch (type.toUpperCase()) {
            case "EMPTY_POSITION" -> new EmptyCellPlacementRule();
            case "GRAVITY" -> new GravityPlacementRule();
            default -> throw new InvalidConfigurationException(
                "Regra de posicionamento '" + type + "' não reconhecida."
            );
        };
    }

    //Instancia a condição de vitória de acordo com o identificador textual do JSON.
    private WinCondition createWinCondition(String type, int quantity) throws InvalidConfigurationException {
        if (quantity <= 0) {
            throw new InvalidConfigurationException(
                "A quantidade ('quantity') para vitória deve ser maior que zero."
            );
        }
        return switch (type.toUpperCase()) {
            case "ALIGNMENT" -> new AlignmentWinCondition(quantity);
            default -> throw new InvalidConfigurationException(
                "Regra de vitória '" + type + "' não reconhecida."
            );
        };
    }

    //Extrai o valor textual de uma chave JSON simples (ex: "game": "Jogo da Velha").
    private String extractString(String json, String key) throws InvalidConfigurationException {
        Pattern pattern = Pattern.compile("\"" + key + "\"\\s*:\\s*\"([^\"]*)\"");
        Matcher matcher = pattern.matcher(json);
        if (!matcher.find()) {
            throw new InvalidConfigurationException("Campo obrigatório '" + key + "' ausente ou inválido no JSON.");
        }
        return matcher.group(1);
    }

    //Extrai o valor inteiro de uma chave JSON (ex: "rows": 3 ou "rows": -3).
    private int extractInt(String json, String key) throws InvalidConfigurationException {
        Pattern pattern = Pattern.compile("\"" + key + "\"\\s*:\\s*(-?\\d+)");
        Matcher matcher = pattern.matcher(json);
        if (!matcher.find()) {
            throw new InvalidConfigurationException("Campo numérico obrigatório '" + key + "' ausente ou inválido no JSON.");
        }
        return Integer.parseInt(matcher.group(1));
    }

    //Extrai um valor booleano opcional do JSON, retornando o valor padrão caso a chave não exista.
    private boolean extractBoolean(String json, String key, boolean defaultValue) {
        Pattern pattern = Pattern.compile("\"" + key + "\"\\s*:\\s*(true|false)", Pattern.CASE_INSENSITIVE);
        Matcher matcher = pattern.matcher(json);
        if (!matcher.find()) {
            return defaultValue;
        }
        return Boolean.parseBoolean(matcher.group(1));
    }

    //Extrai a lista de símbolos dos jogadores (ex: "symbols": ["X", "O"]).
    private List<Character> extractSymbols(String json) throws InvalidConfigurationException {
        Pattern arrayPattern = Pattern.compile("\"symbols\"\\s*:\\s*\\[(.*?)]", Pattern.DOTALL);
        Matcher arrayMatcher = arrayPattern.matcher(json);
        if (!arrayMatcher.find()) {
            throw new InvalidConfigurationException("Lista 'symbols' ausente no JSON.");
        }

        String insideBrackets = arrayMatcher.group(1);
        Pattern itemPattern = Pattern.compile("\"([^\"]+)\"");
        Matcher itemMatcher = itemPattern.matcher(insideBrackets);

        List<Character> symbols = new ArrayList<>();
        while (itemMatcher.find()) {
            String token = itemMatcher.group(1).trim();
            if (token.length() != 1) {
                throw new InvalidConfigurationException("Cada símbolo de jogador deve ter exatamente 1 caractere: '" + token + "'.");
            }
            symbols.add(token.charAt(0));
        }
        return symbols;
    }
}