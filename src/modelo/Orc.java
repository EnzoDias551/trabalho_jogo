package modelo;

/**
 * Adversário do 2º encontro: força bruta e defesa reativa quando fica com pouca vida.
 */
public class Orc extends Inimigo {
    private static final long serialVersionUID = 1L;

    public Orc() {
        super("Orc", 75, 18, 5);
        this.estrategia = "Força bruta (defende mais quando <= 50% de vida)";
    }

    @Override
    public String decidirAcao(Personagem jogador) {
        int chanceDefesa = (vida <= vidaMaxima / 2) ? 40 : 15;
        if (getRandom().nextInt(100) < chanceDefesa) {
            defender();
            return nome + " ergueu a guarda para reduzir o próximo dano.";
        }
        int dano = atacar(jogador);
        return nome + " desferiu um golpe bruto e causou " + dano + " de dano.";
    }

    @Override
    public String getClasse() {
        return "Orc";
    }
}