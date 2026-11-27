// =====================================================================================
// LEITURA 14 DE 15 - Graficos (a visao)
// Anterior: Turno.java | Proxima: Cores.java
//
// O QUE E: desenha o jogo no terminal: tabuleiro + painel do setor de cada jogador.
// So le o estado do jogo (metodos get); nunca altera tabuleiro, jogadores ou inimigos.
//
// [POR QUE] Separacao visao x modelo: um bug de tela nunca pode alterar uma regra.
// Recebe as MESMAS referencias que o Turno (criadas na Principal), entao sempre desenha
// o estado atual sem precisar ser avisado de nada.
//
// EXEMPLO DE TELA (P1 foi para o Norte, P2 ficou no centro, X em [4,4]):
//       1   2   3   4   5
//     |---|---|---|---|---|
//  1  |   |   |   |   |   |     Setor [2,3]         Setor [3,3]
//     |---|---|-*-|---|---|
//  2  |   |   *P1 *   |   |     |------*------|     |------*------|
//     |---|---|-*-|---|---|     | 3/3         |     |             |
//  3  |   |   * C *   |   |     |             |     |             |
//     |---|---|-*-|---|---|     *             *     *             *
//  4  |   |   |   | X |   |     | P1          |     | P2          |
//     |---|---|---|---|---|     | 2/6         |     | 1/7         |
//  5  |   |   |   |   |   |     |------*------|     |------*------|
//     |---|---|---|---|---|
// =====================================================================================
public class Graficos {

    // Constantes
    // Largura (em caracteres) de uma linha do painel de setor
    // Toda linha do painel tem 15 caracteres, para um segundo painel ficar alinhado ao lado.
    private static final int LARGURA_PAINEL = 15;

    // Ultima linha do painel (o painel ocupa as linhas 0 a 8 ao lado do tabuleiro)
    // O tabuleiro tem 10 linhas de texto (5 linhas de setor x 2); a 10a fica sem painel.
    private static final int ULTIMA_LINHA_PAINEL = 8;

    // Atributos
    private Tabuleiro tabuleiro;

    private Jogador p1;

    private JogadorSuporte p2;

    // Construtor
    // So guarda as referencias.
    public Graficos(Tabuleiro tabuleiro, Jogador p1, JogadorSuporte p2) {
        this.tabuleiro = tabuleiro;
        this.p1 = p1;
        this.p2 = p2;
    }

    // Metodos publicos
    // Limpa a tela e imprime o tabuleiro inteiro com os paineis
    public void imprimirJogo() {
        this.limparTela();

        // Letras vermelhas com fundo preto
        System.out.print(Cores.ANSI_RED + Cores.ANSI_BLACK_BACKGROUND);

        // Titulo
        System.out.println("-----------------------------");
        System.out.println("|   Antivirus por um dia    |");
        System.out.println("-----------------------------");

        // Numeros das colunas
        // Texto fixo, escrito a mao (nao gerado a partir de TAMANHO). Mudar o tamanho do
        // tabuleiro exigiria mexer aqui e nas larguras do painel.
        System.out.println("      1   2   3   4   5");

        // Borda superior (limite do tabuleiro: sempre parede)
        System.out.print("    |");
        for (int x = 0; x < Tabuleiro.TAMANHO; x++) {
            System.out.print("---|");
        }
        System.out.println();

        // Linhas do tabuleiro
        // [DIFICIL] O PAINEL PEGA CARONA EM CADA LINHA. O terminal so imprime de cima para
        // baixo e nao volta. Por isso o painel lateral nao e desenhado separado: cada linha
        // de texto do tabuleiro termina imprimindo a linha correspondente do painel.
        //   imprimirColunas(y) -> casas da linha y   + linha 2y   do painel
        //   imprimirLinha(y)   -> borda de baixo     + linha 2y+1 do painel
        // Repare que o laco percorre y (linhas) por fora, enquanto a matriz do Tabuleiro e
        // indexada [x][y]: o desenho precisa ir linha a linha.
        for (int y = 0; y < Tabuleiro.TAMANHO; y++) {
            this.imprimirColunas(y);
            this.imprimirLinha(y);
        }

        // Volta as cores normais do terminal
        System.out.print(Cores.ANSI_RESET);
    }

    // Metodos privados
    // Limpa a tela e move o cursor para o canto superior esquerdo
    // Codigos ANSI: ESC[H = cursor no canto; ESC[2J = apaga a tela. Funcionam no Windows
    // Terminal, PowerShell moderno, VS Code, Linux e macOS; no cmd.exe antigo viram lixo.
    private void limparTela() {
        System.out.print("\033[H\033[2J");
        System.out.flush();
    }

