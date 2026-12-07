package telas;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

import modelo.Partida;
import persistencia.PersistenciaPartida;
import persistencia.PersistenciaRanking;

/**
 * Janela principal de entrada do sistema (JFrame).
 * Centraliza a navegação para criação de personagem, carregamento de partida,
 * consulta ao ranking e configurações/regras.
 */
public class TelaInicial extends JFrame {

    private Path pastaDados;
    private PersistenciaPartida persistenciaPartida;
    private PersistenciaRanking persistenciaRanking;
    private JLabel lblPastaDados;

    public TelaInicial() {
        super("Guardiões da Relíquia - Menu Principal");

        // Define diretório padrão na pasta do usuário no Windows (suporta espaços e acentos)
        this.pastaDados = Paths.get(System.getProperty("user.home"), "GuardioesDaReliquia");
        this.persistenciaPartida = new PersistenciaPartida(pastaDados);
        this.persistenciaRanking = new PersistenciaRanking(pastaDados);

        configurarJanela();
        montarInterface();
    }

    private void configurarJanela() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(520, 460);
        setMinimumSize(new Dimension(480, 420));
        setLocationRelativeTo(null); // Centraliza no monitor
        setLayout(new BorderLayout(10, 10));
    }

    private void montarInterface() {
        // Cabeçalho com título do jogo
        JPanel painelTopo = new JPanel(new BorderLayout(5, 5));
        painelTopo.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20));

        JLabel lblTitulo = new JLabel("GUARDIÕES DA RELÍQUIA", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 24));

        JLabel lblSubtitulo = new JLabel("Aventura Tática por Turnos", SwingConstants.CENTER);
        lblSubtitulo.setFont(new Font("SansSerif", Font.ITALIC, 13));
        lblSubtitulo.setForeground(Color.DARK_GRAY);

        painelTopo.add(lblTitulo, BorderLayout.CENTER);
        painelTopo.add(lblSubtitulo, BorderLayout.SOUTH);
        add(painelTopo, BorderLayout.NORTH);

        // Painel central com botões grandes de navegação
        JPanel painelBotoes = new JPanel(new GridLayout(5, 1, 10, 12));
        painelBotoes.setBorder(BorderFactory.createEmptyBorder(10, 70, 10, 70));

        JButton btnNovaPartida = new JButton("Nova Partida");
        btnNovaPartida.setFont(new Font("SansSerif", Font.BOLD, 14));
        btnNovaPartida.addActionListener(e -> abrirTelaPreparacao());

        JButton btnContinuar = new JButton("Continuar Partida Salva");
        btnContinuar.setFont(new Font("SansSerif", Font.PLAIN, 14));
        btnContinuar.addActionListener(e -> continuarPartidaSalva());

        JButton btnRanking = new JButton("Consultar Ranking");
        btnRanking.setFont(new Font("SansSerif", Font.PLAIN, 14));
        btnRanking.addActionListener(e -> new TelaRanking(this, persistenciaRanking).setVisible(true));

        JButton btnConfigRegras = new JButton("Pasta de Dados e Regras");
        btnConfigRegras.setFont(new Font("SansSerif", Font.PLAIN, 14));
        btnConfigRegras.addActionListener(e -> abrirConfiguracoesERegras());

        JButton btnSair = new JButton("Sair");
        btnSair.setFont(new Font("SansSerif", Font.PLAIN, 14));
        btnSair.addActionListener(e -> System.exit(0));

        painelBotoes.add(btnNovaPartida);
        painelBotoes.add(btnContinuar);
        painelBotoes.add(btnRanking);
        painelBotoes.add(btnConfigRegras);
        painelBotoes.add(btnSair);

        add(painelBotoes, BorderLayout.CENTER);

        // Rodapé mostrando a pasta onde os arquivos estão sendo salvos
        lblPastaDados = new JLabel("Pasta de dados: " + pastaDados.toAbsolutePath(), SwingConstants.CENTER);
        lblPastaDados.setFont(new Font("SansSerif", Font.PLAIN, 11));
        lblPastaDados.setBorder(BorderFactory.createEmptyBorder(5, 10, 12, 10));
        add(lblPastaDados, BorderLayout.SOUTH);
    }

    /**
     * Abre a tela de criação e escolha de classe do personagem (TelaPreparacao).
     */
    public void abrirTelaPreparacao() {
        TelaPreparacao prep = new TelaPreparacao(this);
        prep.setVisible(true);

        Partida novaPartida = prep.getPartidaCriada();
        if (novaPartida != null) {
            abrirTelaJogo(novaPartida);
        }
    }

    private void continuarPartidaSalva() {
        if (!persistenciaPartida.existeSalvamento()) {
            JOptionPane.showMessageDialog(this,
                    "Nenhuma partida salva foi encontrada na pasta configurada.",
                    "Aviso", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        try {
            Partida partidaCarregada = persistenciaPartida.carregar();
            abrirTelaJogo(partidaCarregada);
        } catch (IOException | ClassNotFoundException ex) {
            JOptionPane.showMessageDialog(this,
                    "Falha ao carregar a partida salva:\n" + ex.getMessage(),
                    "Arquivo inválido ou corrompido", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void abrirConfiguracoesERegras() {
        TelaRegrasConfig tela = new TelaRegrasConfig(this, pastaDados);
        tela.setVisible(true);

        // Atualiza o diretório nas classes de persistência caso o usuário tenha mudado
        Path novaPasta = tela.getPastaSelecionada();
        if (novaPasta != null) {
            this.pastaDados = novaPasta;
            this.persistenciaPartida.setPastaDados(novaPasta);
            this.persistenciaRanking.setPastaDados(novaPasta);
            this.lblPastaDados.setText("Pasta de dados: " + novaPasta.toAbsolutePath());
        }
    }

    public void abrirTelaJogo(Partida partida) {
        setVisible(false);
        new TelaJogo(this, partida, persistenciaPartida, persistenciaRanking).setVisible(true);
    }

    public static void main(String[] args) {
        // Garante que a UI Swing seja criada na Event Dispatch Thread (EDT)
        SwingUtilities.invokeLater(() -> new TelaInicial().setVisible(true));
    }
}