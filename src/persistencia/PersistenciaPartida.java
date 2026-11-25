package persistencia;

import java.io.*;

import modelo.Partida;

public class PersistenciaPartida {
    private static final String CAMINHO = "partida.dat";

    public void salvar(Partida partida) throws IOException {
        ObjectOutputStream saida = new ObjectOutputStream(new FileOutputStream(CAMINHO));
        try { saida.writeObject(partida); }
        finally { saida.close(); }
    }

    public Partida carregar() throws IOException, ClassNotFoundException {
        ObjectInputStream entrada = new ObjectInputStream(new FileInputStream(CAMINHO));
        try { return (Partida) entrada.readObject(); }
        finally { entrada.close(); }
    }

    public boolean existeSalvamento() {
        return new File(CAMINHO).exists();
    }

    public void excluirSalvamento() {
        new File(CAMINHO).delete();
    }
}