    // Conteudo dos setores de uma linha + portas/paredes laterais
    // [DIFICIL] So portas LESTE sao desenhadas aqui (e SUL em imprimirLinha). A porta Oeste
    // de um setor e a mesma porta Leste do vizinho, e a Norte e a Sul do vizinho de cima:
    // assim cada porta e desenhada uma vez so. A primeira parede "|" da esquerda e fixa;
    // a ultima da direita sai "|" porque a borda nao tem porta.
    private void imprimirColunas(int linha) {
        // linha + 1: o modelo conta de 0 a 4, a tela mostra de 1 a 5.
        System.out.print((linha + 1) + "   |");

        for (int x = 0; x < Tabuleiro.TAMANHO; x++) {
            System.out.print(this.conteudoSetor(x, linha));

            if (this.portaVisivel(x, linha, Direcao.Leste)) {
                System.out.print("*");
            } else {
                System.out.print("|");
            }
        }

        this.imprimirPaineis(linha * 2);
    }

    // Borda inferior de uma linha + portas para o Sul
    // Cada casa vira "-*-|" (com porta ao Sul) ou "---|" (parede).
    private void imprimirLinha(int linha) {
        System.out.print("    |");

        for (int x = 0; x < Tabuleiro.TAMANHO; x++) {
            System.out.print("-");

            if (this.portaVisivel(x, linha, Direcao.Sul)) {
                System.out.print("*");
            } else {
                System.out.print("-");
            }

            System.out.print("-|");
        }

        this.imprimirPaineis(linha * 2 + 1);
    }

    // Imprime ao lado do tabuleiro uma linha do(s) painel(is) de setor
    // E aqui que a linha do terminal termina (println no final).
    private void imprimirPaineis(int linhaPainel) {
        if (linhaPainel <= ULTIMA_LINHA_PAINEL) {
            Coordenada posicaoP1 = this.p1.getPosicao();
            Coordenada posicaoP2 = this.p2.getPosicao();

            // Jogador eliminado nao tem painel
            boolean p1Vivo = this.p1.estaVivo();
            boolean p2Vivo = this.p2.estaVivo();

            if (p1Vivo && p2Vivo && posicaoP1.compararCoordenadas(posicaoP2)) {
                // Os dois jogadores no mesmo setor: um painel so
                System.out.print("     " + this.linhaPainel(posicaoP1, linhaPainel, true, true));
            } else {
                // Setores diferentes: um painel para cada jogador vivo
                if (p1Vivo) {
                    System.out.print("     " + this.linhaPainel(posicaoP1, linhaPainel, true, false));
                }

                if (p2Vivo) {
                    System.out.print("     " + this.linhaPainel(posicaoP2, linhaPainel, false, true));
                }
            }
        }

        System.out.println();
    }

    // Conteudo de um setor no tabuleiro (sempre 3 caracteres)
    // A ordem dos if e a prioridade: centro, X, os dois jogadores, P1, P2, vazio.
    // Inimigos nao aparecem no tabuleiro (so no painel), e o tipo do setor nao aparece em
    // lugar nenhum: o jogador so descobre o oculto ao errar e o privado ao tentar procurar.
    private String conteudoSetor(int x, int y) {
        Coordenada coordenada = new Coordenada(x, y);

        // Jogador eliminado some do tabuleiro
        boolean temP1 = this.p1.estaVivo() && this.p1.getPosicao().compararCoordenadas(coordenada);
        boolean temP2 = this.p2.estaVivo() && this.p2.getPosicao().compararCoordenadas(coordenada);

        // O centro mostra sempre " C ", mesmo com jogadores la (como na Figura 1 do
        // enunciado); quem esta no centro aparece so no painel.
        if (x == Tabuleiro.CENTRO && y == Tabuleiro.CENTRO) {
            return " C ";
        }

        // O X fica visivel desde o inicio, como nas figuras do enunciado. O desafio e
        // chegar ate ele vivo, nao encontra-lo.
        if (this.tabuleiro.ehFonteInfeccao(coordenada)) {
            return " X ";
        }

        if (temP1 && temP2) {
            return " P ";
        }

        if (temP1) {
            return "P1 ";
        }

        if (temP2) {
            return "P2 ";
        }

        return "   ";
    }

    // A porta so aparece se um dos dois setores ligados por ela ja foi visitado
    // [DIFICIL] Regra 2.4.3a e Figura 2 do enunciado: ao entrar num setor, TODAS as portas
    // dele aparecem, inclusive as que levam a setores ainda desconhecidos. Na tela inicial
    // so aparecem as 4 portas do centro (que comeca visitado).
    private boolean portaVisivel(int x, int y, Direcao direcao) {
        Coordenada coordenada = new Coordenada(x, y);

        if (!this.tabuleiro.temPorta(coordenada, direcao)) {
            return false;
        }

        if (this.tabuleiro.setorFoiVisitado(coordenada)) {
            return true;
        }

        Coordenada vizinha = this.tabuleiro.getCoordenadaVizinha(coordenada, direcao);

        if (vizinha == null) {
            return false;
        }

        return this.tabuleiro.setorFoiVisitado(vizinha);
    }

