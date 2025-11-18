import java.io.*;
import java.util.*;

public class GeradorCodigo {
    private List<String> codigoGerado = new ArrayList<>();
    private Map<String, String> tiposVariaveis = new HashMap<>();

    public void iniciarPrograma() {
        codigoGerado.add("import java.util.*;");
        codigoGerado.add("public class ProgramaGerado {");
        codigoGerado.add("  public static void main(String[] args) {");
        codigoGerado.add("    Scanner sc = new Scanner(System.in);");
    }

    public void finalizarPrograma() {
        codigoGerado.add("    sc.close();");
        codigoGerado.add("  }");
        codigoGerado.add("}");
    }

    public void gerarDeclaracao(Token.Tipo tipo, String nome) {
        String tipoJava;
        if (tipo == Token.Tipo.REAL) {
            tipoJava = "double";
        } else if (tipo == Token.Tipo.TEXTO) {
            tipoJava = "String";
        } else {
            tipoJava = "int";
        }

        tiposVariaveis.put(nome, tipoJava);
        codigoGerado.add("    " + tipoJava + " " + nome + " = " + (tipoJava.equals("String") ? "\"\"" : "0") + ";");
    }

    public void gerarAtribuicao(String nome, String expressao) {
        // Se for string, adiciona aspas se necessário
        String tipo = tiposVariaveis.getOrDefault(nome, "String");
        if (tipo.equals("String") && !expressao.startsWith("\"")) {
            expressao = "\"" + expressao + "\"";
        }
        codigoGerado.add("    " + nome + " = " + expressao + ";");
    }

    public void gerarLeitura(String nome) {
        String tipo = tiposVariaveis.getOrDefault(nome, "double");
        String metodoLeitura;

        if (tipo.equals("int")) {
            metodoLeitura = "nextInt()";
        } else if (tipo.equals("double")) {
            metodoLeitura = "nextDouble()";
        } else {
            // Scanner
            codigoGerado.add("    sc.nextLine();");
            metodoLeitura = "nextLine()";
        }

        codigoGerado.add("    System.out.print(\"Digite " + nome + ": \");");
        codigoGerado.add("    " + nome + " = sc." + metodoLeitura + ";");
    }

    public void gerarEscrita(String expressao) {
        codigoGerado.add("    System.out.println(" + expressao + ");");
    }

    public void iniciarCondicional(String condicao) {
        codigoGerado.add("    if (" + condicao + ") {");
    }

    public void iniciarSenao() {
        codigoGerado.add("    } else {");
    }

    public void finalizarCondicional() {
        codigoGerado.add("    }");
    }

    public void iniciarRepeticao(String condicao) {
        codigoGerado.add("    while (" + condicao + ") {");
    }

    public void finalizarRepeticao() {
        codigoGerado.add("    }");
    }

    public void exibirCodigo() {
        System.out.println("\n===== Código Gerado =====");
        codigoGerado.forEach(System.out::println);
    }

    public void gerarArquivo(String nomeArquivo) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(nomeArquivo))) {
            for (String linha : codigoGerado) {
                writer.write(linha);
                writer.newLine();
            }
            System.out.println("\nCódigo salvo" + nomeArquivo);
        } catch (IOException e) {
            System.err.println("Erro ao salvar arquivo: " + e.getMessage());
        }
    }

    public void executarCodigo(String nomeArquivo) {
        try {
            ProcessBuilder pbCompile = new ProcessBuilder("javac", nomeArquivo);
            pbCompile.inheritIO();
            Process compile = pbCompile.start();
            compile.waitFor();

            String nomeClasse = nomeArquivo.replace(".java", "");
            ProcessBuilder pbRun = new ProcessBuilder("java", nomeClasse);
            pbRun.inheritIO();
            Process run = pbRun.start();
            run.waitFor();
        } catch (Exception e) {
            System.err.println("Erro ao executar: " + e.getMessage());
        }
    }
}
