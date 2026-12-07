package telas;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

import modelo.Partida;
import modelo.Personagem;
import modelo.Pocao;
import modelo.RegraJogoException;

/**
 * Tela modal dedicada ao inventário (JDialog).
 * Atende diretamente à regra da Seção 4: permite visualizar os itens e
 * administrar/consumir poções tanto durante o combate quanto entre encontros.
 */
public class TelaInventario extends JDialog {

    private final Partida partida;
    private JLabel lblStatusVida;
    private DefaultListModel<String> modeloLista;

    public TelaInventario(JFrame dono, Partida partida) {
        super(dono, "Inventário do Guardião", true);
        this.partida = partida;

        setSize(440, 320);
        setLocationRelativeTo(dono);
        setLayout(new BorderLayout(10, 10));

        montarInterface();
        atualizarLista();
    }

    private void montarInterface() {
        JPanel painelTopo = new JPanel(new BorderLayout());
        painelTopo.setBorder(BorderFactory.createEmptyBorder(12, 15, 5, 15));

        lblStatusVida = new JLabel();
        lblStatusVida.setFont(new Font("SansSerif", Font.BOLD, 14));
        painelTopo.add(lblStatusVida, BorderLayout.CENTER);
        add(painelTopo, BorderLayout.NORTH);

        modeloLista = new DefaultListModel<>();
        JList<String> listaItens = new JList<>(modeloLista);
        listaItens.setFont(new Font("SansSerif", Font.PLAIN, 13));

        JScrollPane scroll = new JScrollPane(listaItens);
        scroll.setBorder(BorderFactory.createTitledBorder("Poções Disponíveis"));
        add(scroll, BorderLayout.CENTER);

        JPanel painelBotoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        JButton btnUsarPocao = new JButton("Consumir Poção (+35 HP)");
        btnUsarPocao.addActionListener(e -> consumirPocao());

        JButton btnFechar = new JButton("Fechar");
        btnFechar.addActionListener(e -> dispose());

        painelBotoes.add(btnUsarPocao);
        painelBotoes.add(btnFechar);
        add(painelBotoes, BorderLayout.SOUTH);
    }

    private void consumirPocao() {
        try {
            partida.usarPocaoNoInventario();
            atualizarLista();
            JOptionPane.showMessageDialog(this,
                    "Poção utilizada com sucesso!",
                    "Inventário", JOptionPane.INFORMATION_MESSAGE);
            // Se foi usada durante o combate, fecha para mostrar o turno do inimigo no histórico
            if (!partida.isAguardandoProximoEncontro()) {
                dispose();
            }
        } catch (RegraJogoException ex) {
            JOptionPane.showMessageDialog(this,
                    ex.getMessage(),
                    "Não foi possível usar", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void atualizarLista() {
        Personagem jogador = partida.getJogador();
        lblStatusVida.setText("Vida de " + jogador.getNome() + ": "
                + jogador.getVida() + " / " + jogador.getVidaMaxima());

        modeloLista.clear();
        List<Pocao> pocoes = partida.getInventario().getPocoes();
        if (pocoes.isEmpty()) {
            modeloLista.addElement("Nenhuma poção restante no inventário.");
        } else {
            int i = 1;
            for (Pocao p : pocoes) {
                modeloLista.addElement("Poção #" + (i++) + " - Restaura até " + p.getQuantidadeCura() + " pontos de vida");
            }
        }
    }
}