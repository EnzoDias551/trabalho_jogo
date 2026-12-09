package testes;

import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import modelo.Arqueiro;
import modelo.Guerreiro;
import modelo.Mago;
import modelo.Partida;
import modelo.Ranking;
import modelo.RegraJogoException;
import modelo.RegistroRanking;
import persistencia.PersistenciaPartida;
import persistencia.PersistenciaRanking;

/**
 * Testes automatizados de persistência em arquivos (usando @TempDir) e ranking.
 */
public class PersistenciaRankingTest {

    // CASO 5 (Positivo): Salvar e carregar preserva o estado completo de uma partida em andamento.
    @Test
    public void caso05_salvarECarregarPreservaEstadoCompleto(@TempDir Path tempDir)
            throws RegraJogoException, IOException, ClassNotFoundException {

        // Testa inclusive caminho com espaços e acentos dentro do diretório temporário
        Path pastaComAcento = tempDir.resolve("Pasta Teste Áéíóú");
        PersistenciaPartida persistencia = new PersistenciaPartida(pastaComAcento);

        Partida original = new Partida(new Arqueiro("Legolas"));
        original.executarAcao("ATACAR"); // Avança para turno 2 e altera vida/inimigo

        persistencia.salvar(original);
        assertTrue(persistencia.existeSalvamento());

        Partida carregada = persistencia.carregar();

        assertEquals(original.getJogador().getNome(), carregada.getJogador().getNome());
        assertEquals(original.getJogador().getVida(), carregada.getJogador().getVida());
        assertEquals(original.getJogador().getRecurso(), carregada.getJogador().getRecurso());
        assertEquals(original.getEncontroAtual(), carregada.getEncontroAtual());
        assertEquals(original.getTurnoAtual(), carregada.getTurnoAtual());
        assertEquals(original.getInimigoAtual().getVida(), carregada.getInimigoAtual().getVida());
        assertEquals(original.getInventario().getQuantidadePocoes(), carregada.getInventario().getQuantidadePocoes());
        assertEquals(original.getPontuacao(), carregada.getPontuacao());
    }

    // CASO 9 (Negativo): Arquivo corrompido ou inconsistente é recusado e preserva a partida atual.
    @Test
    public void caso09_arquivoCorrompidoRecusadoEPreservaPartidaAtual(@TempDir Path tempDir) throws IOException {
        PersistenciaPartida persistencia = new PersistenciaPartida(tempDir);

        // Simula uma partida ativa em memória
        Partida partidaEmUso = new Partida(new Guerreiro("Conan"));

        // Grava bytes inválidos/corrompidos no destino
        Files.createDirectories(tempDir);
        Files.write(persistencia.getArquivoDestino(),
                "CONTEUDO_CORROMPIDO_INVALIDO".getBytes(StandardCharsets.UTF_8));

        // Tenta carregar e verifica que lança exceção sem alterar a partida em uso
        assertThrows(IOException.class, () -> {
            Partida nova = persistencia.carregar();
            // Esta linha não deve ser alcançada
            assertNotNull(nova);
        });

        assertEquals("Conan", partidaEmUso.getJogador().getNome());
        assertEquals(120, partidaEmUso.getJogador().getVida());
        assertFalse(partidaEmUso.isFinalizada());
    }

    // CASO EXTRA: Ordenação decrescente e regra de desempate do Ranking + persistência.
    @Test
    public void casoExtra_ordenacaoDesempateEPersistenciaRanking(@TempDir Path tempDir)
            throws IOException, ClassNotFoundException {

        PersistenciaRanking persistenciaRanking = new PersistenciaRanking(tempDir);
        Ranking ranking = new Ranking();

        ranking.adicionarRegistro(new RegistroRanking("Carlos", "Mago", 500, "Derrota"));
        ranking.adicionarRegistro(new RegistroRanking("Ana", "Guerreiro", 500, "Vitória"));
        ranking.adicionarRegistro(new RegistroRanking("Bruno", "Arqueiro", 850, "Vitória"));

        persistenciaRanking.salvar(ranking);
        Ranking carregado = persistenciaRanking.carregar();
        List<RegistroRanking> lista = carregado.consultar();

        assertEquals(3, lista.size());
        // 1º: Bruno (850 pts)
        assertEquals("Bruno", lista.get(0).getNome());
        // 2º: Ana (empate em 500 pts, mas Vitória vence Derrota no desempate)
        assertEquals("Ana", lista.get(1).getNome());
        // 3º: Carlos (500 pts, Derrota)
        assertEquals("Carlos", lista.get(2).getNome());
    }
}
