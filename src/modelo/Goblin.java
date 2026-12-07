package modelo;

/**
 * Adversário do 1º encontro: atacante rápido (90% ataque direto / 10% defesa).
 */
public class Goblin extends Inimigo {
    private static final long serialVersionUID = 1L;

    public Goblin() {
        super("Goblin", 45, 13, 2);
        this.estrategia = "Atacante rápido (90% ataque / 10% defesa)";
    }

    @Override
    public String decidirAcao(Personagem jogador) {
        if (getRandom().nextInt(100) < 10) {
            defender();
            return nome + " se preparou para defender o próximo ataque.";
        }
        int dano = atacar(jogador);
        return nome + " atacou! Você recebeu " + dano + " de dano.";
    }

    @Override
    public String getClasse() {
        return "Goblin";
    }
}