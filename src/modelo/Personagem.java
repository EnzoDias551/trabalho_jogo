package modelo;

import java.io.Serializable;

public abstract class Personagem implements Serializable {
    private static final long serialVersionUID = 1L;
    protected String nome;
    protected int vida;
    protected int vidaMaxima;
    protected int ataque;
    protected int defesa;
    protected int recurso;
    protected int recursoMaximo;
    protected boolean defendendo;

    public Personagem(String nome, int vida, int ataque, int defesa, int recursoMaximo) {
        if (nome == null || nome.trim().isEmpty()) throw new IllegalArgumentException("Nome inválido.");
        this.nome = nome;
        this.vidaMaxima = vida;
        this.vida = vida;
        this.ataque = ataque;
        this.defesa = defesa;
        this.recursoMaximo = recursoMaximo;
        this.recurso = recursoMaximo;
    }

    public abstract void usarHabilidade(Personagem alvo);
    public abstract String getClasse();

    public void receberDano(int dano) {
        int danoFinal = Math.max(1, dano - defesa);
        if (defendendo) danoFinal = Math.max(1, danoFinal / 2);
        vida = Math.max(0, vida - danoFinal);
        defendendo = false;
    }

    public void atacar(Personagem alvo) {
        alvo.receberDano(ataque);
    }

    public void defender() { defendendo = true; }

    public boolean estaVivo() { return vida > 0; }

    public void restaurarVida(int quantidade) {
        vida = Math.min(vidaMaxima, vida + Math.max(0, quantidade));
    }

    public boolean gastarRecurso(int quantidade) {
        if (quantidade < 0 || recurso < quantidade) return false;
        recurso -= quantidade;
        return true;
    }

    public void recuperarRecurso(int quantidade) {
        recurso = Math.min(recursoMaximo, recurso + Math.max(0, quantidade));
    }

    public String getNome() { return nome; }
    public int getVida() { return vida; }
    public int getVidaMaxima() { return vidaMaxima; }
    public int getAtaque() { return ataque; }
    public int getDefesa() { return defesa; }
    public int getRecurso() { return recurso; }
    public int getRecursoMaximo() { return recursoMaximo; }
    public boolean isDefendendo() { return defendendo; }

    public String toString() {
        return nome + " (" + getClasse() + ") - Vida: " + vida + "/" + vidaMaxima
                + " | Recurso: " + recurso + "/" + recursoMaximo;
    }
}