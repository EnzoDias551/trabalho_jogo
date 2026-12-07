package modelo;

/**
 * Subclasse concreta Guerreiro: alta resistência e habilidade "Golpe Poderoso".
 */
public class Guerreiro extends Personagem {
    private static final long serialVersionUID = 1L;
    private static final int CUSTO_HABILIDADE = 10;

    public Guerreiro(String nome) {
        super(nome, 120, 18, 7, 30);
    }

    @Override
    public String usarHabilidade(Personagem alvo) throws RegraJogoException {
        if (alvo == null) {
            throw new RegraJogoException("Alvo inválido para Golpe Poderoso.");
        }
        if (!gastarRecurso(CUSTO_HABILIDADE)) {
            throw new RegraJogoException(
                    "Recurso insuficiente para Golpe Poderoso (custo: " + CUSTO_HABILIDADE + ").");
        }
        int dano = alvo.receberDano(ataque * 2 + 8);
        return nome + " usou Golpe Poderoso e causou " + dano + " de dano em " + alvo.getNome() + "!";
    }

    @Override
    public String getClasse() {
        return "Guerreiro";
    }
}