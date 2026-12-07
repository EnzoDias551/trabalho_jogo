package modelo;

/**
 * Subclasse concreta Mago: alto ataque e reserva de recurso, com habilidade "Bola de Fogo".
 */
public class Mago extends Personagem {
    private static final long serialVersionUID = 1L;
    private static final int CUSTO_HABILIDADE = 15;

    public Mago(String nome) {
        super(nome, 75, 27, 2, 50);
    }

    @Override
    public String usarHabilidade(Personagem alvo) throws RegraJogoException {
        if (alvo == null) {
            throw new RegraJogoException("Alvo inválido para Bola de Fogo.");
        }
        if (!gastarRecurso(CUSTO_HABILIDADE)) {
            throw new RegraJogoException(
                    "Recurso insuficiente para Bola de Fogo (custo: " + CUSTO_HABILIDADE + ").");
        }
        int dano = alvo.receberDano(ataque * 2 + 12);
        return nome + " lançou Bola de Fogo e causou " + dano + " de dano em " + alvo.getNome() + "!";
    }

    @Override
    public String getClasse() {
        return "Mago";
    }
}