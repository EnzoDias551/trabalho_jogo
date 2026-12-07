package modelo;

import java.io.Serializable;

/**
 * Poção de cura que restaura vida respeitando o limite máximo do personagem.
 */
public class Pocao implements Serializable {
    private static final long serialVersionUID = 1L;
    private final int quantidadeCura;

    public Pocao(int quantidadeCura) {
        if (quantidadeCura <= 0) {
            throw new IllegalArgumentException("A cura deve ser positiva.");
        }
        this.quantidadeCura = quantidadeCura;
    }

    /**
     * Aplica a cura no personagem e retorna a quantidade efetivamente recuperada.
     */
    public int usar(Personagem personagem) {
        if (personagem == null) {
            throw new IllegalArgumentException("Personagem inválido.");
        }
        return personagem.restaurarVida(quantidadeCura);
    }

    public int getQuantidadeCura() {
        return quantidadeCura;
    }
}