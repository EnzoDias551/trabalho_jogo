package modelo;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Controla o estado completo da partida: encontro atual (1 a 3), turno atual,
 * jogador, inimigo atual, inventário, intervalo entre encontros, pontuação e histórico.
 */
public class Partida implements Serializable {
    private static final long serialVersionUID = 1L;
    public static final int TOTAL_ENCONTROS = 3;

    private final Personagem jogador;
    private Inimigo inimigoAtual;
    private final Inventario inventario;
    private int encontroAtual;
    private int turnoAtual;
    private int pontuacao;
    private String resultado;
    private boolean finalizada;
    private boolean aguardandoProximoEncontro;
    private final List<String> historico;

    public Partida(Personagem jogador) {
        if (jogador == null) {
            throw new IllegalArgumentException("Jogador obrigatório.");
        }
        this.jogador = jogador;
        this.inventario = new Inventario();
        this.inventario.adicionarPocao(3);
        this.encontroAtual = 1;
        this.turnoAtual = 1;
        this.pontuacao = 0;
        this.resultado = "Em andamento";
        this.finalizada = false;
        this.aguardandoProximoEncontro = false;
        this.historico = new ArrayList<>();

        criarInimigo();
        historico.add("Encontro 1/" + TOTAL_ENCONTROS + " iniciado! Adversário: " + inimigoAtual.getNome() + ".");
    }

    private void criarInimigo() {
        if (encontroAtual <= 3) {
            inimigoAtual = sortearInimigo();
        } else {
            inimigoAtual = null;
            finalizada = true;
            resultado = "Vitória";
            calcularPontuacaoFinal();
        }
    }
    
	private Inimigo sortearInimigo() {
			int sorteio = (int) (Math.random() * 3);

			switch (sorteio) {
			case 0:
				return new Goblin();
			case 1:
				return new Orc();
			case 2:
				return new Necromante();
			default:
				return new Goblin();
			}
	}

    /**
     * Executa uma ação do jogador e, se o inimigo continuar vivo, a ação automática do inimigo.
     * Ações inválidas lançam RegraJogoException sem alterar o estado nem consumir turno.
     */
    public void executarAcao(String acao) throws RegraJogoException {
        if (finalizada) {
            throw new RegraJogoException("A partida já foi encerrada (" + resultado + ").");
        }
        if (acao == null || acao.trim().isEmpty()) {
            throw new RegraJogoException("Opção inválida.");
        }

        String op = acao.trim().toUpperCase();

        // Permite usar poção no intervalo entre encontros antes de avançar
        if (aguardandoProximoEncontro) {
            if ("POCAO".equals(op) || "4".equals(op)) {
                consumirPocao(false);
                return;
            }
            throw new RegraJogoException("Inimigo derrotado! Use poções se quiser e clique em 'Próximo Encontro'.");
        }

        switch (op) {
            case "ATACAR":
            case "1":
                int dano = jogador.atacar(inimigoAtual);
                historico.add("[Turno " + turnoAtual + "] Você realizou um ataque comum (" + dano + " de dano).");
                break;

            case "HABILIDADE":
            case "2":
                String msgHab = jogador.usarHabilidade(inimigoAtual);
                historico.add("[Turno " + turnoAtual + "] " + msgHab);
                break;

            case "DEFENDER":
            case "3":
                jogador.defender();
                historico.add("[Turno " + turnoAtual + "] Você se preparou para reduzir o próximo dano recebido.");
                break;

            case "POCAO":
            case "4":
                consumirPocao(true);
                break;

            default:
                throw new RegraJogoException("Opção inválida.");
        }

        if (!inimigoAtual.estaVivo()) {
            int pontos = 100 * encontroAtual;
            pontuacao += pontos;
            historico.add("★ Você derrotou " + inimigoAtual.getNome() + "! (+" + pontos + " pts)");

            if (encontroAtual >= TOTAL_ENCONTROS) {
                encontroAtual++;
                criarInimigo();
                historico.add("🏆 Você venceu todos os inimigos e recuperou a Relíquia!");
            } else {
                aguardandoProximoEncontro = true;
                historico.add("⏸ Intervalo entre encontros: gerencie seu inventário antes de avançar.");
            }
            return;
        }

        String msgInimigo = inimigoAtual.decidirAcao(jogador);
        historico.add("[Turno " + turnoAtual + "] " + msgInimigo);

        if (!jogador.estaVivo()) {
            finalizada = true;
            resultado = "Derrota";
            calcularPontuacaoFinal();
            historico.add("💀 Você foi derrotado.");
            return;
        }

        turnoAtual++;
    }

    /**
     * Usa poção em combate ou entre encontros.
     */
    public void usarPocaoNoInventario() throws RegraJogoException {
        if (finalizada) {
            throw new RegraJogoException("A partida já foi encerrada.");
        }
        if (aguardandoProximoEncontro) {
            consumirPocao(false);
        } else {
            executarAcao("POCAO");
        }
    }

    private void consumirPocao(boolean emCombate) throws RegraJogoException {
        if (inventario.getQuantidadePocoes() <= 0) {
            throw new RegraJogoException("Você não possui poções.");
        }
        if (jogador.getVida() >= jogador.getVidaMaxima()) {
            throw new RegraJogoException("Sua vida já está no máximo.");
        }
        int curado = inventario.usarPocao(jogador);
        String tag = emCombate ? "[Turno " + turnoAtual + "] " : "[Intervalo] ";
        historico.add(tag + "Poção utilizada. Vida recuperada: " + curado);
    }

    /**
     * Avança para o próximo encontro após o intervalo de gerenciamento do inventário.
     */
    public void avancarProximoEncontro() throws RegraJogoException {
        if (finalizada) {
            throw new RegraJogoException("A partida já foi encerrada.");
        }
        if (!aguardandoProximoEncontro) {
            throw new RegraJogoException("Derrote o inimigo atual antes de avançar.");
        }
        encontroAtual++;
        aguardandoProximoEncontro = false;
        turnoAtual++;
        criarInimigo();
        if (!finalizada && inimigoAtual != null) {
            historico.add("⚔ Encontro " + encontroAtual + "/" + TOTAL_ENCONTROS
                    + " iniciado! Adversário: " + inimigoAtual.getNome() + ".");
        }
    }

    /**
     * Fórmula documentada e nunca negativa:
     * Pontos por encontro + (2 * vida restante) + bônus de vitória por eficiência de turnos.
     */
    private void calcularPontuacaoFinal() {
        int bonusVida = Math.max(0, jogador.getVida() * 2);
        int bonusVitoria = "Vitória".equals(resultado) ? Math.max(50, 300 - (turnoAtual * 10)) : 0;
        this.pontuacao = Math.max(0, this.pontuacao + bonusVida + bonusVitoria);
    }

    public void finalizarPorDesistencia() {
        if (!finalizada) {
            finalizada = true;
            resultado = "Desistência";
            calcularPontuacaoFinal();
            historico.add("🏳 Partida encerrada por desistência.");
        }
    }

    public Personagem getJogador() { return jogador; }
    public Inimigo getInimigoAtual() { return inimigoAtual; }
    public Inventario getInventario() { return inventario; }
    public int getEncontroAtual() { return encontroAtual; }
    public int getTurnoAtual() { return turnoAtual; }
    public int getPontuacao() { return pontuacao; }
    public String getResultado() { return resultado; }
    public boolean isFinalizada() { return finalizada; }
    public boolean isAguardandoProximoEncontro() { return aguardandoProximoEncontro; }
    public List<String> getHistorico() { return Collections.unmodifiableList(historico); }
}