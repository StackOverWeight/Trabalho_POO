// =====================================================================================
// LEITURA 3 DE 15 - Direcao
// Anterior: Coordenada.java | Proxima: TipoSetor.java
//
// O QUE E: as quatro direcoes de movimento e de portas.
//
// [TEORIA] Em Java um enum e uma CLASSE com um conjunto fixo de instancias (Norte, Sul,
// Leste, Oeste). Por ser classe, pode ter metodos, como oposta() abaixo. Usar enum em vez
// de String ou int impede valores invalidos: nao existe Direcao "Nordeste".
//
// [SUSPEITA 14] A convencao Java para constantes de enum e MAIUSCULAS (NORTE, SUL...).
// O grupo usou PascalCase (Norte). E so estilo e esta consistente no projeto todo.
// =====================================================================================
public enum Direcao {
    Norte,
    Sul,
    Leste,
    Oeste;

    // Direcao contraria (usada para abrir a porta dos dois lados)
    // Uso: se o setor A tem porta a Leste, o vizinho B precisa ter porta a Oeste.
    // Tabuleiro.conectarSetores e Tabuleiro.podeMover dependem disso.
    public Direcao oposta() {
        switch (this) {
            case Norte:
                return Sul;

            case Sul:
                return Norte;

            case Leste:
                return Oeste;

            case Oeste:
                return Leste;

            // [DIFICIL] Este default nunca roda: os 4 casos cobrem o enum inteiro.
            // Ele e obrigatorio porque, para o compilador, um switch comum nao e
            // "exaustivo". Sem ele o javac acusa "missing return statement".
            default:
                throw new IllegalStateException("Direcao invalida");
        }
    }
}
