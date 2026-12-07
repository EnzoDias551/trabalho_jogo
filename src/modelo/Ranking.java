package modelo;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Ordena registros por pontuação decrescente.
 * Regra de desempate documentada:
 * 1) Maior pontuação;
 * 2) Resultado "Vitória" antes de outros resultados;
 * 3) Ordem alfabética do nome.
 */
public class Ranking implements Serializable {
    private static final long serialVersionUID = 1L;
    private final List<RegistroRanking> registros;

    public Ranking() {
        this.registros = new ArrayList<>();
    }

    public void adicionarRegistro(RegistroRanking registro) {
        if (registro != null) {
            registros.add(registro);
            ordenarPorPontuacao();
        }
    }

    public void ordenarPorPontuacao() {
        Collections.sort(registros, new Comparator<RegistroRanking>() {
            @Override
            public int compare(RegistroRanking a, RegistroRanking b) {
                int cmp = Integer.compare(b.getPontuacao(), a.getPontuacao());
                if (cmp != 0) {
                    return cmp;
                }
                boolean aVenceu = "Vitória".equalsIgnoreCase(a.getResultado());
                boolean bVenceu = "Vitória".equalsIgnoreCase(b.getResultado());
                if (aVenceu != bVenceu) {
                    return aVenceu ? -1 : 1;
                }
                return a.getNome().compareToIgnoreCase(b.getNome());
            }
        });
    }

    public List<RegistroRanking> consultar() {
        ordenarPorPontuacao();
        return new ArrayList<>(registros);
    }
}