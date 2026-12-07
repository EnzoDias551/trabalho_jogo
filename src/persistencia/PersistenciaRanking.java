package persistencia;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

import modelo.Ranking;

/**
 * Salva e carrega o Ranking em pasta configurável com versão e gravação via arquivo temporário.
 */
public class PersistenciaRanking {
    private static final String VERSAO = "GUARDIOES_RANKING_V1";
    private static final String NOME_ARQUIVO = "ranking.dat";
    private static final String NOME_TEMP = "ranking.tmp";

    private Path pastaDados;

    public PersistenciaRanking() {
        this(Paths.get(System.getProperty("user.home"), "GuardioesDaReliquia"));
    }

    public PersistenciaRanking(Path pastaDados) {
        setPastaDados(pastaDados);
    }

    public Path getPastaDados() {
        return pastaDados;
    }

    public void setPastaDados(Path pastaDados) {
        if (pastaDados == null) {
            throw new IllegalArgumentException("Pasta de dados não pode ser nula.");
        }
        this.pastaDados = pastaDados;
    }

    public Path getArquivoDestino() {
        return pastaDados.resolve(NOME_ARQUIVO);
    }

    public void salvar(Ranking ranking) throws IOException {
        if (ranking == null) {
            throw new IllegalArgumentException("Ranking não pode ser nulo.");
        }
        Files.createDirectories(pastaDados);
        Path destino = getArquivoDestino();
        Path temporario = pastaDados.resolve(NOME_TEMP);

        try (ObjectOutputStream saida = new ObjectOutputStream(Files.newOutputStream(temporario))) {
            saida.writeUTF(VERSAO);
            saida.writeObject(ranking);
        }

        Files.move(temporario, destino, StandardCopyOption.REPLACE_EXISTING);
    }

    public Ranking carregar() throws IOException, ClassNotFoundException {
        Path destino = getArquivoDestino();
        if (!Files.exists(destino)) {
            return new Ranking();
        }
        if (Files.size(destino) == 0) {
            throw new IOException("Arquivo de ranking vazio ou corrompido.");
        }

        try (ObjectInputStream entrada = new ObjectInputStream(Files.newInputStream(destino))) {
            String versaoLida = entrada.readUTF();
            if (!VERSAO.equals(versaoLida)) {
                throw new IOException("Versão do arquivo de ranking incompatível: " + versaoLida);
            }
            Object obj = entrada.readObject();
            if (!(obj instanceof Ranking)) {
                throw new IOException("Formato inválido no arquivo de ranking.");
            }
            Ranking ranking = (Ranking) obj;
            ranking.ordenarPorPontuacao();
            return ranking;
        }
    }
}