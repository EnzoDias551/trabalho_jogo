package modelo;

public class Arqueiro extends Personagem {
    private static final long serialVersionUID = 1L;

    public Arqueiro(String nome) { super(nome, 90, 23, 4, 40); }

    @Override
    public void usarHabilidade(Personagem alvo) {
        if (!gastarRecurso(12)) {
            System.out.println("Recurso insuficiente para Flecha Precisa.");
            return;
        }
        alvo.receberDano(ataque * 2);
        System.out.println(nome + " usou Flecha Precisa!");
    }

    @Override public String getClasse() { return "Arqueiro"; }
}
