package engine;

import exceptions.InvalidConfigurationException;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import rules.AlignmentWinCondition;
import rules.CornersWinCondition;
import rules.DominanceWinCondition;
import rules.EmptyCellPlacementRule;
import rules.GravityPlacementRule;
import rules.PlacementRule;
import rules.WinCondition;

// Carrega e valida arquivos JSON de configuração, instanciando as regras polimórficas via registro dinâmico.
public class GameLoader {
    private static final int MAX_DIMENSION = 50;
    private static final char[] DEFAULT_SYMBOLS = {'X', 'O', '#', '@', '+', '*', '%', '&'};

    private final Map<String, Supplier<PlacementRule>> placementRegistry = new HashMap<>();
    private final Map<String, Function<Integer, WinCondition>> winConditionRegistry = new HashMap<>();

    public GameLoader() {
        registerDefaultRules();
    }

    private void registerDefaultRules() {
        registerPlacementRule("EMPTY_POSITION", EmptyCellPlacementRule::new);
        registerPlacementRule("GRAVITY", GravityPlacementRule::new);

        registerWinCondition("ALIGNMENT", AlignmentWinCondition::new);
        registerWinCondition("CORNERS", quantity -> new CornersWinCondition());
        registerWinCondition("DOMINANCE", quantity -> new DominanceWinCondition());
    }

    public void registerPlacementRule(String type, Supplier<PlacementRule> factory) {
        if (type != null && factory != null) {
            placementRegistry.put(type.trim().toUpperCase(Locale.ROOT), factory);
        }
    }

    public void registerWinCondition(String type, Function<Integer, WinCondition> factory) {
        if (type != null && factory != null) {
            winConditionRegistry.put(type.trim().toUpperCase(Locale.ROOT), factory);
        }
    }

    public GameConfig load(Path filePath) throws InvalidConfigurationException {
        if (filePath == null || !Files.exists(filePath)) {
            throw new InvalidConfigurationException("Arquivo de configuração não encontrado.");
        }

        String content;
        try {
            content = Files.readString(filePath, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new InvalidConfigurationException("Não foi possível ler o arquivo: " + filePath.getFileName());
        }

        String gameName = extractString(content, "game", true);

        String boardBlock = extractObjectBlock(content, "board");
        int rows = extractInt(boardBlock, "rows");
        int columns = extractInt(boardBlock, "columns");
        boolean allowCustomBoardSize = extractBoolean(boardBlock, "allowCustomBoardSize", false);

        if (rows < 1 || rows > MAX_DIMENSION || columns < 1 || columns > MAX_DIMENSION) {
            throw new InvalidConfigurationException(
                    "Dimensões inválidas (" + rows + "x" + columns + "). Use valores entre 1 e " + MAX_DIMENSION + ".");
        }

        String playersBlock = extractObjectBlock(content, "players");
        int playerCount = extractInt(playersBlock, "count");
        boolean allowCustomPlayerCount = extractBoolean(playersBlock, "allowCustomPlayerCount", false);
        List<Character> symbols = extractSymbols(playersBlock, playerCount);

        if (playerCount < 2) {
            throw new InvalidConfigurationException("O jogo precisa de pelo menos 2 jogadores.");
        }

        String rulesBlock = extractObjectBlock(content, "rules");
        String placementType = extractString(rulesBlock, "placement", true).toUpperCase(Locale.ROOT);
        PlacementRule placementRule = createPlacementRule(placementType);

        String winBlock = extractObjectBlock(rulesBlock, "winCondition");
        String winType = extractString(winBlock, "type", true).toUpperCase(Locale.ROOT);
        int quantity = extractOptionalInt(winBlock, "quantity", 3);

        if ("ALIGNMENT".equals(winType)) {
            int maxPossible = Math.max(rows, columns);
            if (quantity < 2 || quantity > maxPossible) {
                throw new InvalidConfigurationException(
                        "Quantidade de alinhamento inválida (" + quantity + ") para tabuleiro " + rows + "x" + columns + ".");
            }
        }

        WinCondition winCondition = createWinCondition(winType, quantity);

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
                winType,
                quantity,
                winCondition
        );
    }

    private PlacementRule createPlacementRule(String type) throws InvalidConfigurationException {
        Supplier<PlacementRule> factory = placementRegistry.get(type);
        if (factory == null) {
            throw new InvalidConfigurationException("Regra de posicionamento não suportada: " + type);
        }
        return factory.get();
    }

    private WinCondition createWinCondition(String type, int quantity) throws InvalidConfigurationException {
        Function<Integer, WinCondition> factory = winConditionRegistry.get(type);
        if (factory == null) {
            throw new InvalidConfigurationException("Condição de vitória não suportada: " + type);
        }
        return factory.apply(quantity);
    }

