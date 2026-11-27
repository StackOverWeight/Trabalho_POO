// =====================================================================================
// LEITURA 7 DE 15 - Tabuleiro
// Anterior: Setor.java | Proxima: Atacante.java
//
// O QUE E: a grade 5x5 de setores, com as portas fixas, os tipos de setor e a fonte de
// infeccao (X) sorteada. Tambem responde perguntas sobre o mundo: "posso mover?",
// "isto e o X?", "qual o vizinho ao Norte?".
//
// [POR QUE] Turno e Graficos falam com o Tabuleiro, nao com cada Setor: temPorta,
// visitarSetor e setorFoiVisitado sao atalhos que buscam o setor e repassam a pergunta.
//
// MAPA DAS PORTAS (o mesmo para toda partida). * = porta, C = centro,
// O = oculto, R = privado:
//
//       1   2   3   4   5
//     |---|---|---|---|---|
//  1  | O *   *   *   *   |
//     |---|---|-*-|---|---|
//  2  |   *   *   *   *   |
//     |---|---|-*-|---|---|
//  3  |   *   * C *   *   |
//     |---|---|-*-|---|---|
//  4  |   *   *   *   *   |
//     |---|---|-*-|---|---|
//  5  |   *   *   *   * R |
//     |---|---|---|---|---|
//
// Todas as ligacoes horizontais + a coluna central na vertical = 24 portas. Para trocar
// de linha e preciso voltar a coluna 3, e todo setor (inclusive o X) e alcancavel.
//
// [SUSPEITA 12] Com "javac -Xlint:all" aparecem 3 avisos "this-escape": o construtor
// chama getCoordenadaVizinha, que e publico e poderia ser sobrescrito por uma subclasse
// ainda nao inicializada. E inofensivo (ninguem herda de Tabuleiro) e sem a flag compila
// limpo. Correcao: declarar "public final class Tabuleiro".
// =====================================================================================
public class Tabuleiro {

    // Constantes
    // public static final porque Jogador (posicao inicial) e Graficos (desenho) tambem
    // precisam delas. Um lugar so para cada valor.
    public static final int TAMANHO = 5;
    public static final int CENTRO = 2;

    // Atributos
    // [DIFICIL] A matriz e indexada setores[x][y]: COLUNA primeiro. O desenho (Graficos)
    // percorre y (linhas) por fora, porque o terminal imprime linha por linha.
    private Setor[][] setores;

    private Coordenada fonteInfeccao;

    // Construtor
    // A ordem importa: portas e tipos precisam dos setores ja criados.
    public Tabuleiro() {
        this.setores = new Setor[TAMANHO][TAMANHO];

        this.inicializarSetores();
        this.configurarPortas();
        this.configurarTiposSetores();
        this.posicionarFonteInfeccao();

        // Centro comeca visitado (portas visiveis), mas sem gerar inimigos
        // Por isso o centro nunca tem virus e suas 4 portas ja aparecem na primeira tela.
        this.getSetor(new Coordenada(CENTRO, CENTRO)).marcarComoVisitado();
    }

    // Metodos get
    // [POR QUE] "Falha rapida": uma coordenada impossivel e erro de PROGRAMACAO, nao do
    // usuario. Lancar IllegalArgumentException com mensagem clara mostra o bug na hora,
    // em vez de um ArrayIndexOutOfBoundsException sem explicacao.
    public Setor getSetor(Coordenada coordenada) {
        if (!this.coordenadaValida(coordenada)) {
            throw new IllegalArgumentException("Coordenada fora dos limites do tabuleiro.");
        }

        return this.setores[coordenada.getX()][coordenada.getY()];
    }

    // Metodos publicos
    public boolean ehFonteInfeccao(Coordenada coordenada) {
        if (!this.coordenadaValida(coordenada)) {
            return false;
        }

        // Compara conteudo (x e y), nao referencia: ver Coordenada.compararCoordenadas.
        return this.fonteInfeccao.compararCoordenadas(coordenada);
    }

    public boolean temPorta(Coordenada coordenada, Direcao direcao) {
        return this.getSetor(coordenada).temPorta(direcao);
    }

    public void visitarSetor(Coordenada coordenada) {
        this.getSetor(coordenada).visitar();
    }

    public boolean setorFoiVisitado(Coordenada coordenada) {
        return this.getSetor(coordenada).foiVisitado();
    }

    // So e possivel mover se existir porta ligando os dois setores
    // Verdadeiro so se: coordenada valida, porta no setor atual, vizinho dentro do
    // tabuleiro E porta na direcao oposta no vizinho.
    // [SUSPEITA 13] A ultima checagem e redundante hoje (conectarSetores sempre abre os
    // dois lados). E programacao defensiva contra um erro futuro na configuracao das portas.
    public boolean podeMover(Coordenada coordenada, Direcao direcao) {
        if (!this.coordenadaValida(coordenada)) {
            return false;
        }

        if (!this.temPorta(coordenada, direcao)) {
            return false;
        }

        Coordenada vizinha = this.getCoordenadaVizinha(coordenada, direcao);

        if (vizinha == null) {
            return false;
        }

        return this.temPorta(vizinha, direcao.oposta());
    }

