package modelo;

import java.io.Serializable;

/**
 * Representa o resultado de uma partida encerrada no ranking.
 */
public class RegistroRanking implements Serializable {
    private static final long serialVersionUID = 1L;
    private final String nome;
    private final String classe;
    private final int pontuacao;
    private final String resultado;

    public RegistroRanking(String nome, String classe, int pontuacao, String resultado) {
        if (nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException("Nome obrigatório no ranking.");
        }
        if (pontuacao < 0) {
            throw new IllegalArgumentException("Pontuação não pode ser negativa.");
        }
        this.nome = nome.trim();
        this.classe = (classe == null || classe.trim().isEmpty()) ? "Desconhecida" : classe.trim();
        this.pontuacao = pontuacao;
        this.resultado = (resultado == null || resultado.trim().isEmpty()) ? "Encerrada" : resultado.trim();
    }

    public String getNome() { return nome; }
    public String getClasse() { return classe; }
    public int getPontuacao() { return pontuacao; }
    public String getResultado() { return resultado; }
    public int getPontuacaoValor() { return pontuacao; }

    @Override
    public String toString() {
        return nome + " | " + classe + " | " + pontuacao + " pontos | " + resultado;
    }
}