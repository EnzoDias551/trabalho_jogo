package modelo;

public class Guerreiro extends Personagem {
    private static final long serialVersionUID = 1L;

    public Guerreiro(String nome) { super(nome, 120, 18, 7, 30); }

    @Override
    public void usarHabilidade(Personagem alvo) {
        if (!gastarRecurso(10)) {
            System.out.println("Recurso insuficiente para Golpe Poderoso.");
            return;
        }
        alvo.receberDano(ataque * 2 + 8);
        System.out.println(nome + " usou Golpe Poderoso!");
    }

    @Override public String getClasse() { return "Guerreiro"; }
}