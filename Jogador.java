// =====================================================================================
// LEITURA 10 DE 15 - Jogador (P1, o jogador simples)
// Anterior: Entidade.java | Proxima: JogadorSuporte.java
//
// O QUE E: o jogador simples (P1, 2/6). Tambem e a base do JogadorSuporte (P2).
// Herda de Entidade: ATK, DEF, getters, setDefesa, estaVivo.
// Acrescenta: posicao, movimentar, procurar e o atacar com a regra do setor oculto.
//
// [TEORIA] HERANCA EM JAVA, aplicada aqui:
//   - extends significa "e um": Jogador e uma Entidade, que e um Atacante. Por isso um
//     Jogador cabe numa variavel de qualquer um desses tipos.
//   - Herdam-se os membros public e protected. Os private de Entidade (ataque, defesa)
//     existem dentro deste objeto, mas so sao acessados por getAtaque/getDefesa/setDefesa.
//   - Construtores nao sao herdados: cada classe chama o da mae com super(...).
//   - Heranca simples: uma classe estende uma so. Toda classe sem extends herda de Object.
//
// [POR QUE] Jogador NAO e abstrata: o P1 e um Jogador de verdade. O "jogador simples" e a
// propria classe base, e o suporte e uma especializacao dela. Ver a SUSPEITA 2 em
// JogadorSuporte.java.
// =====================================================================================
public class Jogador extends Entidade {

    // Constantes
    // Valores do P1 (regra 2.1.1). private: ninguem de fora precisa deles.
    private static final int ATAQUE_SIMPLES = 2;
    private static final int DEFESA_SIMPLES = 6;

    // Atributos
    private Coordenada posicao;

    // Construtores
    // [TEORIA] Polimorfismo de SOBRECARGA (ad hoc): dois construtores com o mesmo nome e
    // parametros diferentes. O compilador escolhe qual usar pela lista de argumentos, em
    // tempo de COMPILACAO. E o unico caso de sobrecarga no projeto.
    //
    // [TEORIA] CADEIA DE CONSTRUTORES. Em "new Jogador()" (o P1):
    //   Jogador() -> this(2, 6) -> Jogador(2, 6) -> super(2, 6) -> Entidade(2, 6) -> Object()
    // Em "new JogadorSuporte()" (o P2):
    //   JogadorSuporte() -> super(1, 7) -> Jogador(1, 7) -> super(1, 7) -> Entidade(1, 7)
    // Ordem real de execucao (de cima para baixo): Object, Entidade grava ATK e DEF,
    // Jogador poe no centro, JogadorSuporte termina.
    //   this(...)  chama outro construtor da MESMA classe;
    //   super(...) chama o construtor da MAE.
    // Os dois so podem ser a primeira instrucao, por isso nunca aparecem juntos.
    public Jogador() {
        this(ATAQUE_SIMPLES, DEFESA_SIMPLES);
    }

    // Usado pelo JogadorSuporte, que tem ATK e DEF diferentes
    // [POR QUE] protected para que so uma filha consiga criar um jogador com outros
    // valores; quem esta fora so tem o Jogador() de 2/6.
    // [SUSPEITA 3] Mas o projeto nao tem "package": todos os arquivos estao no pacote
    // padrao, e em Java protected tambem libera para o MESMO pacote. Na pratica a Principal
    // poderia fazer new Jogador(5, 5). O protected documenta a intencao; a protecao real
    // exigiria pacotes (ex.: modelo, controle, visao). Ordem de visibilidade, da mais
    // fechada a mais aberta: private, (sem modificador = pacote), protected, public.
    protected Jogador(int ataque, int defesa) {
        super(ataque, defesa);

        // Todo jogador comeca no centro do tabuleiro
        // [POR QUE] Escrito uma vez so, aqui, e vale para P1 e P2. A versao antiga
        // repetia a coordenada em cada construtor ("Q: rep. de codigo?").
        this.posicao = new Coordenada(Tabuleiro.CENTRO, Tabuleiro.CENTRO);
    }

    // Metodos get e set
    public Coordenada getPosicao() {
        return this.posicao;
    }

