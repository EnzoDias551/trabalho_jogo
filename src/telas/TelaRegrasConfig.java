package telas;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.io.File;
import java.nio.file.Path;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

/**
 * Tela modal com abas (JTabbedPane) para configurar o diretório de salvamento
 * no Windows e consultar as fórmulas matemáticas do jogo.
 */
public class TelaRegrasConfig extends JDialog {

    private Path pastaSelecionada;
    private JTextField campoPasta;

    public TelaRegrasConfig(JFrame dono, Path pastaAtual) {
        super(dono, "Configurações e Regras", true);
        this.pastaSelecionada = pastaAtual;

        setSize(580, 420);
        setLocationRelativeTo(dono);
        setLayout(new BorderLayout(10, 10));

        JTabbedPane abas = new JTabbedPane();
        abas.addTab("Pasta de Dados", criarAbaPasta());
        abas.addTab("Fórmulas e Regras", criarAbaRegras());

        add(abas, BorderLayout.CENTER);

        JPanel rodape = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnConcluir = new JButton("Concluir");
        btnConcluir.addActionListener(e -> dispose());
        rodape.add(btnConcluir);
        add(rodape, BorderLayout.SOUTH);
    }

    private JPanel criarAbaPasta() {
        JPanel painel = new JPanel(new BorderLayout(10, 10));
        painel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel lblInfo = new JLabel("<html>Escolha a pasta local onde os arquivos <b>partida_salva.dat</b> e <b>ranking.dat</b> serão gravados (suporta espaços e acentos):</html>");
        painel.add(lblInfo, BorderLayout.NORTH);

        JPanel linhaSeletor = new JPanel(new BorderLayout(8, 8));
        campoPasta = new JTextField(pastaSelecionada.toAbsolutePath().toString());
        campoPasta.setEditable(false);

        JButton btnProcurar = new JButton("Selecionar Pasta...");
        btnProcurar.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser(pastaSelecionada.toFile());
            chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
            if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                File escolhida = chooser.getSelectedFile();
                if (escolhida != null) {
                    pastaSelecionada = escolhida.toPath();
                    campoPasta.setText(pastaSelecionada.toAbsolutePath().toString());
                }
            }
        });

        linhaSeletor.add(campoPasta, BorderLayout.CENTER);
        linhaSeletor.add(btnProcurar, BorderLayout.EAST);

        JPanel centro = new JPanel(new BorderLayout());
        centro.add(linhaSeletor, BorderLayout.NORTH);
        painel.add(centro, BorderLayout.CENTER);

        return painel;
    }

    private JPanel criarAbaRegras() {
        JPanel painel = new JPanel(new BorderLayout());
        JTextArea texto = new JTextArea();
        texto.setEditable(false);
        texto.setFont(new Font("SansSerif", Font.PLAIN, 13));
        texto.setLineWrap(true);
        texto.setWrapStyleWord(true);
        texto.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        texto.setText(
                "1. PROGRESSÃO DOS ENCONTROS\n"
                + "• Encontro 1: Goblin (Vida 45, Ataque 13, Defesa 2)\n"
                + "• Encontro 2: Orc (Vida 75, Ataque 18, Defesa 5)\n"
                + "• Encontro 3: Necromante (Vida 100, Ataque 22, Defesa 4)\n\n"
                + "2. CÁLCULO DE DANO E DEFESA\n"
                + "• Dano Base = max(1, AtaqueBruto - DefesaAlvo)\n"
                + "• Com postura defensiva ativa: Dano Final = max(1, DanoBase / 2), expirando em seguida.\n\n"
                + "3. FÓRMULA DE PONTUAÇÃO (NUNCA NEGATIVA)\n"
                + "• Derrotar inimigo: +100 * Número do Encontro\n"
                + "• Vida restante ao final: +2 * Vida Atual\n"
                + "• Bônus de Vitória: max(50, 300 - Turnos * 10)\n\n"
                + "4. CONSISTÊNCIA DE ARQUIVOS\n"
                + "• Gravação atômica via arquivo temporário (.tmp) antes de substituir o oficial (.dat)."
        );

        painel.add(new JScrollPane(texto), BorderLayout.CENTER);
        return painel;
    }

    public Path getPastaSelecionada() {
        return pastaSelecionada;
    }
}