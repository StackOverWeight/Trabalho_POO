/*
 * Trabalho Pratico - Paradigmas de Programacao
 * Arthur Paul Nickel - GRR20252825
 * Bruno Yuuki Hayashi - GRR20253206
 * Gabriel Dobrowolski Jorge - GRR20250938
 * Luiz Guilherme de Souza Mo - GRR20252981
 */

// =====================================================================================
// LEITURA 1 DE 15 - Principal (o mapa do programa)
// Proxima leitura: Coordenada.java
//
// Legenda das marcas usadas nos comentarios de todos os arquivos:
//   [POR QUE]  motivo de uma escolha de projeto
//   [TEORIA]   conceito de POO / Java que aparece naquele trecho
//   [ERRO n]   desvio em relacao ao enunciado
//   [SUSPEITA n] decisao que funciona, mas que um avaliador pode questionar
//   [DIFICIL]  trecho correto, porem confuso de ler
//   (Os numeros n seguem a lista de 15 pontos da secao 15.6 da documentacao.)
//
// O QUE ESTA CLASSE FAZ
//   E a "costura" do programa: cria cada objeto UMA vez e roda o laco de ciclos.
//   Nao tem nenhuma regra de jogo.
//
// [POR QUE] AS TRES CAMADAS DO PROJETO
//   - Modelo (dados + regras): Coordenada, Direcao, TipoSetor, Sorteador, Setor,
//     Tabuleiro, Atacante, Entidade, Jogador, JogadorSuporte, Inimigo.
//   - Controle: Turno (le o teclado, valida, chama o modelo, guarda mensagens).
//   - Visao: Graficos e Cores (so leem o estado e imprimem).
//   O modelo nao sabe que existe tela: Tabuleiro e Setor nao citam Turno nem Graficos.
//   E a ideia do MVC e do principio da responsabilidade unica (cada classe tem um
//   motivo so para mudar).
//
// [POR QUE] QUATRO REGRAS QUE EXPLICAM QUASE TODAS AS ESCOLHAS
//   1. Quem conhece a regra aplica a regra (coesao / "especialista na informacao"):
//      o dado par/impar fica em Inimigo.atacar, o setor oculto em Jogador.atacar,
//      a geracao de inimigos em Setor, a checagem de portas em Tabuleiro.podeMover.
//   2. O estado so muda por metodos que conhecem a regra (encapsulamento).
//   3. Nunca quebrar na mao do usuario (entrada lida como String), mas falhar rapido
//      em erro de programacao (IllegalArgumentException em Tabuleiro.getSetor).
//   4. Um lugar para cada valor: constantes static final e um unico Random.
// =====================================================================================
public class Principal {

    // Constantes
    // [TEORIA] static final = constante da classe: um valor so, que nao muda.
    // Fica aqui porque so a Principal controla quantos ciclos o jogo tem (regra 2.4.1).
    private static final int MAXIMO_CICLOS = 25;

