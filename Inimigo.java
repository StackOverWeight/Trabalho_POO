// =====================================================================================
// LEITURA 12 DE 15 - Inimigo (virus)
// Anterior: JogadorSuporte.java | Proxima: Turno.java
//
// O QUE E: um virus de um setor. ATK = DEF, entre 1 e 3 (criado por Setor.gerarInimigos).
// Inimigos so atacam (regras 2.2.4 e 2.2.5): nao tem movimentar, procurar nem recuperar.
//
// [TEORIA] Heranca: extends Entidade. Herda ATK, DEF, getters, setDefesa e estaVivo, e
// so acrescenta a sua versao de atacar.
//
// [ERRO 1] O enunciado (2.2.2) diz: "Cada inimigo ocupa uma posicao no tabuleiro (POS),
// com duas coordenadas (X,Y)". Esta classe NAO tem atributo de posicao. A posicao e
// implicita: o inimigo "esta" no Setor cuja lista o contem (composicao).
// Defesa: inimigos nunca se movem; guardar a posicao duplicaria um dado que o Setor ja
// tem, e duas copias de um mesmo dado podem divergir.
// Correcao, se pedirem (pequena, nao muda mais nada):
//     private final Coordenada posicao;
//     public Inimigo(int ataque, int defesa, Coordenada posicao) {
//         super(ataque, defesa);
//         this.posicao = posicao;
//     }
//     e em Setor.gerarInimigos: new Inimigo(atributo, atributo, this.coordenada)
// Como Coordenada e imutavel, o inimigo pode guardar a mesma referencia do setor sem risco.
// =====================================================================================
public class Inimigo extends Entidade {

    // Construtor
    // [TEORIA] Construtor nao e herdado: este repassa os valores para Entidade com super.
    public Inimigo(int ataque, int defesa) {
        super(ataque, defesa);
    }

    // Metodos
    // Sorteia 1 a 6: se for par, tira do alvo o valor do ATK do inimigo
    //
    // [TEORIA] SOBRESCRITA: mesma assinatura do atacar de Jogador, regra de acerto
    // diferente. Compare:
    //   Jogador.atacar -> sempre acerta, menos no setor oculto (50%)
    //   Inimigo.atacar -> acerta so com dado par (2, 4, 6 = 50%), em qualquer setor
    // A conta do dano e a mesma: DEF do alvo menos ATK de quem ataca. O que muda e a
    // condicao de acerto, e e exatamente por isso que cada classe tem o seu atacar.
    //
    // [POR QUE] O sorteio fica DENTRO do atacar do inimigo (uma das duas opcoes que o
    // grupo discutiu; a outra era sortear no Turno). Assim o Turno trata jogador e inimigo
    // do mesmo jeito: so chama atacar (ver Turno.resolverAtaque).
    //
    // [SUSPEITA 7] O parametro setor nao e usado aqui. Ele existe porque o contrato da
    // interface Atacante e o mesmo para todos (ver Atacante.java).
    @Override
    public void atacar(Entidade alvo, Setor setor) {
        int numero = Sorteador.sortear(1, 6);

        if (numero % 2 == 0) {
            alvo.setDefesa(alvo.getDefesa() - this.getAtaque());
        }
    }
}
