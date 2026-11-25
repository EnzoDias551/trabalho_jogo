package modelo;

import java.io.Serializable;

public class Pocao implements Serializable {
    private static final long serialVersionUID = 1L;
    private int quantidadeCura;

    public Pocao(int quantidadeCura) {
        if (quantidadeCura <= 0) throw new IllegalArgumentException("A cura deve ser positiva.");
        this.quantidadeCura = quantidadeCura;
    }

    public void usar(Personagem personagem) {
        int antes = personagem.getVida();
        personagem.restaurarVida(quantidadeCura);
        System.out.println("Poção utilizada. Vida recuperada: " + (personagem.getVida() - antes));
    }

    public int getQuantidadeCura() { return quantidadeCura; }
}
