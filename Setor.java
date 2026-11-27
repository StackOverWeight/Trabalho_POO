import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// =====================================================================================
// LEITURA 6 DE 15 - Setor
// Anterior: Sorteador.java | Proxima: Tabuleiro.java
//
// O QUE E: uma casa do tabuleiro 5x5: sua coordenada, seu tipo, suas 4 portas/paredes,
// se ja foi visitada e os inimigos (virus) que estao nela.
//
// [TEORIA] Composicao: o Setor TEM inimigos (uma lista). E por estar nessa lista que um
// inimigo "esta" num setor.
// [ERRO 1] O enunciado (2.2.2) diz que cada inimigo tem POS (X,Y) propria. No codigo o
// Inimigo nao guarda posicao: ela e implicita, e o setor que o contem. Ver Inimigo.java.
//
// [TEORIA] Colecoes (conceito 8 do enunciado): List<Inimigo> e Map<Direcao, Boolean>.
// Os < > sao polimorfismo PARAMETRICO: a mesma ArrayList/HashMap da biblioteca serve para
// qualquer tipo, e o compilador garante que so entram Inimigo / Direcao->Boolean (sem
// casts). Em Java os genericos usam "type erasure": a checagem existe so na compilacao.
// =====================================================================================
public class Setor {

    // Atributos
    // [TEORIA] Todos private: so os metodos desta classe mexem neles (encapsulamento).
    private Coordenada coordenada;

    private TipoSetor tipo;

    private boolean visitado;

    // [POR QUE] Map: acesso direto pela direcao, ex.: portas.get(Direcao.Norte).
    // true = porta, false = parede.
    // [SUSPEITA 11] Para chave enum, a teoria indica EnumMap (mais leve e ordenado);
    // HashMap funciona igual.
    // [TEORIA] O tipo declarado e a INTERFACE Map; o objeto real e um HashMap.
    // Programar para a interface permite trocar a implementacao mudando uma linha.
    private Map<Direcao, Boolean> portas;

    // [POR QUE] List (ArrayList): tamanho variavel (0 a 3, encolhe quando inimigos morrem)
    // e ordem fixa, que vira a numeracao "1 - Inimigo 2/2" na tela de ataque.
    private List<Inimigo> inimigos;

    // Construtor: comeca sem portas (todas paredes), sem inimigos e nao visitado
    public Setor(Coordenada coordenada, TipoSetor tipo) {
        this.coordenada = coordenada;
        this.tipo = tipo;
        this.visitado = false;

        // [TEORIA] "<>" (operador diamante, Java 7): o compilador deduz os tipos.
        this.portas = new HashMap<>();
        this.inimigos = new ArrayList<>();

        // [POR QUE] Coloca false nas 4 direcoes. Sem isso, portas.get(direcao) devolveria
        // null para uma direcao nunca gravada, e o auto-unboxing de Boolean (null) para
        // boolean em temPorta lancaria NullPointerException.
        // [TEORIA] Coercao (autoboxing): o literal false vira um objeto Boolean ao entrar
        // no Map.
        for (Direcao direcao : Direcao.values()) {
            this.portas.put(direcao, false);
        }
    }

    // Metodos get e set
    public Coordenada getCoordenada() {
        return this.coordenada;
    }

    public TipoSetor getTipo() {
        return this.tipo;
    }

    // "set" do tipo, usado so pelo Tabuleiro na montagem (Oculto e Privado).
    public void definirTipo(TipoSetor tipo) {
        this.tipo = tipo;
    }

    // Devolve uma copia: quem percorre a lista pode remover inimigos do setor sem erro
    //
    // [TEORIA] COPIA DEFENSIVA, com dois motivos:
    //  1. Encapsulamento: quem esta fora recebe outra lista, entao nao consegue adicionar
    //     nem remover na lista real (so por removerInimigo).
    //  2. Seguranca no laco: Turno.removerMortos percorre a COPIA e remove da ORIGINAL.
    //     Se percorresse a original com for-each e removesse dentro do laco, o Java lancaria
    //     ConcurrentModificationException (o for-each usa um Iterator, e o ArrayList detecta
    //     que foi alterado por fora dele). Alternativas da teoria: Iterator.remove() ou
    //     removeIf(i -> !i.estaVivo()).
    // A copia e RASA: os objetos Inimigo dentro dela sao os mesmos. Por isso dar dano num
    // inimigo obtido pela copia (Jogador.procurar, Turno.atacar) funciona.
    public List<Inimigo> getInimigos() {
        return new ArrayList<>(this.inimigos);
    }

    public boolean foiVisitado() {
        return this.visitado;
    }

    // Publico porque o Tabuleiro precisa marcar o centro como visitado SEM gerar inimigos.
    public void marcarComoVisitado() {
        this.visitado = true;
    }

    // Metodos
    // [TEORIA] Coercao (unboxing): get devolve Boolean, e o return converte para boolean.
    public boolean temPorta(Direcao direcao) {
        return this.portas.get(direcao);
    }

    // Nao existe "fecharPorta": as portas sao fixas (regra 2.3.6).
    public void abrirPorta(Direcao direcao) {
        this.portas.put(direcao, true);
    }

    public boolean possuiInimigos() {
        return !this.inimigos.isEmpty();
    }

    // [TEORIA] List.remove(Object) usa equals para achar o elemento. Inimigo nao
    // sobrescreve equals, entao vale o de Object, que compara identidade: remove
    // exatamente AQUELE objeto, mesmo que exista outro inimigo com os mesmos numeros.
    public void removerInimigo(Inimigo inimigo) {
        this.inimigos.remove(inimigo);
    }

    // Na primeira visita, marca o setor como visitado e gera os inimigos
    // Visitas seguintes nao fazem nada: setor ja visitado nao gera inimigos (regra 2.4.9).
    public void visitar() {
        if (!this.visitado) {
            this.marcarComoVisitado();
            this.gerarInimigos();
        }
    }

    // Cria de 1 a 3 inimigos, cada um com ATK = DEF entre 1 e 3 (regras 2.2.1 e 2.4.3b)
    // [POR QUE] Fica no Setor porque e o setor que "possui" os inimigos e sabe quando foi
    // visitado pela primeira vez. Num rascunho antigo do grupo (Sem_Classe.txt), este
    // metodo estava "sem classe definida".
    private void gerarInimigos() {
        int quantidade = Sorteador.sortear(1, 3);

        for (int i = 0; i < quantidade; i++) {
            int atributo = Sorteador.sortear(1, 3);

            // O mesmo numero e usado para ATK e DEF, porque o enunciado exige ATK = DEF.
            // [ERRO 1] Correcao, se pedirem: passar tambem this.coordenada ao construtor.
            this.inimigos.add(new Inimigo(atributo, atributo));
        }
    }
}
