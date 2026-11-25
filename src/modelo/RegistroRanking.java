package modelo;

import java.io.Serializable;

public class RegistroRanking implements Serializable {
    private static final long serialVersionUID = 1L;
    private String nome;
    private String classe;
    private int pontuacao;
    private String resultado;

    public RegistroRanking(String nome, String classe, int pontuacao, String resultado) {
        this.nome = nome;
        this.classe = classe;
        this.pontuacao = pontuacao;
        this.resultado = resultado;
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
