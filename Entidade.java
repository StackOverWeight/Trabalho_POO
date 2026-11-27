// =====================================================================================
// LEITURA 9 DE 15 - Entidade (classe abstrata)
// Anterior: Atacante.java | Proxima: Jogador.java
//
// O QUE E: a base comum de tudo que luta: ATK, DEF e "estar vivo".
//
// HIERARQUIA (heranca):
//              Atacante  <<interface>>
//                  ^  (implements)
//              Entidade  <<abstrata>>
//               ^             ^   (extends)
//            Jogador        Inimigo
//               ^
//          JogadorSuporte
//
// [POR QUE] Entidade e classe abstrata, e nao interface:
//   - Tem atributos (ataque, defesa), construtor e codigo pronto (estaVivo, getters).
//     Interface nao pode ter estado de instancia nem construtor.
//   - Nao existe "entidade generica" no jogo, so jogador ou inimigo. Por ser abstract,
//     "new Entidade(1, 1)" nao compila ("Entidade is abstract; cannot be instantiated").
//
// [DIFICIL] Por que esta classe compila SEM implementar atacar?
//   Uma classe ABSTRATA pode deixar metodos da interface sem corpo: eles viram metodos
//   abstratos herdados (nem precisa escrever "abstract" neles). A obrigacao passa para a
//   primeira filha CONCRETA. Jogador e Inimigo sao concretas e cada uma escreve o seu
//   @Override atacar. JogadorSuporte nao precisa: herda a implementacao de Jogador.
//   Se Inimigo esquecesse o metodo, o compilador recusaria: "Inimigo is not abstract and
//   does not override abstract method atacar(Entidade,Setor) in Atacante".
//
// [TEORIA] Heranca: ATK, DEF e estaVivo foram escritos UMA vez e servem aos tres
// personagens. Isso e reuso de codigo por heranca.
// =====================================================================================
public abstract class Entidade implements Atacante {

    // Atributos
    // [TEORIA] private: as filhas HERDAM estes campos (eles existem dentro de um objeto
    // Jogador ou Inimigo), mas nao os enxergam pelo nome. Por isso Jogador usa
    // this.getAtaque(), nunca this.ataque.
    // Historico: eram protected ate a revisao de 14/11; ficaram private para fechar o acesso.
    private int ataque;
    private int defesa;

    // Construtor
    // [TEORIA] protected: so as subclasses o chamam, via super(...). Construtores NAO sao
    // herdados; cada filha escreve o seu e chama este na primeira linha.
    // [SUSPEITA 3] O projeto nao declara "package" (tudo esta no pacote padrao). Em Java,
    // protected libera para subclasses E para o mesmo pacote. Aqui isso nao muda nada,
    // porque a classe e abstrata e nao pode ser instanciada de qualquer jeito.
    protected Entidade(int ataque, int defesa) {
        this.ataque = ataque;
        this.defesa = defesa;
    }

    // Metodos get e set
    public int getAtaque() {
        return this.ataque;
    }

    public int getDefesa() {
        return this.defesa;
    }

    // [POR QUE] NAO existe setAtaque: o ATK nunca muda (o enunciado diz que o ataque dos
    // jogadores e fixo, e nenhuma regra mexe no ATK dos inimigos). Ja existiu e foi removido.
    //
    // [SUSPEITA 4] setDefesa e PUBLICO: qualquer classe pode por qualquer DEF, ate -100.
    // E o ponto fraco do encapsulamento do projeto.
    // Defesa: ataque (Jogador, Inimigo), procura (Jogador) e recuperacao (JogadorSuporte)
    // estao em classes diferentes e precisam mudar a DEF de OUTRA entidade.
    // Correcao, se pedirem: trocar por receberDano(int) e curar(int), com a regra dentro.
    public void setDefesa(int defesa) {
        this.defesa = defesa;
    }

    // Metodos
    // Viva enquanto a DEF for maior que zero
    // Morto = DEF <= 0 (regra 2.4.10c). A DEF pode ficar negativa; nao ha "piso" em 0,
    // e tambem nao ha teto (procurar e recuperar podem passar dos valores iniciais).
    public boolean estaVivo() {
        return this.defesa > 0;
    }
}
