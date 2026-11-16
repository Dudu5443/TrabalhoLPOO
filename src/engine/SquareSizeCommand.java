package engine;

import exceptions.InvalidConfigurationException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

//Interpreta e aplica o comando 'squaresize' para personalizar as dimensões do tabuleiro antes da partida.
//Formatos aceitos: 'squaresize 5' (5x5), 'squaresize 6x8' (6x8) ou 'squaresize 6 8' (6x8).

public class SquareSizeCommand {
    private static final int MAX_DIMENSION = 50;

    public GameConfig apply(String command, GameConfig config)
            throws InvalidConfigurationException {
        if (command == null || command.trim().isEmpty()) {
            return config;
        }

        Pattern pattern = Pattern.compile(
                "(?i)^squaresize\\s+(\\d+)(?:\\s*(?:x\\s*|\\s+)(\\d+))?$");
        Matcher matcher = pattern.matcher(command.trim());

        if (!matcher.matches()) {
            throw new InvalidConfigurationException(
                    "Comando inválido. Use: squaresize 5 ou squaresize 6x8.");
        }

        int rows = Integer.parseInt(matcher.group(1));
        int columns = matcher.group(2) == null
                ? rows
                : Integer.parseInt(matcher.group(2));

        if (rows < 1 || columns < 1
                || rows > MAX_DIMENSION || columns > MAX_DIMENSION) {
            throw new InvalidConfigurationException(
                    "As dimensões devem estar entre 1 e " + MAX_DIMENSION + ".");
        }

        return config.withBoardSize(rows, columns);
    }
}