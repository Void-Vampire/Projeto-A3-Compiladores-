import java.util.*;

public class AnalisadorLexico {
    private String codigo; // Codigo Fonte
    private int posicao; // Indice Atual
    private final int tamanho; // Tamanho do Codigo

    // Lexemas Map
    private static final Map<String, Token.Tipo> PALAVRAS_RESERVADAS = new HashMap<>();

    static {
        PALAVRAS_RESERVADAS.put("inteiro", Token.Tipo.INTEIRO);
        PALAVRAS_RESERVADAS.put("real", Token.Tipo.REAL);
        PALAVRAS_RESERVADAS.put("texto", Token.Tipo.TEXTO);
        PALAVRAS_RESERVADAS.put("inicio", Token.Tipo.INICIO);
        PALAVRAS_RESERVADAS.put("fim", Token.Tipo.FIM);
        PALAVRAS_RESERVADAS.put("se", Token.Tipo.SE);
        PALAVRAS_RESERVADAS.put("entao", Token.Tipo.ENTAO);
        PALAVRAS_RESERVADAS.put("senao", Token.Tipo.SENAO);
        PALAVRAS_RESERVADAS.put("fimse", Token.Tipo.FIMSE);
        PALAVRAS_RESERVADAS.put("enquanto", Token.Tipo.ENQUANTO);
        PALAVRAS_RESERVADAS.put("faca", Token.Tipo.FACA);
        PALAVRAS_RESERVADAS.put("fimenquanto", Token.Tipo.FIMENQUANTO);
        PALAVRAS_RESERVADAS.put("leia", Token.Tipo.LEIA);
        PALAVRAS_RESERVADAS.put("escreva", Token.Tipo.ESCREVA);
    }

    public AnalisadorLexico(String codigo) {
        this.codigo = codigo;
        this.posicao = 0;
        this.tamanho = codigo.length();
    }

    private char proximoChar() {
        if (posicao < tamanho) {
            return codigo.charAt(posicao++);
        }
        return '\0';
    }

    // Importante para decidir tokens do tipo ==, >=
    private char olharProximo() {
        if (posicao < tamanho) {
            return codigo.charAt(posicao);
        }
        return '\0';
    }

    public Token proximoToken() {
        // Ignorar espaços e quebras de linha
        while (posicao < tamanho && Character.isWhitespace(codigo.charAt(posicao))) {
            posicao++;
        }

        if (posicao >= tamanho)
            return new Token(Token.Tipo.FIM_ARQUIVO, "");

        char atual = proximoChar();

        // Retorna Palavras Reservadas ou ID
        if (Character.isLetter(atual)) {
            StringBuilder sb = new StringBuilder();
            sb.append(atual);
            while (Character.isLetterOrDigit(olharProximo()) || olharProximo() == '_') {
                sb.append(proximoChar());
            }
            String lexema = sb.toString();
            Token.Tipo tipo = PALAVRAS_RESERVADAS.getOrDefault(lexema, Token.Tipo.ID);
            return new Token(tipo, lexema);
        }

        // Retorna Reais ou Inteiros
        if (Character.isDigit(atual)) {
            StringBuilder sb = new StringBuilder();
            sb.append(atual);
            boolean temPonto = false;
            while (Character.isDigit(olharProximo()) || (!temPonto && olharProximo() == '.')) {
                if (olharProximo() == '.') temPonto = true;
                sb.append(proximoChar());
            }
            return new Token(Token.Tipo.NUMERO, sb.toString());
        }

        // Retorna String
        if (atual == '"') {
            StringBuilder sb = new StringBuilder();
            sb.append(atual);
            while (posicao < tamanho && codigo.charAt(posicao) != '"') {
                sb.append(proximoChar());
            }
            if (posicao < tamanho) {
                sb.append(proximoChar()); // fecha aspas
                return new Token(Token.Tipo.TEXTO, sb.toString());
            } else {
                return new Token(Token.Tipo.DESCONHECIDO, sb.toString());
            }
        }

        // Retorna Comentarios
        if (atual == '/' && olharProximo() == '/') {
            while (posicao < tamanho && codigo.charAt(posicao) != '\n') posicao++;
            return proximoToken();
        }

        // Sobre Operadores
        switch (atual) {
            case '+': return new Token(Token.Tipo.SOMA, "+");
            case '-': return new Token(Token.Tipo.SUB, "-");
            case '*': return new Token(Token.Tipo.MULT, "*");
            case '/': return new Token(Token.Tipo.DIV, "/");
            case '(': return new Token(Token.Tipo.PARENTESE_ESQ, "(");
            case ')': return new Token(Token.Tipo.PARENTESE_DIR, ")");
            case ';': return new Token(Token.Tipo.PONTO_VIRGULA, ";");
            case '=':
                if (olharProximo() == '=') {
                    proximoChar();
                    return new Token(Token.Tipo.IGUAL, "==");
                }
                return new Token(Token.Tipo.ATRIB, "=");
            case '>':
                if (olharProximo() == '=') {
                    proximoChar();
                    return new Token(Token.Tipo.MAIOR_IGUAL, ">=");
                }
                return new Token(Token.Tipo.MAIOR, ">");
            case '<':
                if (olharProximo() == '=') {
                    proximoChar();
                    return new Token(Token.Tipo.MENOR_IGUAL, "<=");
                }
                return new Token(Token.Tipo.MENOR, "<");
            case '!':
                if (olharProximo() == '=') {
                    proximoChar();
                    return new Token(Token.Tipo.DIFERENTE, "!=");
                }
                return new Token(Token.Tipo.NEGACAO, "!");
            case '&':
                if (olharProximo() == '&') {
                    proximoChar();
                    return new Token(Token.Tipo.E_LOGICO, "&&");
                }
                break;
            case '|':
                if (olharProximo() == '|') {
                    proximoChar();
                    return new Token(Token.Tipo.OU_LOGICO, "||");
                }
                break;
        }

        // Para Erros
        return new Token(Token.Tipo.DESCONHECIDO, String.valueOf(atual));
    }
}
