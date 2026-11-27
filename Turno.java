import java.util.Scanner;

// =====================================================================================
// LEITURA 13 DE 15 - Turno (o controlador)
// Anterior: Inimigo.java | Proxima: Graficos.java
//
// O QUE E: controla os turnos: le a entrada do usuario, valida as acoes e chama os
// metodos dos jogadores e inimigos. Guarda o vencedor e as mensagens de resultado.
// E a unica classe que le o teclado.
//
// PADRAO DE TODO METODO DE ACAO (atacar, procurar, movimentar, recuperar):
//   valida -> se invalido: escreve o motivo em "mensagem" e devolve false
//          -> se valido: chama o modelo, escreve o resultado e devolve true
// So o true conta como acao gasta (ver turnoJogador).
//
// [POR QUE] O Turno decide QUANDO algo acontece; as regras (acerto, dano, itens, portas)
// ficam nas classes do modelo. Ex.: o Turno nao sabe que o inimigo acerta com dado par.
//
// [SUSPEITA 15] Esta e a maior classe (cerca de 355 linhas): menu, leitura, validacao,
// mensagens e checagem de vitoria. Defesa: e coesa em torno de "o turno" e e a unica que
// conversa com o usuario. Correcao, se pedirem: separar a leitura de entrada e as
// mensagens em classes proprias.
// =====================================================================================
public class Turno {

    // Constantes
    // Duas acoes por turno de jogador (regra 2.4.4).
    private static final int ACOES_POR_TURNO = 2;

    // Atributos
    // [TEORIA] Sao as MESMAS referencias criadas na Principal (nao copias). Mudar a DEF
    // do p1 aqui muda o mesmo objeto que o Graficos desenha.
    private Tabuleiro tabuleiro;

    private Jogador p1;

    // [POR QUE] p2 e declarado como JogadorSuporte (e nao Jogador) porque o Turno precisa
    // chamar p2.recuperar(...), que nao existe na classe Jogador. Ver executarAcao, caso "4".
    private JogadorSuporte p2;

    private Graficos graficos;

    // [POR QUE] Um UNICO Scanner para o programa todo. Fechar um Scanner(System.in) fecha
    // o System.in para todos; a primeira versao da Principal criava um Turno (e um Scanner)
    // novo a cada turno.
    private Scanner entrada;

    // null ate alguem entrar no X; depois aponta para o objeto P1 ou P2.
    private Jogador vencedor;

    // Resultado das ultimas acoes, mostrado depois que a tela e redesenhada
    // [DIFICIL] Por que guardar em vez de imprimir na hora? Porque desenhar a tela a
    // LIMPA (Graficos.limparTela). Um println feito agora sumiria no proximo desenho.
    // Acoes do jogador SUBSTITUEM a mensagem (this.mensagem = ...).
    // Ataques de inimigos ACUMULAM (this.mensagem = this.mensagem + ...), porque varios
    // inimigos atacam antes da proxima tela.
    private String mensagem;

    // Construtor
    public Turno(Tabuleiro tabuleiro, Jogador p1, JogadorSuporte p2, Graficos graficos) {
        this.tabuleiro = tabuleiro;
        this.p1 = p1;
        this.p2 = p2;
        this.graficos = graficos;
        this.entrada = new Scanner(System.in);
        this.vencedor = null;
        this.mensagem = "";
    }

    // Metodos get
    public Jogador getVencedor() {
        return this.vencedor;
    }

