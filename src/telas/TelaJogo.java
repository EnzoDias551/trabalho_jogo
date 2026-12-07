package telas;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;

import modelo.Inimigo;
import modelo.Partida;
import modelo.Personagem;
import modelo.Ranking;
import modelo.RegraJogoException;
import modelo.RegistroRanking;
import persistencia.PersistenciaPartida;
import persistencia.PersistenciaRanking;

/**
 * Tela principal da partida em Java Swing.
 * Controla o combate por turnos de forma síncrona via eventos dos botões
 * (sem threads, timers ou laços de espera).
 */
public class TelaJogo extends JFrame {

    private final TelaInicial telaInicial;
    private Partida partida;
    private final PersistenciaPartida persistenciaPartida;
    private final PersistenciaRanking persistenciaRanking;

    private JLabel lblEncontro;
    private JLabel lblTurno;
    private JLabel lblPontuacao;
    private JLabel lblAvisoIntervalo;

    private JLabel lblNomeJogador;
    private JProgressBar barraVidaJogador;
    private JProgressBar barraRecursoJogador;
    private JLabel lblAtributosJogador;

    private JLabel lblNomeInimigo;
    private JProgressBar barraVidaInimigo;
    private JLabel lblEstrategiaInimigo;
    private JLabel lblAtributosInimigo;

    private JLabel lblPocoes;
    private JTextArea areaHistorico;

    private JButton btnAtacar;
    private JButton btnDefender;
    private JButton btnHabilidade;
    private JButton btnInventario;
    private JButton btnProximoEncontro;

    private JButton btnSalvar;
    private JButton btnCarregar;
    private JButton btnDesistir;
    private JButton btnRanking;

    private boolean fimProcessado = false;

    public TelaJogo(TelaInicial telaInicial, Partida partida,
                    PersistenciaPartida persistenciaPartida,
                    PersistenciaRanking persistenciaRanking) {
        super("Guardiões da Relíquia - Combate Tático");
        this.telaInicial = telaInicial;
        this.partida = partida;
        this.persistenciaPartida = persistenciaPartida;
        this.persistenciaRanking = persistenciaRanking;

        configurarJanela();
        montarInterface();
        atualizarInterface();
    }