    private String extractObjectBlock(String json, String key) throws InvalidConfigurationException {
        Pattern keyPattern = Pattern.compile("\"" + Pattern.quote(key) + "\"\\s*:\\s*\\{");
        Matcher matcher = keyPattern.matcher(json);
        if (!matcher.find()) {
            throw new InvalidConfigurationException("Bloco obrigatório ausente no JSON: '" + key + "'.");
        }

        int start = matcher.end() - 1;
        int depth = 0;
        boolean inQuotes = false;

        for (int i = start; i < json.length(); i++) {
            char current = json.charAt(i);
            if (current == '"' && (i == 0 || json.charAt(i - 1) != '\\')) {
                inQuotes = !inQuotes;
            }
            if (!inQuotes) {
                if (current == '{') {
                    depth++;
                } else if (current == '}') {
                    depth--;
                    if (depth == 0) {
                        return json.substring(start, i + 1);
                    }
                }
            }
        }
        throw new InvalidConfigurationException("Bloco JSON malformado para '" + key + "'.");
    }

    private String extractString(String json, String key, boolean required) throws InvalidConfigurationException {
        Pattern pattern = Pattern.compile("\"" + Pattern.quote(key) + "\"\\s*:\\s*\"([^\"]*)\"");
        Matcher matcher = pattern.matcher(json);
        if (matcher.find()) {
            String value = matcher.group(1).trim();
            if (!value.isEmpty()) {
                return value;
            }
        }
        if (required) {
            throw new InvalidConfigurationException("Campo textual obrigatório ausente ou vazio: '" + key + "'.");
        }
        return "";
    }

    private int extractInt(String json, String key) throws InvalidConfigurationException {
        Pattern pattern = Pattern.compile("\"" + Pattern.quote(key) + "\"\\s*:\\s*(-?\\d+)");
        Matcher matcher = pattern.matcher(json);
        if (!matcher.find()) {
            throw new InvalidConfigurationException("Campo numérico obrigatório ausente: '" + key + "'.");
        }
        try {
            return Integer.parseInt(matcher.group(1));
        } catch (NumberFormatException e) {
            throw new InvalidConfigurationException("Valor numérico inválido para '" + key + "'.");
        }
    }

    private int extractOptionalInt(String json, String key, int defaultValue) throws InvalidConfigurationException {
        Pattern pattern = Pattern.compile("\"" + Pattern.quote(key) + "\"\\s*:\\s*(-?\\d+)");
        Matcher matcher = pattern.matcher(json);
        if (!matcher.find()) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(matcher.group(1));
        } catch (NumberFormatException e) {
            throw new InvalidConfigurationException("Valor numérico inválido para '" + key + "'.");
        }
    }

    private boolean extractBoolean(String json, String key, boolean defaultValue) {
        Pattern pattern = Pattern.compile("\"" + Pattern.quote(key) + "\"\\s*:\\s*(true|false)", Pattern.CASE_INSENSITIVE);
        Matcher matcher = pattern.matcher(json);
        if (matcher.find()) {
            return Boolean.parseBoolean(matcher.group(1));
        }
        return defaultValue;
    }

    private List<Character> extractSymbols(String playersBlock, int playerCount) throws InvalidConfigurationException {
        Pattern arrayPattern = Pattern.compile("\"symbols\"\\s*:\\s*\\[(.*?)\\]", Pattern.DOTALL);
        Matcher arrayMatcher = arrayPattern.matcher(playersBlock);
        List<Character> symbols = new ArrayList<>();
        Set<Character> unique = new HashSet<>();

        if (arrayMatcher.find()) {
            String inside = arrayMatcher.group(1);
            Matcher itemMatcher = Pattern.compile("\"([^\"]+)\"").matcher(inside);
            while (itemMatcher.find()) {
                String token = itemMatcher.group(1).trim();
                if (token.length() != 1) {
                    throw new InvalidConfigurationException("Cada símbolo em 'symbols' deve ter exatamente 1 caractere.");
                }
                char symbol = token.charAt(0);
                if (!unique.add(symbol)) {
                    throw new InvalidConfigurationException("Símbolo duplicado no JSON: '" + symbol + "'.");
                }
                symbols.add(symbol);
            }
        }

        // Completa automaticamente caso o JSON do professor traga menos símbolos que o número de jogadores
        for (char fallback : DEFAULT_SYMBOLS) {
            if (symbols.size() >= playerCount) {
                break;
            }
            if (unique.add(fallback)) {
                symbols.add(fallback);
            }
        }

        if (symbols.size() < playerCount) {
            throw new InvalidConfigurationException("Símbolos insuficientes para " + playerCount + " jogadores.");
        }

        return symbols;
    }
}