    // Metodos publicos
    // Turno de um jogador (P1 ou P2): duas acoes. Acao invalida nao e contada
    //
    // [TEORIA] Polimorfismo de INCLUSAO: o parametro e Jogador, entao o mesmo codigo
    // (menu, validacao, acoes) serve ao P1 e ao P2 (JogadorSuporte e um Jogador).
    //
    // [DIFICIL] O while tem tres condicoes:
    //   acoes < ACOES_POR_TURNO   -> ainda ha acoes
    //   jogador.estaVivo()        -> jogador morto passa a vez sem menu
    //   this.vencedor == null     -> se o P1 venceu, o turno do P2 nem comeca;
    //                                se venceu na 1a acao, a 2a nao acontece
    // E "acoes" so sobe quando executarAcao devolve true. Digitar 9 nao gasta a acao:
    // o menu volta com "acao 1 de 2".
    public void turnoJogador(Jogador jogador) {
        int acoes = 0;

        while (acoes < ACOES_POR_TURNO && jogador.estaVivo() && this.vencedor == null) {
            this.mostrarTela();

            System.out.println();
            System.out.println("Vez de " + this.nome(jogador) + " - acao " + (acoes + 1) + " de " + ACOES_POR_TURNO);
            System.out.println("1 - Atacar");
            System.out.println("2 - Procurar");
            System.out.println("3 - Movimentar");

            // [SUSPEITA 6 / DIFICIL] == compara referencias: "este jogador e o objeto p2?".
            // Correto, porque so existe um objeto P2.
            if (jogador == this.p2) {
                System.out.println("4 - Recuperar defesa");
            }

            System.out.print("Escolha: ");
            String opcao = this.lerEntrada();

            if (this.executarAcao(jogador, opcao)) {
                acoes++;
            }
        }
    }

    // Turno do inimigo: um inimigo ataca um jogador
    // Chamado pela Principal, uma vez para cada par (inimigo, jogador) do mesmo setor.
    public void turnoInimigo(Jogador jogador, Inimigo inimigo, Setor setor) {
        if (!jogador.estaVivo() || !inimigo.estaVivo()) {
            return;
        }

        // Texto montado ANTES do ataque, com os valores do inimigo naquele momento.
        String texto = "Inimigo " + inimigo.getAtaque() + "/" + inimigo.getDefesa();

        // [TEORIA] Inclusao: aqui o Atacante e um Inimigo e o alvo e um Jogador.
        // Em atacar() abaixo e o contrario. O mesmo resolverAtaque serve aos dois.
        if (this.resolverAtaque(inimigo, jogador, setor)) {
            this.mensagem = this.mensagem + texto + " acertou " + this.nome(jogador)
                    + " (-" + inimigo.getAtaque() + " DEF)\n";
        } else {
            this.mensagem = this.mensagem + texto + " errou o ataque em " + this.nome(jogador) + "\n";
        }

        if (!jogador.estaVivo()) {
            this.mensagem = this.mensagem + this.nome(jogador) + " foi eliminado!\n";
        }
    }

    // Redesenha a tela e mostra as mensagens que ainda nao foram exibidas
    // Publico porque a Principal chama uma ultima vez no fim do jogo.
    public void mostrarTela() {
        this.graficos.imprimirJogo();
        System.out.print(this.mensagem);
        this.mensagem = "";
    }

    // Fecha a leitura do teclado (chamar uma vez, no fim do jogo)
    public void encerrar() {
        this.entrada.close();
    }

    // Metodos privados
    // Escolhe a acao. Devolve true se a acao foi realizada
    //
    // [POR QUE] A opcao e lida como String e comparada como String. Digitar "abc", vazio
    // ou "9" cai no default e nunca derruba o programa. Com nextInt(), uma letra lancaria
    // InputMismatchException. Efeito colateral: " 1" (com espaco) e invalido, porque nao
    // ha trim().
    // [TEORIA] switch com String existe desde o Java 7.
    private boolean executarAcao(Jogador jogador, String opcao) {
        switch (opcao) {
            case "1":
                return this.atacar(jogador);

            case "2":
                return this.procurar(jogador);

            case "3":
                return this.movimentar(jogador);

            // [DIFICIL] ONDE O POLIMORFISMO PARA. Por que nao "jogador.recuperar()"?
            // O tipo ESTATICO de "jogador" e Jogador, e o compilador so deixa chamar metodos
            // que esse tipo declara; recuperar so existe em JogadorSuporte. As saidas seriam:
            // um cast com instanceof, um recuperar vazio em Jogador, ou o que o grupo fez:
            // comparar a referencia com this.p2 e usar o atributo p2, ja tipado como
            // JogadorSuporte (sem cast).
            case "4":
                if (jogador == this.p2) {
                    return this.recuperar();
                }

                this.mensagem = "Somente P2 pode recuperar defesa.\n";
                return false;

            default:
                this.mensagem = "Opcao invalida.\n";
                return false;
        }
    }

