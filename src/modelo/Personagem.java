package modelo;

import java.io.Serializable;

/**
 * Classe abstrata base para personagens (heróis e inimigos).
 * Centraliza atributos comuns, validações de construtor e cálculos de dano,
 * defesa, cura e consumo de recurso sem depender de interface gráfica.
 */
public abstract class Personagem implements Serializable {
    private static final long serialVersionUID = 1L;

    protected String nome;
    protected int vida;
    protected int vidaMaxima;
    protected int ataque;
    protected int defesa;
    protected int recurso;
    protected int recursoMaximo;
    protected boolean defendendo;

    /**
     * Construtor que valida os dados obrigatórios para impedir estados inválidos.
     */
    public Personagem(String nome, int vida, int ataque, int defesa, int recursoMaximo) {
        if (nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException("Nome inválido.");
        }
        if (vida <= 0) {
            throw new IllegalArgumentException("Vida máxima deve ser maior que zero.");
        }
        if (ataque < 0 || defesa < 0 || recursoMaximo < 0) {
            throw new IllegalArgumentException("Atributos não podem ser negativos.");
        }

        this.nome = nome.trim();
        this.vidaMaxima = vida;
        this.vida = vida;
        this.ataque = ataque;
        this.defesa = defesa;
        this.recursoMaximo = recursoMaximo;
        this.recurso = recursoMaximo;
        this.defendendo = false;
    }

    /**
     * Operação abstrata implementada por cada classe concreta, retornando
     * a descrição da ação realizada para o histórico da partida.
     */
    public abstract String usarHabilidade(Personagem alvo) throws RegraJogoException;

    /**
     * Retorna o nome da classe ou tipo do personagem.
     */
    public abstract String getClasse();

    /**
     * Calcula e aplica o dano recebido:
     * 1) Subtrai a defesa base (mínimo de 1);
     * 2) Se estiver defendendo, reduz pela metade (mínimo de 1) e encerra a defesa;
     * 3) Mantém a vida no mínimo em 0.
     * Retorna o dano efetivamente aplicado.
     */
    public int receberDano(int dano) {
        int danoBase = Math.max(1, dano - defesa);
        int danoFinal = danoBase;
        if (defendendo) {
            danoFinal = Math.max(1, danoBase / 2);
            defendendo = false; // A defesa expira após absorver o próximo dano
        }
        vida = Math.max(0, vida - danoFinal);
        return danoFinal;
    }

    /**
     * Executa ataque básico contra o alvo e retorna o dano aplicado.
     */
    public int atacar(Personagem alvo) {
        return alvo.receberDano(ataque);
    }

    /**
     * Ativa a postura defensiva para o próximo dano recebido.
     */
    public void defender() {
        this.defendendo = true;
    }

    public boolean estaVivo() {
        return vida > 0;
    }

    /**
     * Restaura vida sem ultrapassar vidaMaxima e retorna quanto foi curado.
     */
    public int restaurarVida(int quantidade) {
        if (quantidade < 0) {
            return 0;
        }
        int antes = vida;
        vida = Math.min(vidaMaxima, vida + quantidade);
        return vida - antes;
    }

    /**
     * Consome recurso se houver saldo suficiente; não altera o saldo em caso de falha.
     */
    public boolean gastarRecurso(int quantidade) {
        if (quantidade < 0 || recurso < quantidade) {
            return false;
        }
        recurso -= quantidade;
        return true;
    }

    /**
     * Recupera recurso sem ultrapassar recursoMaximo.
     */
    public void recuperarRecurso(int quantidade) {
        if (quantidade > 0) {
            recurso = Math.min(recursoMaximo, recurso + quantidade);
        }
    }

    public String getNome() { return nome; }
    public int getVida() { return vida; }
    public int getVidaMaxima() { return vidaMaxima; }
    public int getAtaque() { return ataque; }
    public int getDefesa() { return defesa; }
    public int getRecurso() { return recurso; }
    public int getRecursoMaximo() { return recursoMaximo; }
    public boolean isDefendendo() { return defendendo; }

    @Override
    public String toString() {
        return nome + " (" + getClasse() + ") - Vida: " + vida + "/" + vidaMaxima
                + " | Recurso: " + recurso + "/" + recursoMaximo;
    }
}