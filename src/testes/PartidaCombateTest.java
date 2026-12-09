package testes;



import static org.junit.jupiter.api.Assertions.*;



import java.util.Random;

import org.junit.jupiter.api.Test;



import modelo.Arqueiro;

import modelo.Goblin;

import modelo.Guerreiro;

import modelo.Mago;

import modelo.Orc;

import modelo.Partida;

import modelo.Personagem;

import modelo.RegraJogoException;



/**

 * Testes automatizados das regras de domínio, combate, polimorfismo e limites.

 * Cobre os cenários positivos e negativos da matriz sem interação com Swing.

 */

public class PartidaCombateTest {



    // Random determinístico que sempre retorna 50 (faz Goblin/Orc sempre atacarem)

    private Random randomSempreAtaca() {

        return new Random() {

            private static final long serialVersionUID = 1L;

            @Override

            public int nextInt(int bound) {

                return 50;

            }

        };

    }



    // CASO 1 (Positivo): Construção válida inicializa atributos e inventário corretamente.

    @Test

    public void caso01_construcaoValidaInicializaAtributosEInventario() {

        Personagem guerreiro = new Guerreiro("Arthur");

        Partida partida = new Partida(guerreiro);



        assertEquals("Arthur", partida.getJogador().getNome());

        assertEquals("Guerreiro", partida.getJogador().getClasse());

        assertEquals(120, partida.getJogador().getVida());

        assertEquals(120, partida.getJogador().getVidaMaxima());

        assertEquals(30, partida.getJogador().getRecurso());

        assertEquals(3, partida.getInventario().getQuantidadePocoes());

        assertEquals(1, partida.getEncontroAtual());

        assertEquals(1, partida.getTurnoAtual());

        assertFalse(partida.isFinalizada());

        assertNotNull(partida.getInimigoAtual());

        assertEquals("Goblin", partida.getInimigoAtual().getNome());

    }



    // CASO 2 (Positivo): Ataque calcula o dano e atualiza a vida conforme a regra.

    @Test

    public void caso02_ataqueCalculaDanoEAtualizaVidaConformeRegra() throws RegraJogoException {

        // Guerreiro: ataque 18 | Goblin: vida 45, defesa 2 -> dano esperado = 18 - 2 = 16

        Personagem guerreiro = new Guerreiro("Arthur");

        Partida partida = new Partida(guerreiro);

        partida.getInimigoAtual().setRandom(randomSempreAtaca());



        partida.executarAcao("ATACAR");



        // Goblin deve ficar com 45 - 16 = 29 de vida

        assertEquals(29, partida.getInimigoAtual().getVida());

        // Goblin revida com ataque 13 contra defesa 7 do Guerreiro -> dano = 13 - 7 = 6

        assertEquals(114, guerreiro.getVida());

        assertEquals(2, partida.getTurnoAtual());

    }



    // CASO 3 (Positivo): Defesa reduz o próximo dano e depois expira.

    @Test

    public void caso03_defesaReduzProximoDanoEDepoisExpira() {

        Personagem arqueiro = new Arqueiro("Robin"); // Vida 90, Defesa 4

        arqueiro.defender();

        assertTrue(arqueiro.isDefendendo());



        // Ataque bruto de 24: base = 24 - 4 = 20; defendendo = 20 / 2 = 10

        int primeiroDano = arqueiro.receberDano(24);

        assertEquals(10, primeiroDano);

        assertEquals(80, arqueiro.getVida());

        assertFalse(arqueiro.isDefendendo(), "A defesa deve expirar após absorver o dano.");



        // Segundo ataque bruto de 24 sem defesa ativa: dano integral = 24 - 4 = 20

        int segundoDano = arqueiro.receberDano(24);

        assertEquals(20, segundoDano);

        assertEquals(60, arqueiro.getVida());

    }



    // CASO 4 (Positivo): Habilidade via referência abstrata aplica comportamento da subclasse e consome recurso.

    @Test

    public void caso04_habilidadePolimorficaAplicaComportamentoEConsomeRecurso() throws RegraJogoException {

        // Referência do tipo abstrato Personagem apontando para Mago

        Personagem mago = new Mago("Merlin"); // Ataque 27, Mana 50

        Personagem alvo = new Orc(); // Vida 75, Defesa 5



        // Bola de Fogo: dano bruto = 27*2 + 12 = 66; contra defesa 5 -> 61 de dano; custo 15 de mana

        mago.usarHabilidade(alvo);



        assertEquals(35, mago.getRecurso(), "Deve descontar 15 de mana.");

        assertEquals(14, alvo.getVida(), "Orc deve receber 61 de dano (75 - 61 = 14).");

    }



    // CASO 6 (Negativo): Construtor rejeita atributo obrigatório inválido.

    @Test

    public void caso06_construtorRejeitaAtributoInvalido() {

        assertThrows(IllegalArgumentException.class, () -> new Guerreiro("   "),

                "Não deve aceitar nome em branco.");

        assertThrows(IllegalArgumentException.class, () -> new Mago(null),

                "Não deve aceitar nome nulo.");

        assertThrows(IllegalArgumentException.class, () -> new Partida(null),

                "Partida não deve aceitar jogador nulo.");

    }