    // [TEORIA] Setter PRIVADO: de fora, a unica forma de mudar a posicao e movimentar(Setor),
    // que recebe um Setor real do tabuleiro. E impossivel colocar o jogador numa coordenada
    // inventada (encapsulamento).
    private void setPosicao(Coordenada posicao) {
        this.posicao = posicao;
    }

    // Metodos
    // Tira do alvo o valor do ATK. No setor oculto, so acerta se o dado der par
    //
    // [TEORIA] SOBRESCRITA (override): implementa o atacar exigido por Atacante. O
    // Inimigo tem a MESMA assinatura com OUTRA regra. Qual roda e decidido na EXECUCAO,
    // pelo tipo real do objeto (ligacao dinamica) -> polimorfismo de INCLUSAO.
    // @Override pede ao compilador para conferir que isto realmente sobrescreve algo; sem
    // ele, um nome digitado errado criaria um metodo novo sem aviso.
    // Regras da sobrescrita: mesmo nome e parametros, retorno compativel, visibilidade
    // igual ou maior (aqui public, como na interface).
    //
    // [POR QUE] A regra do setor oculto fica AQUI, e nao no Turno, por isso atacar recebe
    // o Setor: o ataque fica autossuficiente ("quem conhece a regra aplica a regra").
    // Fora do setor oculto o jogador SEMPRE acerta (todo ATK >= 1).
    @Override
    public void atacar(Entidade alvo, Setor setor) {
        if (setor.getTipo() == TipoSetor.Oculto) {
            int numero = Sorteador.sortear(1, 6);

            // Impar (1, 3, 5) = errou: sai sem dar dano. Chance de 50%.
            if (numero % 2 != 0) {
                return;
            }
        }

        alvo.setDefesa(alvo.getDefesa() - this.getAtaque());
    }

    // Vai para o setor recebido
    // [POR QUE] Nao valida nada: as validacoes (inimigos no setor, porta existe) ficam no
    // Turno e no Tabuleiro, que tem as informacoes para isso.
    public void movimentar(Setor setor) {
        this.setPosicao(setor.getCoordenada());
    }

    // Sorteia 1 a 6: 1-3 nada, 4 = +1 DEF, 5 = +2 DEF, 6 = todos os inimigos do setor perdem 1 DEF.
    // No setor privado nao e possivel procurar.
    // Devolve o numero sorteado (0 se nao procurou), para o Turno saber o que foi encontrado
    //
    // [POR QUE] Devolver o numero entrou no ultimo commit. Antes o Turno tentava deduzir o
    // resultado comparando DEFs antes e depois, o que falhava no caso "saiu 6, mas o setor
    // nao tem inimigos".
    // [SUSPEITA 8] O 0 e um "numero magico" que quer dizer "nao procurou". Defesa: 0 nunca
    // sai num dado de 1 a 6. Alem disso a regra do privado e checada DUAS vezes (aqui e em
    // Turno.procurar, que ja bloqueia antes): e uma protecao extra. Correcao: uma constante
    // com nome ou um enum de resultado.
    // P2 herda este metodo sem alteracao: quando o P2 procura, a DEF ganha e a dele.
    public int procurar(Setor setor) {
        if (setor.getTipo() == TipoSetor.Privado) {
            return 0;
        }

        int numero = Sorteador.sortear(1, 6);

        // 1, 2 e 3 nao tem case: nada acontece (nao ha default).
        switch (numero) {
            case 6:
                // getInimigos devolve uma copia RASA: os objetos Inimigo sao os mesmos,
                // entao o dano dado aqui vale para os inimigos reais do setor.
                // Os que morrem sao removidos depois, pelo Turno (removerMortos).
                for (Inimigo inimigo : setor.getInimigos()) {
                    inimigo.setDefesa(inimigo.getDefesa() - 1);
                }
                break;

            case 5:
                this.setDefesa(this.getDefesa() + 2);
                break;

            case 4:
                this.setDefesa(this.getDefesa() + 1);
                break;
        }

        return numero;
    }
}
