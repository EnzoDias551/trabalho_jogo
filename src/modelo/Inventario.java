package modelo;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Inventario implements Serializable {
    private static final long serialVersionUID = 1L;
    private List<Pocao> pocoes;

    public Inventario() {
        pocoes = new ArrayList<Pocao>();
    }

    public void adicionarPocao(int quantidade) {
        for (int i = 0; i < quantidade; i++) pocoes.add(new Pocao(35));
    }

    public boolean usarPocao(Personagem personagem) {
        if (pocoes.isEmpty()) return false;
        pocoes.remove(0).usar(personagem);
        return true;
    }

    public int getQuantidadePocoes() { return pocoes.size(); }
}
