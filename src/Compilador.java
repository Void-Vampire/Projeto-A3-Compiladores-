import java.util.*;

public class Compilador {
    public static void main(String[] args) {
        String codigoFonte = """
inicio
    inteiro x;
    real y;
    texto nome;

    escreva("Digite um numero inteiro:");
    leia(x);

    escreva("Digite um numero real:");
    leia(y);

    nome = "Projeto A3";

    escreva("Valor de x:");
    escreva(x);
    escreva("Valor de y:");
    escreva(y);
    escreva("Nome:");
    escreva(nome);

    // Condicional
    se (x > 5) entao
        escreva("x e maior que 5");
    senao
        escreva("x e menor ou igual a 5");
    fimse

    // Repetição com enquanto
    escreva("Contagem de 1 a x:");
    enquanto (x > 0) faca
        escreva(x);
        x = x - 1;
    fimenquanto
fim
""";



        try {
            System.out.println("🔹 Código-fonte:\n" + codigoFonte);

            // Faz Analise Léxica
            System.out.println("\n===== Fase 1: Análise Léxica =====");
            AnalisadorLexico lexico = new AnalisadorLexico(codigoFonte);
            Token token;
            while ((token = lexico.proximoToken()).getTipo() != Token.Tipo.FIM_ARQUIVO) {
                System.out.println(token);
            }

            // Análise Sintatica
            System.out.println("\n===== Fase 2: Sintático + Gerar Codigo =====");
            GeradorCodigo gerador = new GeradorCodigo();
            AnalisadorSemantico semantico = new AnalisadorSemantico();
            lexico = new AnalisadorLexico(codigoFonte);

            AnalisadorSintatico sintatico = new AnalisadorSintatico(lexico, gerador, semantico);
            sintatico.programa();
            System.out.println("Analisado e codigo gerado");

            // Salvar Codigo e Mostrar
            gerador.exibirCodigo();
            gerador.gerarArquivo("ProgramaGerado.java");

            // Compilar e Executa Codigo
            System.out.println("\n===== Fase 3: Execução do Programa Gerado =====");
            gerador.executarCodigo("ProgramaGerado.java");

            System.out.println("\n Executado corretamente");

        } catch (Exception e) {
            System.err.println("Erro: " + e.getMessage());
        }
    }
}
