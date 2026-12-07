package modelo;

import java.util.Random;

/**
 * Classe abstrata para os inimigos dos encontros.
 * Cada subclasse sobrescreve decidirAcao(...) para definir seu comportamento próprio.
 */
public abstract class Inimigo extends Personagem {
    private static final long serialVersionUID = 1L;

    protected String estrategia;
    protected transient Random random;

    public Inimigo(String nome, int vida, int ataque, int defesa) {
        super(nome, vida, ataque, defesa, 0);
        this.random = new Random();
    }

    protected Random getRandom() {
        if (random == null) {
            random = new Random();
        }
        return random;
    }

    /**
     * Permite injetar um Random com seed fixa nos testes JUnit para resultados determinísticos.
     */
    public void setRandom(Random random) {
        if (random == null) {
            throw new IllegalArgumentException("Fonte de aleatoriedade não pode ser nula.");
        }
        this.random = random;
    }

    /**
     * Decide e executa a ação do inimigo contra o jogador e retorna a descrição do ocorrido.
     */
    public abstract String decidirAcao(Personagem jogador);

    @Override
    public String usarHabilidade(Personagem alvo) throws RegraJogoException {
        int dano = atacar(alvo);
        return nome + " atacou e causou " + dano + " de dano.";
    }

    public String getEstrategia() {
        return estrategia;
    }

    @Override
    public String getClasse() {
        return "Inimigo";
    }
}