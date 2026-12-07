package modelo;

/**
 * Adversário do 3º encontro: magia sombria, alternando Toque Sombrio, defesa e ataque.
 */
public class Necromante extends Inimigo {
    private static final long serialVersionUID = 1L;

    public Necromante() {
        super("Necromante", 100, 22, 4);
        this.estrategia = "Magia sombria (Toque Sombrio, barreira e ataque)";
    }

    @Override
    public String decidirAcao(Personagem jogador) {
        int sorteio = getRandom().nextInt(100);
        if (sorteio < 25) {
            defender();
            return nome + " conjurou uma barreira sombria para reduzir o próximo dano.";
        } else if (sorteio < 65) {
            int dano = jogador.receberDano(ataque + 5);
            return nome + " lançou Toque Sombrio e causou " + dano + " de dano.";
        } else {
            int dano = atacar(jogador);
            return nome + " atacou com magia sombria e causou " + dano + " de dano.";
        }
    }

    @Override
    public String getClasse() {
        return "Necromante";
    }
}