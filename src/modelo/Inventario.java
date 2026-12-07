package modelo;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Composição que gerencia as poções disponíveis para o personagem.
 */
public class Inventario implements Serializable {
    private static final long serialVersionUID = 1L;
    private final List<Pocao> pocoes;

    public Inventario() {
        this.pocoes = new ArrayList<>();
    }

    public void adicionarPocao(int quantidade) {
        if (quantidade < 0) {
            throw new IllegalArgumentException("Quantidade não pode ser negativa.");
        }
        for (int i = 0; i < quantidade; i++) {
            pocoes.add(new Pocao(35));
        }
    }

    /**
     * Consome uma poção e cura o personagem; lança RegraJogoException se estiver vazio.
     */
    public int usarPocao(Personagem personagem) throws RegraJogoException {
        if (pocoes.isEmpty()) {
            throw new RegraJogoException("Você não possui poções.");
        }
        return pocoes.remove(0).usar(personagem);
    }

    public int getQuantidadePocoes() {
        return pocoes.size();
    }

    public List<Pocao> getPocoes() {
        return new ArrayList<>(pocoes);
    }
}