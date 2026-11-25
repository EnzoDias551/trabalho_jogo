package modelo;

public class Necromante extends Inimigo {
    private static final long serialVersionUID = 1L;
    public Necromante() {
        super("Necromante", 100, 22, 4);
        estrategia = "Magia sombria";
    }
    @Override public String getClasse() { return "Necromante"; }
}