    // Coordenada do setor ao lado na direcao dada, ou null se sair do tabuleiro
    // [POR QUE] Como Coordenada e imutavel, copia x e y, ajusta e cria uma nova.
    public Coordenada getCoordenadaVizinha(Coordenada coordenada, Direcao direcao) {
        if (!this.coordenadaValida(coordenada)) {
            return null;
        }

        int x = coordenada.getX();
        int y = coordenada.getY();

        // [DIFICIL] Norte diminui y porque a linha 0 e a primeira impressa (a de cima).
        // [TEORIA] Curiosidade: este switch sobre um enum, dentro de OUTRA classe, faz o
        // javac gerar o arquivo Tabuleiro$1.class, uma classe sintetica que guarda a tabela
        // "constante do enum -> caso do switch". O switch dentro de Direcao nao precisa dela.
        switch (direcao) {
            case Norte:
                y--;
                break;

            case Sul:
                y++;
                break;

            case Leste:
                x++;
                break;

            case Oeste:
                x--;
                break;
        }

        Coordenada vizinha = new Coordenada(x, y);

        if (!this.coordenadaValida(vizinha)) {
            return null;
        }

        return vizinha;
    }

    // Metodos privados (montagem do tabuleiro)
    // [TEORIA] Privados: as portas e os tipos so sao definidos uma vez, no construtor.
    // Ninguem de fora consegue reconfigurar o tabuleiro no meio do jogo (encapsulamento).
    private void inicializarSetores() {
        // Dois for aninhados: x (coluna) por fora, y (linha) por dentro -> 25 setores Normal.
        for (int x = 0; x < TAMANHO; x++) {
            for (int y = 0; y < TAMANHO; y++) {
                this.setores[x][y] = new Setor(new Coordenada(x, y), TipoSetor.Normal);
            }
        }
    }

    // Portas fixas: todas as ligacoes horizontais e a coluna central
    // Atende a regra 2.3.6 (portas definidas pelo programador, em tempo de compilacao).
    // O centro fica com as 4 portas abertas automaticamente (regra 2.3.8).
    private void configurarPortas() {
        // Conecta horizontalmente todos os setores de cada linha
        // x vai so ate TAMANHO - 2 (x < TAMANHO - 1): o ultimo setor de cada linha ja foi
        // ligado pelo penultimo, e nao ha nada a Leste dele (borda = parede, regra 2.3.7).
        // 5 linhas x 4 ligacoes = 20 portas.
        for (int y = 0; y < TAMANHO; y++) {
            for (int x = 0; x < TAMANHO - 1; x++) {
                this.conectarSetores(x, y, Direcao.Leste);
            }
        }

        // Conecta verticalmente os setores da coluna central
        // 4 ligacoes (linha 0-1, 1-2, 2-3, 3-4).
        for (int y = 0; y < TAMANHO - 1; y++) {
            this.conectarSetores(CENTRO, y, Direcao.Sul);
        }
    }

    // Abre a porta nos dois setores (o atual e o vizinho na direcao dada)
    // Por isso cada ligacao e uma porta "dos dois lados": Leste em um, Oeste no outro.
    private void conectarSetores(int x, int y, Direcao direcao) {
        Coordenada atual = new Coordenada(x, y);
        Coordenada vizinha = this.getCoordenadaVizinha(atual, direcao);

        // Vizinho fora do tabuleiro: fica parede
        if (vizinha == null) {
            return;
        }

        this.getSetor(atual).abrirPorta(direcao);
        this.getSetor(vizinha).abrirPorta(direcao.oposta());
    }

    // Tipos fixos: [1,1] oculto e [5,5] privado (na tela); o resto e normal
    // [POR QUE] O enunciado nao diz quantos nem onde; fixar e simples e deterministico.
    // Se o X cair num deles, a regra especial nunca chega a valer (entrar no X encerra).
    private void configurarTiposSetores() {
        this.setores[0][0].definirTipo(TipoSetor.Oculto);
        this.setores[TAMANHO - 1][TAMANHO - 1].definirTipo(TipoSetor.Privado);
    }

    // Sorteia a posicao do X em qualquer setor, menos o centro
    // [TEORIA] do-while: o corpo roda pelo menos uma vez ANTES do teste. E o laco certo
    // aqui, porque precisa sortear antes de saber se caiu no centro. Repete so nesse caso
    // (chance de 1 em 25 por tentativa).
    private void posicionarFonteInfeccao() {
        int x;
        int y;

        do {
            x = Sorteador.sortear(0, TAMANHO - 1);
            y = Sorteador.sortear(0, TAMANHO - 1);
        } while (x == CENTRO && y == CENTRO);

        this.fonteInfeccao = new Coordenada(x, y);
    }

    // false para null e para x ou y fora de [0, TAMANHO - 1].
    private boolean coordenadaValida(Coordenada coordenada) {
        if (coordenada == null) {
            return false;
        }

        return coordenada.getX() >= 0 && coordenada.getX() < TAMANHO
                && coordenada.getY() >= 0 && coordenada.getY() < TAMANHO;
    }
}