    // Atacar um inimigo do setor
    private boolean atacar(Jogador jogador) {
        Setor setor = this.tabuleiro.getSetor(jogador.getPosicao());

        if (!setor.possuiInimigos()) {
            this.mensagem = "Nao ha inimigos neste setor.\n";
            return false;
        }

        // Lista os inimigos numerados
        // (impresso depois da tela, sem limpa-la; a numeracao segue a ordem da List)
        int numero = 1;
        for (Inimigo inimigo : setor.getInimigos()) {
            System.out.println(numero + " - Inimigo " + inimigo.getAtaque() + "/" + inimigo.getDefesa());
            numero++;
        }

        System.out.print("Qual inimigo atacar? ");
        String escolha = this.lerEntrada();

        // Procura o inimigo escolhido (comparando texto: letras nao quebram o programa)
        // [TEORIA] Coercao: "" + numero converte o int em String pela concatenacao.
        // [POR QUE] Comparar texto evita Integer.parseInt, que lancaria
        // NumberFormatException se o usuario digitasse uma letra.
        Inimigo alvo = null;
        numero = 1;
        for (Inimigo inimigo : setor.getInimigos()) {
            if (escolha.equals("" + numero)) {
                alvo = inimigo;
            }
            numero++;
        }

        if (alvo == null) {
            this.mensagem = "Inimigo invalido.\n";
            return false;
        }

        // [TEORIA] Inclusao: aqui o Atacante e o jogador e o alvo e o inimigo.
        // [SUSPEITA 9 / DIFICIL] A mensagem de erro diz "(setor oculto)" sem consultar o
        // tipo do setor. Esta certo HOJE: fora do oculto o jogador sempre acerta (todo
        // ATK >= 1), entao a unica forma de errar e estar no oculto. Se uma regra nova criar
        // outro tipo de erro, a mensagem passa a mentir. Correcao: checar setor.getTipo().
        if (this.resolverAtaque(jogador, alvo, setor)) {
            this.mensagem = this.nome(jogador) + " acertou o inimigo (-" + jogador.getAtaque() + " DEF).\n";
        } else {
            this.mensagem = this.nome(jogador) + " errou o ataque (setor oculto).\n";
        }

        if (!alvo.estaVivo()) {
            this.mensagem = this.mensagem + "Inimigo eliminado!\n";
        }

        // [POR QUE] Quem remove os mortos e o Turno (decisao do grupo, PARTE_D.md): o Setor
        // nao sabe quando houve dano; o Turno sabe.
        this.removerMortos(setor);
        return true;
    }

