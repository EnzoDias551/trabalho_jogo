Guardiões da Relíquia
---
Projeto desenvolvido em Java com interface gráfica em Java Swing, aplicando conceitos de Programação Orientada a Objetos (POO), tratamento de exceções de domínio, persistência local em arquivos e testes automatizados com JUnit 5.
---
1. Visão Geral e Arquitetura
O sistema é um jogo tático de combate por turnos onde o jogador cria um Guardião e enfrenta uma sequência de 3 encontros para recuperar a Relíquia.
A arquitetura foi dividida em três camadas desacopladas:
`modelo`: Contém exclusivamente as regras de negócio, entidades, validações, cálculos de combate, pontuação, ranking e a exceção própria `RegraJogoException`. Não possui dependências de interface gráfica (`javax.swing`), permitindo testes automatizados isolados.
`persistencia`: Gerencia a gravação e leitura em disco dos arquivos binários (`partida.dat` e `ranking.dat`) utilizando `java.nio.file.Path` e `Files`.
`telas`: Implementa a interface gráfica em Java Swing (`JFrame` e `JDialog` modais), operando de forma síncrona orientada a eventos (sem threads, timers ou laços de espera).
---
2. Classes e Personagens
Classes de Herói (`Personagem`)
Classe	Vida Máx.	Ataque	Defesa	Recurso Máx.	Habilidade Especial	Custo
Guerreiro	120	18	7	30 (Energia)	Golpe Poderoso ($\text{Ataque} \times 2 + 8$)	10
Arqueiro	90	23	4	40 (Energia)	Flecha Precisa ($\text{Ataque} \times 2$)	12
Mago	75	27	2	50 (Mana)	Bola de Fogo ($\text{Ataque} \times 2 + 12$)	15
Inimigos (`Inimigo`) e Progressão
Encontro 1 — Goblin (Vida: 45 | Ataque: 13 | Defesa: 2): Comportamento agressivo (90% ataque direto / 10% defesa).
Encontro 2 — Orc (Vida: 75 | Ataque: 18 | Defesa: 5): Força bruta; aumenta a chance de defesa de 15% para 40% quando está com $\le 50%$ de vida.
Encontro 3 — Necromante (Vida: 100 | Ataque: 22 | Defesa: 4): Alterna entre barreira defensiva (25%), Toque Sombrio com dano extra $\text{Ataque} + 5$ (40%) e ataque comum (35%).
---
3. Regras e Fórmulas Documentadas
Cálculo de Dano e Defesa
Dano Base:
$$\text{DanoBase} = \max(1,\ \text{AtaqueBruto} - \text{DefesaAlvo})$$
Postura Defensiva: Quando o personagem escolhe Defender, o próximo dano recebido é reduzido pela metade:
$$\text{DanoFinal} = \max\left(1,\ \left\lfloor \frac{\text{DanoBase}}{2} \right\rfloor\right)$$
(A postura defensiva expira imediatamente após absorver esse ataque).
Cura e Inventário
O jogador inicia a jornada com 3 Poções de Cura (cada poção restaura até 35 pontos de vida).
A vida após a cura nunca ultrapassa a vida máxima:
$$\text{VidaAtual} = \min(\text{VidaMaxima},\ \text{VidaAtual} + 35)$$
Ao vencer o 1º ou 2º encontro, o jogo entra em intervalo para que o jogador possa administrar seu inventário antes de avançar para o próximo inimigo.
Pontuação Final (Sempre $\ge 0$)
Por inimigo derrotado: $+100 \times \text{NúmeroDoEncontro}$ ($100 + 200 + 300 = 600\text{ pts}$ ao vencer os três).
Bônus de vida restante: $+2 \times \text{VidaAtual}$.
Bônus de eficiência (apenas em caso de Vitória):
$$\text{BônusVitória} = \max(50,\ 300 - \text{Turnos} \times 10)$$
Pontuação Total:
$$\text{Pontuação} = \max(0,\ \text{PontosEncontros} + \text{BônusVida} + \text{BônusVitória})$$
Critérios de Ordenação e Desempate do Ranking
Maior pontuação (ordem decrescente).
Resultado: partidas encerradas com `"Vitória"` têm prioridade sobre `"Derrota"` ou `"Desistência"`.
Ordem alfabética crescente do nome do Guardião.
---
4. Persistência de Dados e Segurança
Pasta Configurável: Por padrão, os dados são salvos em `%USERPROFILE%\GuardioesDaReliquia`, podendo ser alterados na tela Pasta de Dados e Regras (`JFileChooser`). O uso da API `java.nio.file.Path` garante compatibilidade com caminhos do Windows contendo espaços e acentos.
Cabeçalho de Versão: Os arquivos `partida.dat` e `ranking.dat` gravam uma assinatura de versão (`GUARDIOES_PARTIDA_V1` / `GUARDIOES_RANKING_V1`) validada na leitura.
Gravação Atômica: Os dados são escritos primeiramente em um arquivo temporário (`.tmp`) e, somente após o sucesso completo da gravação, movidos para o arquivo oficial (`.dat`) via `Files.move(..., StandardCopyOption.REPLACE_EXISTING)`.
Proteção na Leitura: Caso um arquivo esteja corrompido ou incompatível, uma `IOException` é tratada e a partida ativa em memória permanece intacta.
---
5. Estrutura de Pastas do Projeto
```text
GuardioesDaReliquia/
├── src/
│   ├── modelo/          # Regras de negócio, entidades, ranking e RegraJogoException
│   ├── persistencia/    # PersistenciaPartida e PersistenciaRanking
│   └── telas/           # Interfaces gráficas Java Swing (TelaInicial é a classe principal)
├── test/
│   └── testes/          # Suíte de testes automatizados JUnit 5
├── doc/                 # Documentação Javadoc gerada (index.html)
├── diagrama_classes.png # Diagrama de classes UML
├── GuardioesDaReliquia.jar
└── README.md
```
---
6. Como Compilar, Testar e Executar
Requisitos
Java Development Kit (JDK) 17 ou superior.
JUnit 5 (Jupiter) para execução dos testes automatizados.
Executar via `.jar` (Linha de Comando)
```bash
java -jar GuardioesDaReliquia.jar
```
Compilar e Executar Manualmente (Terminal)
```bash
# Compilar as classes principais
javac -encoding UTF-8 -d bin src/modelo/*.java src/persistencia/*.java src/telas/*.java

# Executar a aplicação
java -cp bin telas.TelaInicial
```
Gerar o `.jar` Executável
```bash
jar cfe GuardioesDaReliquia.jar telas.TelaInicial -C bin .
```
Gerar a Documentação Javadoc (`doc/index.html`)
```bash
javadoc -encoding UTF-8 -charset UTF-8 -docencoding UTF-8 -d doc -sourcepath src modelo persistencia telas
```
(No Eclipse: menu Project > Generate Javadoc..., selecionar os pacotes `modelo`, `persistencia` e `telas` e apontar o destino para a pasta `doc`).
