package modelo;

import java.util.Random;

public abstract class Inimigo extends Personagem {
    private static final long serialVersionUID = 1L;
    protected String estrategia;

    public Inimigo(String nome, int vida, int ataque, int defesa) {
        super(nome, vida, ataque, defesa, 0);
    }

    public void decidirAcao(Personagem jogador) {
        Random random = new Random();
        if (random.nextInt(100) < 20) {
            defender();
            System.out.println(nome + " se preparou para defender o próximo ataque.");
        } else {
            atacar(jogador);
            System.out.println(nome + " atacou! Você recebeu dano.");
        }
    }

    @Override public void usarHabilidade(Personagem alvo) { atacar(alvo); }
    public String getEstrategia() { return estrategia; }
    @Override public String getClasse() { return "Inimigo"; }
}
