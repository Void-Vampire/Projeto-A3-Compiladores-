public class Token {
    public enum Tipo {
        // Palavras reservadas
        INTEIRO, REAL, TEXTO, INICIO, FIM, // Variaveis
        SE, ENTAO, SENAO, FIMSE, // If
        ENQUANTO, FACA, FIMENQUANTO, // While
        LEIA, ESCREVA, // Scanner, Print

        // Variavel e Numero
        ID, NUMERO,

        // Operadores Matematicos
        SOMA, SUB, MULT, DIV,

        // Operadores relacionais
        MAIOR, MENOR, IGUAL,
        MAIOR_IGUAL, MENOR_IGUAL, DIFERENTE,

        // Operadores Lógicos
        E_LOGICO, OU_LOGICO, NEGACAO,

        // Símbolos
        ATRIB, PARENTESE_ESQ, PARENTESE_DIR,
        PONTO_VIRGULA,

        // Outros
        FIM_ARQUIVO, DESCONHECIDO
    }

    private Tipo tipo;
    private String lexema;

    public Token(Tipo tipo, String lexema) {
        this.tipo = tipo;
        this.lexema = lexema;
    }

    public Tipo getTipo() { return tipo; }
    public String getLexema() { return lexema; }

    @Override
    public String toString() {
        return "<" + tipo + ", " + lexema + ">";
    }

}