    private void configurarJanela() {
        setSize(880, 620);
        setMinimumSize(new Dimension(800, 540));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                voltarParaMenu();
            }
        });
    }

    private void montarInterface() {
        // --- NORTE: Encontro, Turno, Pontuação e Faixa de Intervalo ---
        JPanel painelNorte = new JPanel(new BorderLayout(5, 5));
        painelNorte.setBorder(BorderFactory.createEmptyBorder(10, 15, 5, 15));

        JPanel painelBarraSuperior = new JPanel(new GridLayout(1, 3, 10, 0));
        lblEncontro = new JLabel("", SwingConstants.LEFT);
        lblEncontro.setFont(new Font("SansSerif", Font.BOLD, 15));

        lblTurno = new JLabel("", SwingConstants.CENTER);
        lblTurno.setFont(new Font("SansSerif", Font.BOLD, 15));

        lblPontuacao = new JLabel("", SwingConstants.RIGHT);
        lblPontuacao.setFont(new Font("SansSerif", Font.BOLD, 15));

        painelBarraSuperior.add(lblEncontro);
        painelBarraSuperior.add(lblTurno);
        painelBarraSuperior.add(lblPontuacao);

        lblAvisoIntervalo = new JLabel(
                "INIMIGO DERROTADO! Abra o Inventário se quiser usar poções e clique em 'Próximo Encontro'.",
                SwingConstants.CENTER
        );
        lblAvisoIntervalo.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblAvisoIntervalo.setOpaque(true);
        lblAvisoIntervalo.setBackground(new Color(255, 243, 205));
        lblAvisoIntervalo.setForeground(new Color(120, 80, 0));
        lblAvisoIntervalo.setVisible(false);

        painelNorte.add(painelBarraSuperior, BorderLayout.NORTH);
        painelNorte.add(lblAvisoIntervalo, BorderLayout.SOUTH);
        add(painelNorte, BorderLayout.NORTH);

        // --- CENTRO: Status (Jogador, Inimigo, Inventário) + Histórico ---
        JPanel painelCentro = new JPanel(new BorderLayout(10, 10));
        painelCentro.setBorder(BorderFactory.createEmptyBorder(0, 15, 0, 15));

        JPanel painelCards = new JPanel(new GridLayout(1, 3, 10, 10));

        // Card Jogador
        JPanel cardJogador = new JPanel(new GridLayout(4, 1, 4, 4));
        cardJogador.setBorder(BorderFactory.createTitledBorder("Guardião"));
        lblNomeJogador = new JLabel();
        lblNomeJogador.setFont(new Font("SansSerif", Font.BOLD, 13));

        barraVidaJogador = new JProgressBar();
        barraVidaJogador.setStringPainted(true);
        barraVidaJogador.setForeground(new Color(46, 139, 87));

        barraRecursoJogador = new JProgressBar();
        barraRecursoJogador.setStringPainted(true);
        barraRecursoJogador.setForeground(new Color(65, 105, 225));

        lblAtributosJogador = new JLabel();

        cardJogador.add(lblNomeJogador);
        cardJogador.add(barraVidaJogador);
        cardJogador.add(barraRecursoJogador);
        cardJogador.add(lblAtributosJogador);

        // Card Inimigo
        JPanel cardInimigo = new JPanel(new GridLayout(4, 1, 4, 4));
        cardInimigo.setBorder(BorderFactory.createTitledBorder("Adversário"));
        lblNomeInimigo = new JLabel();
        lblNomeInimigo.setFont(new Font("SansSerif", Font.BOLD, 13));

        barraVidaInimigo = new JProgressBar();
        barraVidaInimigo.setStringPainted(true);
        barraVidaInimigo.setForeground(new Color(178, 34, 34));

        lblAtributosInimigo = new JLabel();
        lblEstrategiaInimigo = new JLabel();

        cardInimigo.add(lblNomeInimigo);
        cardInimigo.add(barraVidaInimigo);
        cardInimigo.add(lblAtributosInimigo);
        cardInimigo.add(lblEstrategiaInimigo);

        // Card Inventário (atalho visual + botão para TelaInventario)
        JPanel cardInventario = new JPanel(new GridLayout(4, 1, 4, 4));
        cardInventario.setBorder(BorderFactory.createTitledBorder("Inventário"));
        lblPocoes = new JLabel();
        lblPocoes.setFont(new Font("SansSerif", Font.BOLD, 13));

        btnInventario = new JButton("Abrir Inventário / Usar Poção");
        btnInventario.addActionListener(e -> abrirTelaInventario());

        cardInventario.add(lblPocoes);
        cardInventario.add(new JLabel("Poção de Cura: +35 HP"));
        cardInventario.add(btnInventario);
        cardInventario.add(new JLabel(""));

        painelCards.add(cardJogador);
        painelCards.add(cardInimigo);
        painelCards.add(cardInventario);

        // Histórico de ações
        areaHistorico = new JTextArea();
        areaHistorico.setEditable(false);
        areaHistorico.setFont(new Font("Monospaced", Font.PLAIN, 12));
        areaHistorico.setLineWrap(true);
        areaHistorico.setWrapStyleWord(true);

        JScrollPane scrollHistorico = new JScrollPane(areaHistorico);
        scrollHistorico.setBorder(BorderFactory.createTitledBorder("Histórico de Ações e Efeitos"));

        painelCentro.add(painelCards, BorderLayout.NORTH);
        painelCentro.add(scrollHistorico, BorderLayout.CENTER);
        add(painelCentro, BorderLayout.CENTER);

        // --- SUL: Comandos de Turno e Gerenciamento ---
        JPanel painelSul = new JPanel(new GridLayout(2, 1, 6, 6));
        painelSul.setBorder(BorderFactory.createEmptyBorder(5, 15, 12, 15));

        JPanel painelCombate = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 2));
        btnAtacar = new JButton("Atacar");
        btnDefender = new JButton("Defender");
        btnHabilidade = new JButton("Habilidade Especial");
        btnProximoEncontro = new JButton("Próximo Encontro >>");

        btnAtacar.addActionListener(e -> executarAcao("ATACAR"));
        btnDefender.addActionListener(e -> executarAcao("DEFENDER"));
        btnHabilidade.addActionListener(e -> executarAcao("HABILIDADE"));
        btnProximoEncontro.addActionListener(e -> avancarEncontro());

        painelCombate.add(btnAtacar);
        painelCombate.add(btnDefender);
        painelCombate.add(btnHabilidade);
        painelCombate.add(btnProximoEncontro);

        JPanel painelSistema = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 2));
        btnSalvar = new JButton("Salvar Partida");
        btnCarregar = new JButton("Carregar Partida");
        btnRanking = new JButton("Ranking");
        btnDesistir = new JButton("Desistir / Menu");

        btnSalvar.addActionListener(e -> salvarPartida());
        btnCarregar.addActionListener(e -> carregarPartida());
        btnRanking.addActionListener(e -> new TelaRanking(this, persistenciaRanking).setVisible(true));
        btnDesistir.addActionListener(e -> voltarParaMenu());

        painelSistema.add(btnSalvar);
        painelSistema.add(btnCarregar);
        painelSistema.add(btnRanking);
        painelSistema.add(btnDesistir);

        painelSul.add(painelCombate);
        painelSul.add(painelSistema);
        add(painelSul, BorderLayout.SOUTH);
    }

    private void executarAcao(String codigoAcao) {
        try {
            partida.executarAcao(codigoAcao);
            atualizarInterface();
            verificarFimDePartida();
        } catch (RegraJogoException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Ação não permitida", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void abrirTelaInventario() {
        TelaInventario telaInv = new TelaInventario(this, partida);
        telaInv.setVisible(true);
        atualizarInterface();
        verificarFimDePartida();
    }

    private void avancarEncontro() {
        try {
            partida.avancarProximoEncontro();
            atualizarInterface();
        } catch (RegraJogoException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Aviso", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void salvarPartida() {
        try {
            persistenciaPartida.salvar(partida);
            JOptionPane.showMessageDialog(this, "Partida salva com sucesso!", "Salvar", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this,
                    "Erro ao gravar arquivo de salvamento:\n" + ex.getMessage(),
                    "Erro de arquivo", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void carregarPartida() {
        try {
            Partida carregada = persistenciaPartida.carregar();
            // Só substitui a partida em memória se o carregamento foi concluído sem falhas
            this.partida = carregada;
            this.fimProcessado = carregada.isFinalizada();
            atualizarInterface();
            JOptionPane.showMessageDialog(this, "Partida carregada com sucesso!", "Carregar", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException | ClassNotFoundException ex) {
            JOptionPane.showMessageDialog(this,
                    "Não foi possível carregar o arquivo (partida atual preservada):\n" + ex.getMessage(),
                    "Erro ao carregar", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Quando a partida acaba (Vitória ou Derrota), grava no ranking, apaga o save
     * e abre a TelaFimPartida dedicada.
     */
    private void verificarFimDePartida() {
        if (!partida.isFinalizada() || fimProcessado) {
            return;
        }
        fimProcessado = true;

        Personagem jogador = partida.getJogador();
        Ranking ranking;
        try {
            ranking = persistenciaRanking.carregar();
        } catch (IOException | ClassNotFoundException ex) {
            ranking = new Ranking();
        }

        ranking.adicionarRegistro(new RegistroRanking(
                jogador.getNome(),
                jogador.getClasse(),
                partida.getPontuacao(),
                partida.getResultado()
        ));

        try {
            persistenciaRanking.salvar(ranking);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this,
                    "Erro ao salvar ranking:\n" + ex.getMessage(),
                    "Erro de arquivo", JOptionPane.ERROR_MESSAGE);
        }

        persistenciaPartida.excluirSalvamento();

        // Abre a tela dedicada de encerramento
        TelaFimPartida telaFim = new TelaFimPartida(this, partida, persistenciaRanking);
        telaFim.setVisible(true);

        if (telaFim.desejaNovaPartida()) {
            dispose();
            telaInicial.abrirTelaPreparacao();
        } else if (telaFim.desejaVoltarMenu()) {
            dispose();
            telaInicial.setVisible(true);
        }
    }

    private void atualizarInterface() {
        Personagem jogador = partida.getJogador();
        Inimigo inimigo = partida.getInimigoAtual();

        int encontroVisivel = Math.min(Partida.TOTAL_ENCONTROS, partida.getEncontroAtual());
        lblEncontro.setText("Encontro: " + encontroVisivel + " / " + Partida.TOTAL_ENCONTROS);
        lblTurno.setText("Turno: " + partida.getTurnoAtual());
        lblPontuacao.setText("Pontuação: " + partida.getPontuacao());

        lblNomeJogador.setText(jogador.getNome() + " [" + jogador.getClasse() + "]");
        barraVidaJogador.setMaximum(jogador.getVidaMaxima());
        barraVidaJogador.setValue(jogador.getVida());
        barraVidaJogador.setString("Vida: " + jogador.getVida() + "/" + jogador.getVidaMaxima());

        barraRecursoJogador.setMaximum(jogador.getRecursoMaximo());
        barraRecursoJogador.setValue(jogador.getRecurso());
        barraRecursoJogador.setString("Recurso: " + jogador.getRecurso() + "/" + jogador.getRecursoMaximo());

        lblAtributosJogador.setText("Ataque: " + jogador.getAtaque()
                + " | Defesa: " + jogador.getDefesa()
                + (jogador.isDefendendo() ? " (Defendendo)" : ""));

        if (inimigo != null && inimigo.estaVivo()) {
            lblNomeInimigo.setText(inimigo.getNome());
            barraVidaInimigo.setMaximum(inimigo.getVidaMaxima());
            barraVidaInimigo.setValue(inimigo.getVida());
            barraVidaInimigo.setString("Vida: " + inimigo.getVida() + "/" + inimigo.getVidaMaxima());
            lblAtributosInimigo.setText("Ataque: " + inimigo.getAtaque() + " | Defesa: " + inimigo.getDefesa());
            lblEstrategiaInimigo.setText(inimigo.getEstrategia());
        } else if (inimigo != null) {
            lblNomeInimigo.setText(inimigo.getNome() + " (Derrotado)");
            barraVidaInimigo.setValue(0);
            barraVidaInimigo.setString("Vida: 0/" + inimigo.getVidaMaxima());
            lblAtributosInimigo.setText("-");
            lblEstrategiaInimigo.setText("Pronto para o próximo encontro");
        } else {
            lblNomeInimigo.setText("Nenhum inimigo ativo");
            barraVidaInimigo.setValue(0);
            barraVidaInimigo.setString("0/0");
            lblAtributosInimigo.setText("-");
            lblEstrategiaInimigo.setText("-");
        }

        int qtdPocoes = partida.getInventario().getQuantidadePocoes();
        lblPocoes.setText("Poções disponíveis: " + qtdPocoes);

        StringBuilder sb = new StringBuilder();
        for (String linha : partida.getHistorico()) {
            sb.append(linha).append("\n");
        }
        areaHistorico.setText(sb.toString());
        areaHistorico.setCaretPosition(areaHistorico.getDocument().getLength());

        boolean encerrada = partida.isFinalizada();
        boolean intervalo = partida.isAguardandoProximoEncontro();

        lblAvisoIntervalo.setVisible(!encerrada && intervalo);

        btnAtacar.setEnabled(!encerrada && !intervalo);
        btnDefender.setEnabled(!encerrada && !intervalo);
        btnHabilidade.setEnabled(!encerrada && !intervalo);
        btnInventario.setEnabled(!encerrada);
        btnProximoEncontro.setEnabled(!encerrada && intervalo);
        btnSalvar.setEnabled(!encerrada);
    }

    private void voltarParaMenu() {
        if (!partida.isFinalizada()) {
            int opcao = JOptionPane.showConfirmDialog(this,
                    "Deseja realmente voltar ao menu? Progresso não salvo será perdido.",
                    "Confirmar saída", JOptionPane.YES_NO_OPTION);
            if (opcao != JOptionPane.YES_OPTION) {
                return;
            }
        }
        dispose();
        telaInicial.setVisible(true);
    }
}