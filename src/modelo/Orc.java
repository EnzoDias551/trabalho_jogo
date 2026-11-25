package modelo;

public class Orc extends Inimigo {
    private static final long serialVersionUID = 1L;
    public Orc() {
        super("Orc", 75, 18, 5);
        estrategia = "Força bruta";
    }
    @Override public String getClasse() { return "Orc"; }
}
