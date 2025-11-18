import java.util.*;
public class ProgramaGerado {
  public static void main(String[] args) {
    Scanner sc = new Scanner(System.in);
    int x = 0;
    double y = 0;
    String nome = "";
    System.out.println("Digite um numero inteiro:");
    System.out.print("Digite x: ");
    x = sc.nextInt();
    System.out.println("Digite um numero real:");
    System.out.print("Digite y: ");
    y = sc.nextDouble();
    nome = "Projeto A3";
    System.out.println("Valor de x:");
    System.out.println(x);
    System.out.println("Valor de y:");
    System.out.println(y);
    System.out.println("Nome:");
    System.out.println(nome);
    if ((x > 5)) {
    System.out.println("x e maior que 5");
    } else {
    System.out.println("x e menor ou igual a 5");
    }
    System.out.println("Contagem de 1 a x:");
    while ((x > 0)) {
    System.out.println(x);
    x = (x - 1);
    }
    sc.close();
  }
}
