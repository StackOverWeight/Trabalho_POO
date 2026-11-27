// =====================================================================================
// LEITURA 15 DE 15 - Cores
// Anterior: Graficos.java | Fim da leitura.
//
// O QUE E: copia literal da classe da secao 6.2 do enunciado: constantes com os codigos
// ANSI de cor de texto e de fundo para o terminal.
//
// O jogo usa so tres: ANSI_RED, ANSI_BLACK_BACKGROUND e ANSI_RESET (em
// Graficos.imprimirJogo). As outras ficaram porque a classe foi copiada sem alteracao.
//
// [TEORIA] public static final: constantes da classe, acessadas sem objeto
// (ex.: Cores.ANSI_RED). Cada valor e o caractere ESC (codigo 27) seguido de "[", um
// numero e "m": 30 a 37 = cor do texto, 40 a 47 = cor do fundo, 0 = volta ao normal.
//
// A classe nao tem metodos nem construtor declarado (so o padrao); a teoria recomendaria
// um construtor private numa classe que so guarda constantes, mas nao faz diferenca aqui.
// =====================================================================================
public class Cores {
    public static final String ANSI_RESET = "\u001B[0m";
    public static final String ANSI_BLACK = "\u001B[30m";
    public static final String ANSI_RED = "\u001B[31m";
    public static final String ANSI_GREEN = "\u001B[32m";
    public static final String ANSI_YELLOW = "\u001B[33m";
    public static final String ANSI_BLUE = "\u001B[34m";
    public static final String ANSI_PURPLE = "\u001B[35m";
    public static final String ANSI_CYAN = "\u001B[36m";
    public static final String ANSI_WHITE = "\u001B[37m";

    public static final String ANSI_BLACK_BACKGROUND = "\u001B[40m";
    public static final String ANSI_RED_BACKGROUND = "\u001B[41m";
    public static final String ANSI_GREEN_BACKGROUND = "\u001B[42m";
    public static final String ANSI_YELLOW_BACKGROUND = "\u001B[43m";
    public static final String ANSI_BLUE_BACKGROUND = "\u001B[44m";
    public static final String ANSI_PURPLE_BACKGROUND = "\u001B[45m";
    public static final String ANSI_CYAN_BACKGROUND = "\u001B[46m";
    public static final String ANSI_WHITE_BACKGROUND = "\u001B[47m";
}
