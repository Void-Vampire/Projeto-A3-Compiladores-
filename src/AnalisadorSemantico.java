import java.util.*;

public class AnalisadorSemantico {
    private Set<String> variaveisDeclaradas = new HashSet<>();


    // Verificação de Variavel
    public void registrarVariavel(String nome) {
        if (variaveisDeclaradas.contains(nome)) {
            throw new RuntimeException("Erro semantico: variável '" + nome + "' já foi declarada");
        }
        variaveisDeclaradas.add(nome);
    }

    public void verificarVariavel(String nome) {
        if (!variaveisDeclaradas.contains(nome)) {
            throw new RuntimeException("Erro semantico: variável '" + nome + "' não foi declarada");
        }
    }

    // Verificação de Atribuir um valor
    public void verificarAtribuicao(String nome) {
        verificarVariavel(nome);
    }


    public void verificarExpressao(String expressao) {
        // Ignora textos literais entre aspas ("exemplo")
        String expressaoLimpa = expressao.replaceAll("\"[^\"]*\"", "");

        // Verifica apenas identificadores fora de aspas
        for (String var : expressaoLimpa.split("[^a-zA-Z0-9_]")) {
            if (var.matches("[a-zA-Z_][a-zA-Z0-9_]*") && !variaveisDeclaradas.contains(var)) {
                throw new RuntimeException("Erro semantico: variável '" + var + "' usada sem declaração!");
            }
        }
    }

}
