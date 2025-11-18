public class AnalisadorSintatico {
    private AnalisadorLexico lexico;
    private Token atual;
    private GeradorCodigo gerador;
    private AnalisadorSemantico semantico;

    public AnalisadorSintatico(AnalisadorLexico lexico, GeradorCodigo gerador, AnalisadorSemantico semantico) {
        this.lexico = lexico;
        this.gerador = gerador;
        this.semantico = semantico;
        this.atual = lexico.proximoToken();
    }

    // verifica se o Tipo está correto
    private void consumir(Token.Tipo esperado) {
        if (atual.getTipo() == esperado) {
            atual = lexico.proximoToken();
        } else {
            throw new RuntimeException("Erro de Tipo. Esperado: " + esperado + " mas encontrado " + atual.getTipo());
        }
    }

    // Inicia com Inicio e Finaliza com Fim
    public void programa() {
        consumir(Token.Tipo.INICIO);
        gerador.iniciarPrograma();

        while (atual.getTipo() != Token.Tipo.FIM && atual.getTipo() != Token.Tipo.FIM_ARQUIVO) {
            comando();
        }

        consumir(Token.Tipo.FIM);
        gerador.finalizarPrograma();
    }

    private void comando() {
        switch (atual.getTipo()) {
            case INTEIRO, REAL, TEXTO -> declaracao();
            case ID -> atribuicao();
            case SE -> condicional();
            case ENQUANTO -> repeticao();
            case LEIA -> comandoLeia();
            case ESCREVA -> comandoEscreva();
            case INICIO -> blocoComposto();
            case PONTO_VIRGULA -> consumir(Token.Tipo.PONTO_VIRGULA);
            default -> throw new RuntimeException("Comando inválido: " + atual.getLexema());
        }
    }


    private void declaracao() {
        Token.Tipo tipoVar = atual.getTipo();
        consumir(tipoVar);
        Token id = atual;
        consumir(Token.Tipo.ID);
        consumir(Token.Tipo.PONTO_VIRGULA);

        semantico.registrarVariavel(id.getLexema());
        gerador.gerarDeclaracao(tipoVar, id.getLexema());
    }

    private void atribuicao() {
        Token id = atual;
        consumir(Token.Tipo.ID);
        consumir(Token.Tipo.ATRIB);
        String expr = expressaoLogica();
        consumir(Token.Tipo.PONTO_VIRGULA);

        semantico.verificarAtribuicao(id.getLexema());
        semantico.verificarExpressao(expr);
        gerador.gerarAtribuicao(id.getLexema(), expr);
    }

    private void condicional() {
        consumir(Token.Tipo.SE);
        consumir(Token.Tipo.PARENTESE_ESQ);
        String cond = expressaoLogica();
        consumir(Token.Tipo.PARENTESE_DIR);
        if (atual.getTipo() == Token.Tipo.ENTAO) consumir(Token.Tipo.ENTAO);

        gerador.iniciarCondicional(cond);

        while (atual.getTipo() != Token.Tipo.SENAO && atual.getTipo() != Token.Tipo.FIMSE && atual.getTipo() != Token.Tipo.FIM_ARQUIVO) {
            comando();
        }

        if (atual.getTipo() == Token.Tipo.SENAO) {
            consumir(Token.Tipo.SENAO);
            gerador.iniciarSenao();
            while (atual.getTipo() != Token.Tipo.FIMSE && atual.getTipo() != Token.Tipo.FIM_ARQUIVO) {
                comando();
            }
        }

        consumir(Token.Tipo.FIMSE);
        gerador.finalizarCondicional();
    }

    private void repeticao() {
        consumir(Token.Tipo.ENQUANTO);
        consumir(Token.Tipo.PARENTESE_ESQ);
        String cond = expressaoLogica();
        consumir(Token.Tipo.PARENTESE_DIR);
        if (atual.getTipo() == Token.Tipo.FACA) consumir(Token.Tipo.FACA);

        gerador.iniciarRepeticao(cond);

        while (atual.getTipo() != Token.Tipo.FIMENQUANTO && atual.getTipo() != Token.Tipo.FIM_ARQUIVO) {
            comando();
        }
        consumir(Token.Tipo.FIMENQUANTO);
        gerador.finalizarRepeticao();
    }

    // Scanner
    private void comandoLeia() {
        consumir(Token.Tipo.LEIA);
        consumir(Token.Tipo.PARENTESE_ESQ);
        Token id = atual;
        consumir(Token.Tipo.ID);
        consumir(Token.Tipo.PARENTESE_DIR);
        consumir(Token.Tipo.PONTO_VIRGULA);

        semantico.verificarVariavel(id.getLexema());
        gerador.gerarLeitura(id.getLexema());
    }

    // Print
    private void comandoEscreva() {
        consumir(Token.Tipo.ESCREVA);
        consumir(Token.Tipo.PARENTESE_ESQ);
        String expr = expressaoLogica();
        consumir(Token.Tipo.PARENTESE_DIR);
        consumir(Token.Tipo.PONTO_VIRGULA);

        gerador.gerarEscrita(expr);
    }

    private void blocoComposto() {
        consumir(Token.Tipo.INICIO);
        while (atual.getTipo() != Token.Tipo.FIM && atual.getTipo() != Token.Tipo.FIM_ARQUIVO) {
            comando();
        }
        consumir(Token.Tipo.FIM);
    }

    private String expressaoLogica() {
        return expressaoOu();
    }

    // OR
    private String expressaoOu() {
        String left = expressaoE();
        while (atual.getTipo() == Token.Tipo.OU_LOGICO) {
            String op = atual.getLexema();
            consumir(Token.Tipo.OU_LOGICO);
            String right = expressaoE();
            left = "(" + left + " " + op + " " + right + ")";
        }
        return left;
    }

    // AND
    private String expressaoE() {
        String left = expressaoRelacional();
        while (atual.getTipo() == Token.Tipo.E_LOGICO) {
            String op = atual.getLexema();
            consumir(Token.Tipo.E_LOGICO);
            String right = expressaoRelacional();
            left = "(" + left + " " + op + " " + right + ")";
        }
        return left;
    }

    private String expressaoRelacional() {
        String left = soma();
        while (atual.getTipo() == Token.Tipo.IGUAL || atual.getTipo() == Token.Tipo.DIFERENTE
                || atual.getTipo() == Token.Tipo.MAIOR || atual.getTipo() == Token.Tipo.MAIOR_IGUAL
                || atual.getTipo() == Token.Tipo.MENOR || atual.getTipo() == Token.Tipo.MENOR_IGUAL) {
            String op = atual.getLexema();
            consumir(atual.getTipo());
            String right = soma();
            left = "(" + left + " " + op + " " + right + ")";
        }
        return left;
    }

    // Soma e Menos
    private String soma() {
        String left = termo();
        while (atual.getTipo() == Token.Tipo.SOMA || atual.getTipo() == Token.Tipo.SUB) {
            String op = atual.getLexema();
            consumir(atual.getTipo());
            String right = termo();
            left = "(" + left + " " + op + " " + right + ")";
        }
        return left;
    }

    // Divisão e Multiplicação

    private String termo() {
        String left = fator();
        while (atual.getTipo() == Token.Tipo.MULT || atual.getTipo() == Token.Tipo.DIV) {
            String op = atual.getLexema();
            consumir(atual.getTipo());
            String right = fator();
            left = "(" + left + " " + op + " " + right + ")";
        }
        return left;
    }

    // Verfica se as variaveis estão corretas
    private String fator() {
        if (atual.getTipo() == Token.Tipo.NUMERO) {
            String v = atual.getLexema();
            consumir(Token.Tipo.NUMERO);
            return v;
        } else if (atual.getTipo() == Token.Tipo.ID) {
            String id = atual.getLexema();
            consumir(Token.Tipo.ID);
            return id;
        }

        else if (atual.getTipo() == Token.Tipo.TEXTO) {
            String cadeia = atual.getLexema();
            consumir(Token.Tipo.TEXTO);
            return cadeia;
        }
        else if (atual.getTipo() == Token.Tipo.PARENTESE_ESQ) {
            consumir(Token.Tipo.PARENTESE_ESQ);
            String e = expressaoLogica();
            consumir(Token.Tipo.PARENTESE_DIR);
            return "(" + e + ")";
        } else if (atual.getTipo() == Token.Tipo.NEGACAO) {
            consumir(Token.Tipo.NEGACAO);
            String inner = fator();
            return "(!" + inner + ")";
        } else {
            throw new RuntimeException("Erro: " + atual.getLexema());
        }
    }
}