    // Uma linha do painel de um setor (sempre LARGURA_PAINEL caracteres)
    //
    // Linhas do painel:
    //   0 = "Setor [linha,coluna]"     5 = portas Oeste e Leste
    //   1 = vazia                      6 = nomes (P1 em 7 colunas, P2 em 4)
    //   2 = porta Norte                7 = ATK/DEF de cada um
    //   3 = inimigos "1/1 3/3 2/2"     8 = porta Sul
    //   4 = "|             |"
    private String linhaPainel(Coordenada coordenada, int linhaPainel, boolean mostraP1, boolean mostraP2) {
        Setor setor = this.tabuleiro.getSetor(coordenada);

        // Jogadores que aparecem no painel (P1 sempre primeiro)
        // Quando so o P2 aparece, ele ocupa a primeira coluna (nome1/status1).
        String nome1 = "";
        String status1 = "";
        String nome2 = "";
        String status2 = "";

        if (mostraP1) {
            nome1 = "P1";
            status1 = this.p1.getAtaque() + "/" + this.p1.getDefesa();
        }

        if (mostraP2) {
            if (mostraP1) {
                nome2 = "P2";
                status2 = this.p2.getAtaque() + "/" + this.p2.getDefesa();
            } else {
                nome1 = "P2";
                status1 = this.p2.getAtaque() + "/" + this.p2.getDefesa();
            }
        }

        switch (linhaPainel) {
            // [DIFICIL] "Setor [y+1, x+1]" = LINHA, COLUNA. O enunciado escreve "[x,y]", mas
            // as figuras usam linha,coluna (Figura 2: P na linha 3, coluna 4 = "Setor [3,4]");
            // o codigo seguiu as figuras.
            case 0:
                return this.completarEspacos("Setor [" + (coordenada.getY() + 1) + "," + (coordenada.getX() + 1) + "]",
                        LARGURA_PAINEL);

            // No painel a visibilidade das portas nao e checada (simboloPorta): o painel so
            // mostra setores onde ha jogador, que ja foram visitados.
            case 2:
                return "|------" + this.simboloPorta(coordenada, Direcao.Norte, "-") + "------|";

            case 3:
                return "| " + this.completarEspacos(this.textoInimigos(setor), 11) + " |";

            case 4:
                return "|             |";

            case 5:
                return this.simboloPorta(coordenada, Direcao.Oeste, "|") + "             "
                        + this.simboloPorta(coordenada, Direcao.Leste, "|");

            case 6:
                return "| " + this.completarEspacos(nome1, 7) + this.completarEspacos(nome2, 4) + " |";

            case 7:
                return "| " + this.completarEspacos(status1, 7) + this.completarEspacos(status2, 4) + " |";

            case 8:
                return "|------" + this.simboloPorta(coordenada, Direcao.Sul, "-") + "------|";

            default:
                // Linha 1: espaco vazio entre o titulo e o desenho do setor
                return this.completarEspacos("", LARGURA_PAINEL);
        }
    }

    // "*" se o setor tem porta na direcao; senao, o simbolo de parede
    private String simboloPorta(Coordenada coordenada, Direcao direcao, String parede) {
        if (this.tabuleiro.temPorta(coordenada, direcao)) {
            return "*";
        }

        return parede;
    }

    // Inimigos do setor no formato "1/1 3/3 2/2"
    // O contador "quantidade" so serve para nao por espaco antes do primeiro.
    // Maximo: 3 inimigos x 3 caracteres + 2 espacos = 11, exatamente a largura reservada.
    private String textoInimigos(Setor setor) {
        String texto = "";
        int quantidade = 0;

        for (Inimigo inimigo : setor.getInimigos()) {
            if (quantidade > 0) {
                texto = texto + " ";
            }

            // [TEORIA] Coercao: os int de ATK e DEF viram String na concatenacao.
            texto = texto + inimigo.getAtaque() + "/" + inimigo.getDefesa();
            quantidade++;
        }

        return texto;
    }

    // Completa o texto com espacos ate o tamanho desejado
    // Nao corta texto maior que o tamanho: um status com 5+ caracteres (ex.: DEF >= 100)
    // desalinharia o painel, o que na pratica nao acontece.
    private String completarEspacos(String texto, int tamanho) {
        for (int i = texto.length(); i < tamanho; i++) {
            texto = texto + " ";
        }

        return texto;
    }
}