    // Procurar itens no setor
    // Permitido em qualquer setor menos o privado, inclusive no centro ou num setor limpo
    // (gasta a acao mesmo assim).
    private boolean procurar(Jogador jogador) {
        Setor setor = this.tabuleiro.getSetor(jogador.getPosicao());

        // [SUSPEITA 8] Esta checagem se repete em Jogador.procurar (que devolve 0).
        // Aqui ela garante que procurar no privado NAO gasta a acao.
        if (setor.getTipo() == TipoSetor.Privado) {
            this.mensagem = "Setor privado: nao e possivel procurar.\n";
            return false;
        }

        // O numero sorteado diz qual item foi encontrado
        int numero = jogador.procurar(setor);

        switch (numero) {
            case 4:
                this.mensagem = this.nome(jogador) + " encontrou um item: +1 DEF.\n";
                break;

            case 5:
                this.mensagem = this.nome(jogador) + " encontrou um item: +2 DEF.\n";
                break;

            case 6:
                if (setor.possuiInimigos()) {
                    this.mensagem = this.nome(jogador) + " encontrou um item: todos os inimigos perderam 1 DEF.\n";
                } else {
                    this.mensagem = this.nome(jogador) + " encontrou um item que tira 1 DEF dos inimigos, mas nao ha inimigos no setor.\n";
                }
                break;

            default:
                this.mensagem = this.nome(jogador) + " nao encontrou nada.\n";
                break;
        }

        // Inimigos que morreram com o item (6) saem do setor
        // Conta antes e depois de remover para informar quantos morreram.
        int inimigosAntes = setor.getInimigos().size();

        this.removerMortos(setor);

        int eliminados = inimigosAntes - setor.getInimigos().size();

        if (eliminados > 0) {
            this.mensagem = this.mensagem + eliminados + " inimigo(s) eliminado(s)!\n";
        }

        return true;
    }

    // Movimentar para um setor vizinho
    // [POR QUE] Mover gasta 1 das 2 acoes (decisao do grupo, PARTE_D.md; o enunciado so
    // fala em atacar e procurar). Um jogador pode mover duas vezes no mesmo turno se o
    // primeiro destino ja estiver limpo; um setor novo sempre nasce com 1 a 3 inimigos.
    private boolean movimentar(Jogador jogador) {
        Coordenada posicao = jogador.getPosicao();
        Setor setor = this.tabuleiro.getSetor(posicao);

        // Regra 2.4.8: so sai do setor sem inimigos. Checado ANTES de perguntar a direcao.
        if (setor.possuiInimigos()) {
            this.mensagem = "Elimine os inimigos do setor antes de se movimentar.\n";
            return false;
        }

        System.out.print("Direcao (N - Norte, S - Sul, L - Leste, O - Oeste): ");
        String escolha = this.lerEntrada();

        Direcao direcao;

        // Casos empilhados ("N" e "n") aceitam maiuscula e minuscula.
        switch (escolha) {
            case "N":
            case "n":
                direcao = Direcao.Norte;
                break;

            case "S":
            case "s":
                direcao = Direcao.Sul;
                break;

            case "L":
            case "l":
                direcao = Direcao.Leste;
                break;

            case "O":
            case "o":
                direcao = Direcao.Oeste;
                break;

            default:
                this.mensagem = "Direcao invalida.\n";
                return false;
        }

        if (!this.tabuleiro.podeMover(posicao, direcao)) {
            this.mensagem = "Nao ha porta nessa direcao.\n";
            return false;
        }

        Coordenada novaPosicao = this.tabuleiro.getCoordenadaVizinha(posicao, direcao);

        jogador.movimentar(this.tabuleiro.getSetor(novaPosicao));

        // Entrou no X: vence o jogo
        // Retorna ANTES de visitar: o setor do X nunca e visitado e nunca gera inimigos.
        // E a unica forma de vencer.
        if (this.tabuleiro.ehFonteInfeccao(novaPosicao)) {
            this.vencedor = jogador;
            return true;
        }

        // Setor novo: portas ficam visiveis e inimigos sao gerados
        this.tabuleiro.visitarSetor(novaPosicao);

        this.mensagem = this.nome(jogador) + " se movimentou.\n";
        return true;
    }

