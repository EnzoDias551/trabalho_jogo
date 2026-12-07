package modelo;

/**
 * Exceção própria de domínio para representar operações inválidas ou
 * violações das regras do jogo (ex.: usar habilidade sem recurso, consumir
 * poção com estoque vazio ou agir após o encerramento da partida).
 */
public class RegraJogoException extends Exception {
    private static final long serialVersionUID = 1L;

    public RegraJogoException(String mensagem) {
        super(mensagem);
    }
}