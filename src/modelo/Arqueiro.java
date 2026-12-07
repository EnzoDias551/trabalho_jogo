package modelo;

/**
 * Subclasse concreta Arqueiro: atributos equilibrados e habilidade "Flecha Precisa".
 */
public class Arqueiro extends Personagem {
    private static final long serialVersionUID = 1L;
    private static final int CUSTO_HABILIDADE = 12;

    public Arqueiro(String nome) {
        super(nome, 90, 23, 4, 40);
    }

    @Override
    public String usarHabilidade(Personagem alvo) throws RegraJogoException {
        if (alvo == null) {
            throw new RegraJogoException("Alvo inválido para Flecha Precisa.");
        }
        if (!gastarRecurso(CUSTO_HABILIDADE)) {
            throw new RegraJogoException(
                    "Recurso insuficiente para Flecha Precisa (custo: " + CUSTO_HABILIDADE + ").");
        }
        int dano = alvo.receberDano(ataque * 2);
        return nome + " usou Flecha Precisa e causou " + dano + " de dano em " + alvo.getNome() + "!";
    }

    @Override
    public String getClasse() {
        return "Arqueiro";
    }
}