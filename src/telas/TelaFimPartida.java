package telas;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

import modelo.Partida;
import modelo.Personagem;
import persistencia.PersistenciaRanking;

/**
 * Tela dedicada ao encerramento da partida (Seções 2 e 7).
 * Exibe resultado final (Vitória/Derrota), quantidade de turnos, pontuação
 * e oferece botões para Nova Partida, Ranking ou Menu Inicial.
 */
public class TelaFimPartida extends JDialog {

    private boolean novaPartida = false;
    private boolean voltarMenu = false;

    public TelaFimPartida(JFrame dono, Partida partida, PersistenciaRanking persistenciaRanking) {
        super(dono, "Fim da Jornada", true);
        setSize(480, 340);
        setLocationRelativeTo(dono);
        setLayout(new BorderLayout(10, 10));

        boolean vitoria = "Vitória".equalsIgnoreCase(partida.getResultado());
        Personagem jogador = partida.getJogador();

        // Banner superior
        JLabel lblBanner = new JLabel(
                vitoria ? "VITÓRIA! RELÍQUIA RECUPERADA!" : "FIM DE JOGO - " + partida.getResultado().toUpperCase(),
                SwingConstants.CENTER
        );
        lblBanner.setFont(new Font("SansSerif", Font.BOLD, 18));
        lblBanner.setOpaque(true);
        lblBanner.setBorder(BorderFactory.createEmptyBorder(15, 10, 15, 10));
        if (vitoria) {
            lblBanner.setBackground(new Color(200, 245, 205));
            lblBanner.setForeground(new Color(0, 100, 0));
        } else {
            lblBanner.setBackground(new Color(250, 210, 210));
            lblBanner.setForeground(new Color(140, 0, 0));
        }
        add(lblBanner, BorderLayout.NORTH);

        // Resumo estatístico da partida
        JPanel painelResumo = new JPanel(new GridLayout(5, 1, 6, 6));
        painelResumo.setBorder(BorderFactory.createEmptyBorder(15, 30, 15, 30));

        painelResumo.add(new JLabel("Guardião: " + jogador.getNome() + " (" + jogador.getClasse() + ")"));
        painelResumo.add(new JLabel("Resultado: " + partida.getResultado()));
        painelResumo.add(new JLabel("Quantidade de Turnos: " + partida.getTurnoAtual()));
        painelResumo.add(new JLabel("Vida Restante: " + jogador.getVida() + " / " + jogador.getVidaMaxima()));

        JLabel lblPontos = new JLabel("Pontuação Final: " + partida.getPontuacao() + " pontos");
        lblPontos.setFont(new Font("SansSerif", Font.BOLD, 16));
        painelResumo.add(lblPontos);

        add(painelResumo, BorderLayout.CENTER);

        // Botões finais
        JPanel painelBotoes = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        JButton btnNova = new JButton("Nova Partida");
        btnNova.addActionListener(e -> {
            novaPartida = true;
            dispose();
        });

        JButton btnRanking = new JButton("Ver Ranking");
        btnRanking.addActionListener(e -> new TelaRanking(dono, persistenciaRanking).setVisible(true));

        JButton btnMenu = new JButton("Menu Inicial");
        btnMenu.addActionListener(e -> {
            voltarMenu = true;
            dispose();
        });

        painelBotoes.add(btnNova);
        painelBotoes.add(btnRanking);
        painelBotoes.add(btnMenu);
        add(painelBotoes, BorderLayout.SOUTH);
    }

    public boolean desejaNovaPartida() { return novaPartida; }
    public boolean desejaVoltarMenu() { return voltarMenu; }
}