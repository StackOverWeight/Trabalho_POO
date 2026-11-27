// =====================================================================================
// LEITURA 2 DE 15 - Coordenada
// Anterior: Principal.java | Proxima: Direcao.java
//
// O QUE E: uma posicao (x, y) no tabuleiro. x = coluna, y = linha, de 0 a 4.
// So a tela soma 1: a coordenada (2, 1) aparece como "Setor [2,3]" (linha 2, coluna 3).
//
// [TEORIA] Encapsulamento por IMUTABILIDADE: os atributos sao private e final e nao ha
// metodos set. Depois de criada, uma Coordenada nunca muda. Para "mover" um jogador, o
// codigo troca o objeto inteiro (Jogador.setPosicao recebe outra Coordenada).
//
// [POR QUE] A mesma Coordenada e guardada em mais de um lugar: o Setor guarda a sua, e o
// jogador recebe essa MESMA referencia quando entra no setor. Se ela pudesse ser alterada,
// mexer na posicao do jogador mudaria a coordenada do setor sem ninguem perceber.
// =====================================================================================
public class Coordenada {

    // Atributos
    // [TEORIA] final: so pode receber valor uma vez, no construtor.
    // Historico: ate a revisao de 14/11 eram byte, o que obrigava a escrever
    // new Coordenada((byte) 2, (byte) 2) em todo lugar. Trocaram para int.
    private final int x; // coluna
    private final int y; // linha

    // Construtor
    public Coordenada(int x, int y) {
        this.x = x;
        this.y = y;
    }

    // Metodos get
    public int getX() {
        return this.x;
    }

    public int getY() {
        return this.y;
    }

    // Metodos
    // Devolve true se as duas coordenadas sao a mesma posicao
    //
    // [TEORIA] Por que nao usar "==" ? Porque == entre objetos compara REFERENCIAS.
    // O codigo cria varias new Coordenada(2, 2) diferentes com os mesmos valores, e
    // "a == b" daria false para elas. Este metodo compara o CONTEUDO (x e y).
    //
    // [SUSPEITA 5] O jeito "padrao" em Java seria sobrescrever equals (e, junto, hashCode,
    // porque o contrato de Object exige que objetos iguais tenham o mesmo hashCode).
    // O equals herdado de Object compara identidade, entao quem escrever a.equals(b) por
    // habito recebe false para (2,2) e (2,2).
    // Defesa: coordenadas nunca entram em HashMap, HashSet ou List.contains, entao um
    // metodo com nome explicito basta e nao ha bug hoje.
    // Correcao, se pedirem: @Override equals e hashCode (ex.: Objects.hash(x, y)).
    public boolean compararCoordenadas(Coordenada outra) {
        return this.x == outra.getX() && this.y == outra.getY();
    }
}
