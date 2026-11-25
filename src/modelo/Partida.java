package modelo;

import java.io.Serializable;
import java.util.Random;

public class Partida implements Serializable {
    private static final long serialVersionUID = 1L;
    private Personagem jogador;
    private Inimigo inimigoAtual;
    private Inventario inventario;
    private int encontroAtual;
    private int pontuacao;
    private String resultado;
    private boolean finalizada;
    private double inimigoAle;

    public Partida(Personagem jogador) {
        this.jogador = jogador;
        this.inventario = new Inventario();
        this.inventario.adicionarPocao(3);
        this.encontroAtual = 1;
        this.pontuacao = 0;
        this.resultado = "Em andamento";
        this.finalizada = false;
        criarInimigo();
    }

    private void criarInimigo() {
        if (encontroAtual <= 3) inimigoAtual = new Goblin();
        else if (encontroAtual == 2) inimigoAtual = new Orc();
        else if (encontroAtual == 3) inimigoAtual = new Necromante();
        else if (encontroAtual > 3) {
            finalizada = true;
            resultado = "Vitória";
            inimigoAtual = null;
        }
    }

    public void executarAcao(String acao) {
        if (finalizada || inimigoAtual == null) return;

        if ("1".equals(acao)) {
            jogador.atacar(inimigoAtual);
            System.out.println("Você realizou um ataque comum.");
        } else if ("2".equals(acao)) {
            jogador.usarHabilidade(inimigoAtual);
        } else if ("3".equals(acao)) {
            jogador.defender();
            System.out.println("Você se preparou para reduzir o próximo dano recebido.");
        } else if ("4".equals(acao)) {
            if (!inventario.usarPocao(jogador)) {
                System.out.println("Você não possui poções.");
                return;
            }
        } else {
            System.out.println("Opção inválida.");
            return;
        }

        if (!inimigoAtual.estaVivo()) {
            pontuacao += 100 * encontroAtual;
            System.out.println("Você derrotou " + inimigoAtual.getNome() + "!");
            encontroAtual++;
            criarInimigo();
            if (finalizada) System.out.println("Você venceu todos os inimigos!");
            return;
        }

        inimigoAtual.decidirAcao(jogador);
        if (!jogador.estaVivo()) {
            finalizada = true;
            resultado = "Derrota";
            System.out.println("Você foi derrotado.");
        }
    }

    public Personagem getJogador() { return jogador; }
    public Inimigo getInimigoAtual() { return inimigoAtual; }
    public Inventario getInventario() { return inventario; }
    public int getEncontroAtual() { return encontroAtual; }
    public int getPontuacao() { return pontuacao; }
    public String getResultado() { return resultado; }
    public boolean isFinalizada() { return finalizada; }
    public double getInimigoAle() { return (Math.random()*3);}

    public void finalizarPorDesistencia() {
        finalizada = true;
        resultado = "Desistência";
    }
}