    // CASO 7 (Negativo): Habilidade sem recurso é recusada sem mudar o estado nem consumir turno.

    @Test

    public void caso07_habilidadeSemRecursoRecusadaSemMudarEstadoNemTurno() throws RegraJogoException {

        Personagem guerreiro = new Guerreiro("Arthur"); // Energia inicial: 30 (custo Golpe Poderoso: 10)

        Partida partida = new Partida(guerreiro);

        partida.getInimigoAtual().setRandom(randomSempreAtaca());



        // Gasta os 30 de energia em 3 habilidades (cada uma causa 18*2+8 - 2 = 42, mas vamos testar direto no personagem)

        Personagem alvo = new Orc(); // Vida 75, Defesa 5

        guerreiro.usarHabilidade(alvo); // 30 -> 20

        guerreiro.usarHabilidade(alvo); // 20 -> 10

        assertEquals(10, guerreiro.getRecurso());



        // Monta partida com Guerreiro já com 0 de recurso

        guerreiro.gastarRecurso(10); // 10 -> 0

        Partida partidaSemRecurso = new Partida(guerreiro);

        int vidaInimigoAntes = partidaSemRecurso.getInimigoAtual().getVida();

        int turnoAntes = partidaSemRecurso.getTurnoAtual();



        assertThrows(RegraJogoException.class, () -> partidaSemRecurso.executarAcao("HABILIDADE"));



        assertEquals(0, guerreiro.getRecurso());

        assertEquals(vidaInimigoAntes, partidaSemRecurso.getInimigoAtual().getVida());

        assertEquals(turnoAntes, partidaSemRecurso.getTurnoAtual(), "Turno não deve avançar em ação inválida.");

    }



    // CASO 8 (Negativo): Uso de poção com estoque vazio é recusado sem efeitos.

    @Test

    public void caso08_usoPocaoComEstoqueVazioRecusadoSemEfeitos() throws RegraJogoException {

        Personagem guerreiro = new Guerreiro("Arthur");

        guerreiro.receberDano(50); // Reduz vida para poder usar as 3 poções iniciais

        Partida partida = new Partida(guerreiro);

        partida.getInimigoAtual().setRandom(randomSempreAtaca());



        // Consome as 3 poções iniciais

        partida.executarAcao("POCAO");

        guerreiro.receberDano(40);

        partida.executarAcao("POCAO");

        guerreiro.receberDano(40);

        partida.executarAcao("POCAO");

        assertEquals(0, partida.getInventario().getQuantidadePocoes());



        int vidaAntes = guerreiro.getVida();

        int turnoAntes = partida.getTurnoAtual();



        // Tenta usar a 4ª poção com estoque vazio

        assertThrows(RegraJogoException.class, () -> partida.executarAcao("POCAO"));



        assertEquals(vidaAntes, guerreiro.getVida());

        assertEquals(turnoAntes, partida.getTurnoAtual());

    }



    // CASO 10 (Negativo): Ação após vitória ou derrota é bloqueada e mantém o estado final.

    @Test

    public void caso10_acaoAposDerrotaOuVitoriaBloqueada() throws RegraJogoException {

        Personagem mago = new Mago("Merlin"); // Vida 75, Defesa 2

        mago.receberDano(70); // Deixa com 5 de vida

        Partida partida = new Partida(mago);

        partida.getInimigoAtual().setRandom(randomSempreAtaca());



        // Mago defende, mas Goblin causa (13 - 2) / 2 = 5 de dano e derrota o Mago

        partida.executarAcao("DEFENDER");



        assertTrue(partida.isFinalizada());

        assertEquals("Derrota", partida.getResultado());

        int pontuacaoFinal = partida.getPontuacao();



        // Qualquer nova ação deve ser recusada sem alterar o estado final

        assertThrows(RegraJogoException.class, () -> partida.executarAcao("ATACAR"));

        assertEquals("Derrota", partida.getResultado());

        assertEquals(pontuacaoFinal, partida.getPontuacao());

    }



    // CASO EXTRA (Limite): Cura não ultrapassa vida máxima e transição entre encontros funciona.

    @Test

    public void casoExtra_curaNaoUltrapassaMaximoETransicaoDeEncontro() throws RegraJogoException {

        Personagem guerreiro = new Guerreiro("Arthur"); // Vida 120, Ataque 18

        guerreiro.receberDano(17); // Fica com 110 de vida (120 - (17-7))

        Partida partida = new Partida(guerreiro);

        partida.getInimigoAtual().setRandom(randomSempreAtaca());



        // Derrota o Goblin (45 de vida) usando 2 Golpes Poderosos (cada um causa 42 de dano)

        partida.executarAcao("HABILIDADE");

        partida.executarAcao("HABILIDADE");



        assertTrue(partida.isAguardandoProximoEncontro(), "Deve pausar entre encontros.");

        // Usa poção (+35) no intervalo tendo 98+ de vida -> deve travar em 120 (vidaMaxima)

        partida.usarPocaoNoInventario();

        assertEquals(120, guerreiro.getVida(), "Cura não pode ultrapassar vidaMaxima.");



        // Avança para o 2º encontro (Orc)

        partida.avancarProximoEncontro();

        assertEquals(2, partida.getEncontroAtual());

        assertEquals("Orc", partida.getInimigoAtual().getNome());

    }

}