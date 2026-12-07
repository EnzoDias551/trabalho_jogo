package telas;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.io.IOException;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;

import modelo.Ranking;
import modelo.RegistroRanking;
import persistencia.PersistenciaRanking;

/**
 * Tela modal de ranking em Swing com JTable não editável e explicação do desempate.
 */
public class TelaRanking extends JDialog {

    private final PersistenciaRanking persistencia;
    private DefaultTableModel modeloTabela;

    public TelaRanking(JFrame dono, PersistenciaRanking persistencia) {
        super(dono, "Guardiões da Relíquia - Ranking", true);
        this.persistencia = persistencia;

        setSize(640, 400);
        setLocationRelativeTo(dono);
        setLayout(new BorderLayout(10, 10));

        montarInterface();
        carregarRanking();
    }

    private void montarInterface() {
        JLabel lblTitulo = new JLabel("RANKING DOS GUARDIÕES", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 18));
        lblTitulo.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));
        add(lblTitulo, BorderLayout.NORTH);

        String[] colunas = {"Posição", "Nome", "Classe", "Pontuação", "Resultado"};
        modeloTabela = new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable tabela = new JTable(modeloTabela);
        tabela.setRowHeight(24);
        tabela.getTableHeader().setReorderingAllowed(false);

        JScrollPane scroll = new JScrollPane(tabela);
        scroll.setBorder(BorderFactory.createEmptyBorder(5, 15, 5, 15));
        add(scroll, BorderLayout.CENTER);

        JPanel painelSul = new JPanel(new BorderLayout());
        JLabel lblDesempate = new JLabel(
                "Desempate: 1º Maior Pontuação | 2º Vitória antes de outros resultados | 3º Ordem alfabética",
                SwingConstants.CENTER
        );
        lblDesempate.setFont(new Font("SansSerif", Font.ITALIC, 11));

        JPanel painelBotoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 8));
        JButton btnAtualizar = new JButton("Atualizar");
        btnAtualizar.addActionListener(e -> carregarRanking());

        JButton btnFechar = new JButton("Fechar");
        btnFechar.addActionListener(e -> dispose());

        painelBotoes.add(btnAtualizar);
        painelBotoes.add(btnFechar);

        painelSul.add(lblDesempate, BorderLayout.NORTH);
        painelSul.add(painelBotoes, BorderLayout.SOUTH);
        add(painelSul, BorderLayout.SOUTH);
    }

    private void carregarRanking() {
        modeloTabela.setRowCount(0);
        try {
            Ranking ranking = persistencia.carregar();
            List<RegistroRanking> registros = ranking.consultar();

            if (registros.isEmpty()) {
                modeloTabela.addRow(new Object[]{"-", "Nenhuma partida registrada ainda", "-", "-", "-"});
                return;
            }

            int pos = 1;
            for (RegistroRanking r : registros) {
                modeloTabela.addRow(new Object[]{
                        pos++ + "º",
                        r.getNome(),
                        r.getClasse(),
                        r.getPontuacao(),
                        r.getResultado()
                });
            }
        } catch (IOException | ClassNotFoundException ex) {
            JOptionPane.showMessageDialog(this,
                    "Erro ao ler o arquivo de ranking:\n" + ex.getMessage(),
                    "Erro de leitura", JOptionPane.ERROR_MESSAGE);
        }
    }
}