// =====================================================================================
// LEITURA 4 DE 15 - TipoSetor
// Anterior: Direcao.java | Proxima: Sorteador.java
//
// O QUE E: os tipos de setor do enunciado (regra 2.3.9).
//
// [POR QUE] As regras de cada tipo NAO ficam aqui; ficam em quem age:
//   Oculto  -> Jogador.atacar (leitura 10)
//   Privado -> Turno.procurar (leitura 13) e Jogador.procurar (leitura 10)
// O enum so da nome aos tipos (regra "quem conhece a regra aplica a regra").
// Os tipos sao fixos: [1,1] oculto e [5,5] privado (ver Tabuleiro.configurarTiposSetores).
// =====================================================================================
public enum TipoSetor {
    Normal,  // sem regra especial
    Oculto,  // ataques dos jogadores podem errar (50%: so acertam com dado par)
    Privado  // nao e possivel procurar itens
}
