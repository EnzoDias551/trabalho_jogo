package modelo;

public class Mago extends Personagem {
    private static final long serialVersionUID = 1L;

    public Mago(String nome) { super(nome, 75, 27, 2, 50); }

    @Override
    public void usarHabilidade(Personagem alvo) {
        if (!gastarRecurso(15)) {
            System.out.println("Recurso insuficiente para Bola de Fogo.");
            return;
        }
        alvo.receberDano(ataque * 2 + 12);
        System.out.println(nome + " lançou Bola de Fogo!");
    }

    @Override public String getClasse() { return "Mago"; }
}
