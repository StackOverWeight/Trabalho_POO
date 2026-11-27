// =====================================================================================
// LEITURA 8 DE 15 - Atacante (interface)
// Anterior: Tabuleiro.java | Proxima: Entidade.java
//
// O QUE E: o contrato "sei atacar uma entidade dentro de um setor".
// Implementado por Jogador e Inimigo, atraves de Entidade (que o declara com implements).
//
// [TEORIA] INTERFACE x CLASSE ABSTRATA em Java:
//                          Interface                     Classe abstrata
//   Atributos de instancia nao (so constantes)           sim, inclusive private
//   Construtor             nao tem                       tem (filhas chamam super(...))
//   Metodos                abstratos e public implicitos; abstratos e concretos,
//                          desde o Java 8, default/static qualquer visibilidade
//   Quantas por classe     uma classe implementa varias  uma classe estende so uma
//   Relacao                "sabe fazer" (capacidade)     "e um" (identidade comum)
//   Pode dar new?          nao                           nao
//
// [POR QUE] Atacante e interface, e nao classe abstrata:
//   - Nao tem estado nem codigo comum para guardar. Seria uma classe abstrata vazia.
//   - Java so permite estender UMA classe. Como classe, Atacante gastaria a unica "vaga"
//     de superclasse de Entidade com um contrato vazio. Como interface, nao gasta, e pode
//     ser somada a qualquer classe futura (ex.: uma armadilha que ataca mas nao tem DEF).
//   - Turno.resolverAtaque(Atacante atacante, ...) depende so da promessa "sabe atacar",
//     nao de quem o objeto e. E o uso classico de interface: programar para o contrato.
//   Admissao honesta: hoje todo Atacante e uma Entidade, entao a interface nao e
//   estritamente necessaria. Ela tambem cumpre o conceito pedido no enunciado, mas esta
//   no papel certo: separar o contrato da implementacao.
//
// [TEORIA] Polimorfismo de INCLUSAO: uma variavel do tipo Atacante pode guardar um
// Jogador, um JogadorSuporte ou um Inimigo. Ver Turno.resolverAtaque (leitura 13).
// =====================================================================================
public interface Atacante {

    // Ataca o alvo; o setor e usado para regras especiais (ex.: setor oculto)
    //
    // [POR QUE] O parametro setor existe porque o ataque do JOGADOR depende do tipo do
    // setor. O Inimigo recebe o parametro e o ignora.
    // [SUSPEITA 7] Isso fere de leve o principio de segregacao de interfaces (o contrato
    // carrega um parametro que so uma implementacao usa). Defesa: a mesma assinatura para
    // todos permite o resolverAtaque generico; o custo e um parametro a mais.
    //
    // [TEORIA] O "public" aqui e redundante: todo metodo abstrato de interface ja e
    // public (e abstract). Nao e erro.
    public void atacar(Entidade alvo, Setor setor);
}
