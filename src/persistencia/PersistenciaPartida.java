package persistencia;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

import modelo.Partida;

/**
 * Salva e carrega a partida em pasta configurável (com suporte a espaços e acentos).
 * Escreve primeiro em arquivo temporário (.tmp) e só substitui o destino após sucesso.
 */
public class PersistenciaPartida {
    private static final String VERSAO = "GUARDIOES_PARTIDA_V1";
    private static final String NOME_ARQUIVO = "partida.dat";
    private static final String NOME_TEMP = "partida.tmp";

    private Path pastaDados;

    public PersistenciaPartida() {
        this(Paths.get(System.getProperty("user.home"), "GuardioesDaReliquia"));
    }

    public PersistenciaPartida(Path pastaDados) {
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

    public void salvar(Partida partida) throws IOException {
        if (partida == null) {
            throw new IllegalArgumentException("Partida não pode ser nula.");
        }
        Files.createDirectories(pastaDados);
        Path destino = getArquivoDestino();
        Path temporario = pastaDados.resolve(NOME_TEMP);

        try (ObjectOutputStream saida = new ObjectOutputStream(Files.newOutputStream(temporario))) {
            saida.writeUTF(VERSAO);
            saida.writeObject(partida);
        }

        Files.move(temporario, destino, StandardCopyOption.REPLACE_EXISTING);
    }

    public Partida carregar() throws IOException, ClassNotFoundException {
        Path destino = getArquivoDestino();
        if (!Files.exists(destino)) {
            throw new IOException("Arquivo de salvamento não encontrado.");
        }
        if (Files.size(destino) == 0) {
            throw new IOException("Arquivo de salvamento vazio ou corrompido.");
        }

        try (ObjectInputStream entrada = new ObjectInputStream(Files.newInputStream(destino))) {
            String versaoLida = entrada.readUTF();
            if (!VERSAO.equals(versaoLida)) {
                throw new IOException("Versão do arquivo incompatível: " + versaoLida);
            }
            Object obj = entrada.readObject();
            if (!(obj instanceof Partida)) {
                throw new IOException("Formato inválido no arquivo de partida.");
            }
            return (Partida) obj;
        }
    }

    public boolean existeSalvamento() {
        return Files.exists(getArquivoDestino());
    }

    public void excluirSalvamento() {
        try {
            Files.deleteIfExists(getArquivoDestino());
        } catch (IOException ignored) {
            // Ignora falha na exclusão após encerramento
        }
    }
}