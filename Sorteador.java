import java.util.Random;

// =====================================================================================
// LEITURA 5 DE 15 - Sorteador
// Anterior: TipoSetor.java | Proxima: Setor.java
//
// O QUE E: o unico lugar do programa que sorteia numeros.
// Quem chama: Setor.gerarInimigos (1-3), Tabuleiro.posicionarFonteInfeccao (0-4),
// Jogador.atacar e Jogador.procurar (1-6), Inimigo.atacar (1-6).
//
// [TEORIA] static = pertence a CLASSE, nao a um objeto. Sortear nao depende de nenhum
// estado, entao nao faz sentido criar "new Sorteador()": chama-se Sorteador.sortear(1, 6).
//
// [POR QUE] Historico: a primeira versao era um metodo de instancia que fazia
// "new Random()" a cada sorteio e usava nextInt(min, max + 1), que so existe a partir do
// Java 17. A versao atual usa um unico Random e nextInt(limite), que existe desde sempre.
// O projeto compila em qualquer JDK 7 ou mais novo.
//
// Detalhe: a classe nao tem construtor privado, entao "new Sorteador()" compilaria;
// so nao e usado. Numa classe utilitaria, a teoria recomenda um construtor private.
// =====================================================================================
public class Sorteador {

    // Constantes
    // Um unico gerador para o programa inteiro (static final: criado uma vez).
    private static final Random ALEATORIO = new Random();

    // Metodos
    // Sorteia um numero inteiro entre min e max (incluindo os dois)
    //
    // Como a conta funciona: nextInt(n) devolve de 0 a n-1.
    //   sortear(1, 6) -> nextInt(6) + 1 -> (0..5) + 1 -> 1..6
    //   sortear(0, 4) -> nextInt(5) + 0 -> 0..4
    public static int sortear(int min, int max) {
        return ALEATORIO.nextInt(max - min + 1) + min;
    }
}
