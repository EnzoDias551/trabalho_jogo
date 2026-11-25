package modelo;

public class Goblin extends Inimigo {
    private static final long serialVersionUID = 1L;
    public Goblin() {
        super("Goblin", 45, 13, 2);
        estrategia = "Atacante rápido";
    }
    @Override public String getClasse() { return "Goblin"; }
}