    // Habilidade especial do P2: +2 DEF nele ou no P1 (mesmo setor)
    // Conta como uma das 2 acoes (regra 2.4.5: "no lugar" de atacar e procurar).
    private boolean recuperar() {
        System.out.println("1 - Recuperar P2");
        System.out.println("2 - Recuperar P1");
        System.out.print("Escolha: ");
        String escolha = this.lerEntrada();

        switch (escolha) {
            // [TEORIA] Inclusao: recuperar(Jogador alvo) recebe o proprio P2.
            // Sempre funciona, mesmo com inimigos no setor.
            case "1":
                this.p2.recuperar(this.p2);
                this.mensagem = "P2 recuperou " + JogadorSuporte.BONUS_RECUPERACAO + " de DEF.\n";
                return true;

            case "2":
                if (!this.p1.estaVivo() || !this.p1.getPosicao().compararCoordenadas(this.p2.getPosicao())) {
                    this.mensagem = "P1 precisa estar vivo e no mesmo setor que P2.\n";
                    return false;
                }

                this.p2.recuperar(this.p1);
                this.mensagem = "P2 recuperou " + JogadorSuporte.BONUS_RECUPERACAO + " de DEF de P1.\n";
                return true;

            default:
                this.mensagem = "Opcao invalida.\n";
                return false;
        }
    }

    // Qualquer Atacante (Jogador ou Inimigo) ataca um alvo. Devolve true se acertou
    //
    // [TEORIA] O PONTO MAIS CLARO DE POLIMORFISMO DO PROJETO (inclusao / subtipo).
    //   resolverAtaque(jogador, alvo, setor)    em atacar()       -> jogador bate no inimigo
    //   resolverAtaque(inimigo, jogador, setor) em turnoInimigo() -> inimigo bate no jogador
    // O compilador so ve o TIPO ESTATICO Atacante e confere que atacar existe nele.
    // Na execucao, a JVM olha o TIPO DINAMICO (o objeto real) e chama o atacar de Jogador
    // ou de Inimigo: LIGACAO DINAMICA (dynamic dispatch). Isso so funciona por causa da
    // SOBRESCRITA (@Override atacar em Jogador e Inimigo).
    //
    // [POR QUE] Comparar a DEF antes e depois, em vez de atacar devolver boolean: o
    // contrato da interface e void, e a comparacao funciona para qualquer atacante sem o
    // Turno conhecer as regras de acerto. Funciona porque todo ATK vale pelo menos 1, entao
    // "a DEF caiu" equivale a "acertou".
    private boolean resolverAtaque(Atacante atacante, Entidade alvo, Setor setor) {
        int defesaAntes = alvo.getDefesa();

        // O Java executa o atacar do tipo real do objeto (Jogador ou Inimigo)
        atacante.atacar(alvo, setor);

        return alvo.getDefesa() < defesaAntes;
    }

    // Remove do setor os inimigos com DEF <= 0
    // [TEORIA] Percorre a COPIA (getInimigos) e remove da lista ORIGINAL (removerInimigo).
    // Se percorresse a original com for-each e removesse dentro do laco, o Java lancaria
    // ConcurrentModificationException. Ver o comentario de Setor.getInimigos.
    private void removerMortos(Setor setor) {
        for (Inimigo inimigo : setor.getInimigos()) {
            if (!inimigo.estaVivo()) {
                setor.removerInimigo(inimigo);
            }
        }
    }

    // Nome do jogador na tela
    // == compara referencias: "e o objeto p1?". Correto, porque so existe um P1.
    private String nome(Jogador jogador) {
        if (jogador == this.p1) {
            return "P1";
        }

        return "P2";
    }

    // Le uma linha digitada pelo usuario.
    // Se a entrada acabar (ex.: Ctrl+Z / Ctrl+D), encerra o jogo sem erro
    //
    // [POR QUE] Sem o hasNextLine, nextLine() lancaria NoSuchElementException quando a
    // entrada acaba (ou quando um arquivo redirecionado termina).
    // [SUSPEITA 10] System.exit(0) encerra a JVM no meio: sem mostrar o resultado final e
    // sem fechar o Scanner (o sistema fecha tudo ao sair). Correcao, se pedirem: lancar uma
    // excecao propria e trata-la na Principal.
    private String lerEntrada() {
        if (!this.entrada.hasNextLine()) {
            System.out.println();
            System.out.println("Entrada encerrada. Fim do jogo.");
            System.exit(0);
        }

        return this.entrada.nextLine();
    }
}
