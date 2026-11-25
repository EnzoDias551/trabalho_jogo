package modelo;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class Ranking implements Serializable {
    private static final long serialVersionUID = 1L;
    private List<RegistroRanking> registros;

    public Ranking() { registros = new ArrayList<RegistroRanking>(); }

    public void adicionarRegistro(RegistroRanking registro) {
        if (registro != null) registros.add(registro);
        ordenarPorPontuacao();
    }

    public void ordenarPorPontuacao() {
        Collections.sort(registros, new Comparator<RegistroRanking>() {
            @Override public int compare(RegistroRanking a, RegistroRanking b) {
                return Integer.compare(b.getPontuacao(), a.getPontuacao());
            }
        });
    }

    public List<RegistroRanking> consultar() {
        return new ArrayList<RegistroRanking>(registros);
    }
}
