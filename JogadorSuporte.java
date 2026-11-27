// =====================================================================================
// LEITURA 11 DE 15 - JogadorSuporte (P2)
// Anterior: Jogador.java | Proxima: Inimigo.java
//
// O QUE E: o jogador de suporte (P2, 1/7). ATK menor que o do P1 (regra 2.1.4), DEF
// maior e a habilidade de recuperar defesa (regra 2.1.3).
//
// [TEORIA] Heranca em dois niveis: JogadorSuporte e um Jogador, que e uma Entidade, que
// e um Atacante. Herda posicao, atacar, movimentar, procurar, estaVivo e os getters; so
// acrescenta recuperar. Por isso a classe tem tao poucas linhas.
//
// [SUSPEITA 2] Pela teoria, extends quer dizer "e um". Aqui o P2 "e um jogador simples",
// mas o enunciado trata os dois como tipos IRMAOS.
// Defesa: funciona e respeita o principio de substituicao de Liskov: em todo lugar que
// espera um Jogador, o P2 entra sem surpresa, porque so ACRESCENTA comportamento (nao muda
// nem remove nada do pai). Tambem evita uma classe JogadorSimples vazia.
// Correcao, se pedirem: Jogador abstrata com duas filhas, JogadorSimples e JogadorSuporte.
//
// A regra 2.1.5 ("suporte nao existe sem jogador simples") nao tem checagem explicita:
// fica representada pela heranca e pelo fato de Turno e Graficos exigirem os dois jogadores.
// =====================================================================================
public class JogadorSuporte extends Jogador {

    // Constantes que representam os atributos
    private static final int ATAQUE_SUPORTE = 1;
    private static final int DEFESA_SUPORTE = 7;

    // DEF ganha ao usar recuperar
    // [POR QUE] public porque o Turno usa o valor na mensagem ("P2 recuperou 2 de DEF").
    // Assim o numero 2 nao fica repetido em dois arquivos.
    public static final int BONUS_RECUPERACAO = 2;

    // Construtor
    // [TEORIA] Chama o construtor protected de Jogador com super(...), obrigatoriamente na
    // primeira linha. Ordem de execucao: Object -> Entidade(1, 7) -> Jogador(1, 7), que poe
    // o jogador no centro -> este construtor termina.
    public JogadorSuporte() {
        super(ATAQUE_SUPORTE, DEFESA_SUPORTE);
    }

    // Metodos
    // Da +2 DEF ao alvo (ele mesmo ou o P1), so se estiverem no mesmo setor
    //
    // [TEORIA] Polimorfismo de INCLUSAO: o parametro e do tipo Jogador, entao aceita o P1
    // (Jogador) e o proprio P2 (JogadorSuporte, que E UM Jogador). Em Turno.recuperar:
    // p2.recuperar(p2) e p2.recuperar(p1).
    // Recuperar a si mesmo sempre funciona: a coordenada do P2 e sempre igual a ela mesma.
    // Se o alvo estiver em outro setor, nao faz nada (sem erro); quem avisa o usuario e o
    // Turno, que checa antes.
    public void recuperar(Jogador alvo) {
        if (alvo.getPosicao().compararCoordenadas(this.getPosicao())) {
            alvo.setDefesa(alvo.getDefesa() + BONUS_RECUPERACAO);
        }
    }
}
