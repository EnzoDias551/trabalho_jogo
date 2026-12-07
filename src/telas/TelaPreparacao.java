package telas;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

import modelo.Arqueiro;
import modelo.Guerreiro;
import modelo.Mago;
import modelo.Partida;
import modelo.Personagem;

/**
 * Tela modal de criação de personagem (JDialog).
 * Permite digitar o nome do Guardião e comparar visualmente os cartões
 * das 3 classes (Guerreiro, Arqueiro e Mago) antes de iniciar a partida.
 */
public class TelaPreparacao extends JDialog {

    private JTextField campoNome;
    private JRadioButton rbGuerreiro;
    private JRadioButton rbArqueiro;
    private JRadioButton rbMago;
    private Partida partidaCriada;

    public TelaPreparacao(JFrame dono) {
        super(dono, "Preparação do Guardião", true);
        setSize(680, 420);
        setLocationRelativeTo(dono);
        setLayout(new BorderLayout(10, 10));

        montarInterface();
    }

    private void montarInterface() {
        // --- NORTE: Campo para o nome do jogador ---
        JPanel painelNome = new JPanel(new BorderLayout(10, 5));
        painelNome.setBorder(BorderFactory.createEmptyBorder(15, 20, 5, 20));

        JLabel lblInstrucao = new JLabel("Digite o nome do seu Guardião e escolha sua classe:");
        lblInstrucao.setFont(new Font("SansSerif", Font.BOLD, 14));

        campoNome = new JTextField();
        campoNome.setFont(new Font("SansSerif", Font.PLAIN, 14));

        painelNome.add(lblInstrucao, BorderLayout.NORTH);
        painelNome.add(campoNome, BorderLayout.CENTER);
        add(painelNome, BorderLayout.NORTH);

        // --- CENTRO: 3 Cartões comparativos das classes ---
        JPanel painelClasses = new JPanel(new GridLayout(1, 3, 12, 10));
        painelClasses.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        rbGuerreiro = new JRadioButton("Guerreiro", true);
        rbArqueiro = new JRadioButton("Arqueiro");
        rbMago = new JRadioButton("Mago");

        // ButtonGroup garante que apenas uma classe fique marcada por vez
        ButtonGroup grupoClasses = new ButtonGroup();
        grupoClasses.add(rbGuerreiro);
        grupoClasses.add(rbArqueiro);
        grupoClasses.add(rbMago);

        painelClasses.add(criarCartaoClasse(
                rbGuerreiro,
                "Alta resistência física",
                "Vida: 120 | Ataque: 18",
                "Defesa: 7 | Energia: 30",
                "Habilidade: Golpe Poderoso (10)"
        ));

        painelClasses.add(criarCartaoClasse(
                rbArqueiro,
                "Equilíbrio e precisão",
                "Vida: 90 | Ataque: 23",
                "Defesa: 4 | Energia: 40",
                "Habilidade: Flecha Precisa (12)"
        ));

        painelClasses.add(criarCartaoClasse(
                rbMago,
                "Alto dano mágico",
                "Vida: 75 | Ataque: 27",
                "Defesa: 2 | Mana: 50",
                "Habilidade: Bola de Fogo (15)"
        ));

        add(painelClasses, BorderLayout.CENTER);

        // --- SUL: Botões Cancelar e Começar Jornada ---
        JPanel painelRodape = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 10));
        JButton btnCancelar = new JButton("Cancelar");
        btnCancelar.addActionListener(e -> dispose());

        JButton btnConfirmar = new JButton("Iniciar Aventura");
        btnConfirmar.setFont(new Font("SansSerif", Font.BOLD, 13));
        btnConfirmar.addActionListener(e -> confirmarCriacao());

        painelRodape.add(btnCancelar);
        painelRodape.add(btnConfirmar);
        add(painelRodape, BorderLayout.SOUTH);
    }

    private JPanel criarCartaoClasse(JRadioButton radio, String perfil, String l1, String l2, String l3) {
        JPanel card = new JPanel(new GridLayout(5, 1, 4, 4));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.GRAY),
                BorderFactory.createEmptyBorder(8, 8, 8, 8)
        ));

        radio.setFont(new Font("SansSerif", Font.BOLD, 15));
        JLabel lblPerfil = new JLabel(perfil, SwingConstants.LEFT);
        lblPerfil.setFont(new Font("SansSerif", Font.ITALIC, 12));
        lblPerfil.setForeground(new Color(40, 80, 140));

        card.add(radio);
        card.add(lblPerfil);
        card.add(new JLabel(l1));
        card.add(new JLabel(l2));
        card.add(new JLabel(l3));
        return card;
    }

    private void confirmarCriacao() {
        String nome = campoNome.getText().trim();
        if (nome.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "O nome do personagem não pode ficar em branco.",
                    "Entrada inválida", JOptionPane.WARNING_MESSAGE);
            campoNome.requestFocus();
            return;
        }

        // Polimorfismo: referência abstrata Personagem recebe subclasse concreta escolhida
        Personagem jogador;
        if (rbArqueiro.isSelected()) {
            jogador = new Arqueiro(nome);
        } else if (rbMago.isSelected()) {
            jogador = new Mago(nome);
        } else {
            jogador = new Guerreiro(nome);
        }

        this.partidaCriada = new Partida(jogador);
        dispose();
    }

    public Partida getPartidaCriada() {
        return partidaCriada;
    }
}