    // Ponto de entrada: cria os objetos e repete os ciclos ate o jogo acabar
    // [TEORIA] main e static: a JVM chama o metodo sem criar um objeto Principal.
    public static void main(String[] args) {
        // Inicializacao dos elementos do jogo.
        // A ordem importa: Graficos e Turno precisam receber os objetos ja criados.
        //
        // [TEORIA] Polimorfismo de sobrecarga: "new Jogador()" usa o construtor sem
        // parametros (2/6). O outro construtor, Jogador(int, int), e protected e so o
        // JogadorSuporte usa. Ver Jogador.java (leitura 10).
        Jogador p1 = new Jogador();
        JogadorSuporte p2 = new JogadorSuporte();
        Tabuleiro tabuleiro = new Tabuleiro();

        // [TEORIA] Em Java, uma variavel de objeto guarda uma REFERENCIA. Passar p1 para
        // Graficos e para Turno copia a referencia, nao o objeto. Os dois enxergam o MESMO
        // P1: quando o Turno muda a DEF dele, o Graficos ja mostra o valor novo no proximo
        // desenho, sem nenhum aviso entre eles.
        Graficos graficos = new Graficos(tabuleiro, p1, p2);
        Turno turno = new Turno(tabuleiro, p1, p2, graficos);

        // Ciclo: turno do P1, turno do P2 e turno dos inimigos (regras 2.4.1 e 2.4.2).
        //
        // A condicao tem uma parte para cada forma de terminar o jogo (regra 2.4.10):
        //   ciclo < MAXIMO_CICLOS         -> ainda ha ciclos
        //   p1.estaVivo() || p2.estaVivo() -> alguem continua vivo
        //   turno.getVencedor() == null    -> ninguem entrou no X
        // Ela so e checada no comeco de cada ciclo; o meio do ciclo se protege sozinho:
        // turnoJogador para se o jogador morreu ou se alguem venceu.
        int ciclo = 0;
        while (ciclo < MAXIMO_CICLOS && (p1.estaVivo() || p2.estaVivo()) && turno.getVencedor() == null) {
            // [TEORIA] Polimorfismo de inclusao: o mesmo metodo turnoJogador(Jogador)
            // recebe p1 (Jogador) e p2 (JogadorSuporte, que E UM Jogador).
            turno.turnoJogador(p1);
            turno.turnoJogador(p2);

            // Turno dos inimigos: cada inimigo ataca 1 vez cada jogador do seu setor
            // (regra 2.4.6). So acontece se ninguem venceu neste ciclo.
            //
            // [POR QUE] O laco dos inimigos ficou na Principal (e nao no Turno) por decisao
            // do grupo (PARTE_D.md): assim o ciclo inteiro fica visivel num lugar so.
            //
            // Ordem: todos os inimigos do setor do P1 atacam o P1; depois todos os do
            // setor do P2 atacam o P2. Se os dois estao no mesmo setor, cada inimigo ataca
            // cada jogador exatamente uma vez, como o enunciado pede; so a ordem difere do
            // exemplo do enunciado (inimigo por inimigo), e o resultado e o mesmo.
            //
            // Jogador morto: o laco ainda roda, mas turnoInimigo sai na primeira linha.
            if (turno.getVencedor() == null) {
                Setor setorP1 = tabuleiro.getSetor(p1.getPosicao());
                // [TEORIA] for-each sobre getInimigos(), que devolve uma COPIA da lista
                // (ver Setor.java). Percorrer a copia e seguro mesmo se a lista original
                // mudar durante o laco.
                for (Inimigo inimigo : setorP1.getInimigos()) {
                    turno.turnoInimigo(p1, inimigo, setorP1);
                }

                Setor setorP2 = tabuleiro.getSetor(p2.getPosicao());
                for (Inimigo inimigo : setorP2.getInimigos()) {
                    turno.turnoInimigo(p2, inimigo, setorP2);
                }
            }

            ciclo++;
        }

        // Tela final, com as ultimas mensagens (ex.: ataques e eliminacoes do ultimo ciclo).
        // [DIFICIL] Sem esta chamada, os ataques do ultimo turno de inimigos nunca
        // apareceriam, porque a mensagem so e impressa depois de redesenhar a tela
        // (ver Turno.mostrarTela, leitura 13).
        turno.mostrarTela();

        terminarJogo(turno.getVencedor(), p1, p2);

        // [POR QUE] Existe um unico Scanner no programa (dentro do Turno). Ele e fechado
        // uma vez, aqui no fim. Fechar um Scanner(System.in) fecha o System.in para todos.
        turno.encerrar();
    }

    // Mostra o resultado final do jogo.
    // A ordem dos if define a prioridade: vitoria vem antes das derrotas. Assim, quem
    // entra no X exatamente no 25o ciclo vence.
    //
    // [SUSPEITA 6 / DIFICIL] "vencedor == p1" compara REFERENCIAS, nao conteudo.
    // Esta certo de proposito: existe um unico objeto P1 e um unico P2, e a pergunta e
    // "o vencedor e ESTE objeto?" (identidade). equals nao faria sentido aqui.
    private static void terminarJogo(Jogador vencedor, Jogador p1, JogadorSuporte p2) {
        if (vencedor == p1) {
            System.out.println("P1 venceu o jogo!");
        } else if (vencedor == p2) {
            System.out.println("P2 venceu o jogo!");
        } else if (!p1.estaVivo() && !p2.estaVivo()) {
            System.out.println("Derrota: os dois jogadores foram eliminados.");
        } else {
            // [TEORIA] Coercao: o int MAXIMO_CICLOS vira String na concatenacao.
            System.out.println("Derrota: os " + MAXIMO_CICLOS + " ciclos acabaram.");
        }
    }
}
