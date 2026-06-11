# Elemental Duels

## Descrição

**Elemental Duels** é um jogo de cartas desenvolvido em **JavaFX** no âmbito da unidade curricular de **Programação Orientada a Objetos**.

O jogo coloca um jogador humano contra um adversário controlado por inteligência artificial. Durante a partida, os jogadores utilizam cartas de unidade e cartas de feitiço para atacar, defender e tentar reduzir os pontos de vida do adversário a zero.

## Funcionalidades principais

- Menu inicial com opção para criar um novo jogo;
- Sistema de turnos entre jogador humano e inteligência artificial;
- Gestão de Mana;
- Compra de cartas a partir de um baralho;
- Cartas de unidade e cartas de feitiço;
- Sistema de combate entre unidades;
- Ataque direto ao adversário quando não existem unidades inimigas em campo;
- Registo de combate;
- Temporizador de turno;
- Menu de pausa;
- Página de fim de jogo com vitória ou derrota;
- Reprodução de efeitos sonoros;
- Testes unitários com JUnit.

## Requisitos

Para executar o projeto é necessário ter instalado:

- **Java JDK 17** ou superior;
- **JavaFX SDK**;
- Um IDE compatível com Java, por exemplo:
  - IntelliJ IDEA;
  - NetBeans.

Caso o projeto seja executado através do terminal, é necessário definir corretamente o caminho para a biblioteca do JavaFX.

## Classe principal

A classe principal para iniciar a aplicação é:

```text
com.example.projectopoopm05202300903.Launcher
```

Esta classe executa a aplicação JavaFX através da classe `ElementalDuelsApp`.

## Instruções de execução no IntelliJ IDEA

1. Abrir o projeto no IntelliJ IDEA.
2. Garantir que o JDK configurado é o **JDK 17** ou superior.
3. Adicionar o JavaFX SDK ao projeto:
   - Aceder a `File > Project Structure > Libraries`;
   - Adicionar a pasta `lib` do JavaFX SDK.
4. Criar uma configuração de execução:
   - Aceder a `Run > Edit Configurations`;
   - Criar uma nova configuração do tipo `Application`;
   - Definir a classe principal como:

```text
com.example.projectopoopm05202300903.Launcher
```

5. Executar o projeto através do botão `Run`.

## Instruções para executar os testes unitários

Os testes unitários foram desenvolvidos com **JUnit**.

Para executar os testes:

1. Abrir o projeto no IDE;
2. Garantir que a biblioteca JUnit está configurada;
3. Aceder à pasta dos testes;
4. Executar as classes terminadas em `Test`, por exemplo:
   - `DeckTest`;
   - `HandTest`;
   - `BoardTest`;
   - `HumanPlayerTest`;
   - `AiPlayerTest`;
   - `UnitCardTest`;
   - `SpellCardTest`;
   - `GameEngineTest`.

## Controlos principais

Durante o jogo, o utilizador pode:

- Clicar em cartas da mão para as jogar;
- Selecionar unidades no tabuleiro para atacar;
- Terminar o turno através do botão correspondente;
- Usar o menu de pausa para continuar, reiniciar ou sair;
- Usar `F11` para alternar o modo de ecrã inteiro;
- Usar `ESC` para sair do modo de ecrã inteiro.

## Autores

- Ricardo Simões - 202300903
- Thiago Santos - 202300908

## Unidade curricular

Programação Orientada a Objetos  
2.º Semestre 2025/2026
