package exceptions;

//Exceção personalizada lançada quando o arquivo JSON contém parâmetros inválidos, ausentes ou regras desconhecidas.
//Tratamento de Exceções: Garante que a Engine exiba uma mensagem clara ao usuário sem encerrar com stack trace.

public class InvalidConfigurationException extends Exception {
    public InvalidConfigurationException(String message) {
        super(message);
    }
}