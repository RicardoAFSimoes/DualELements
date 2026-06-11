package com.example.projectopoopm05202300903.models.player;

import com.example.projectopoopm05202300903.models.card.UnitCard;
import com.example.projectopoopm05202300903.models.exceptions.EmptyDeckException;
import com.example.projectopoopm05202300903.models.exceptions.InsufficientManaException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Classe de testes unitários para a classe Player e suas subclasses.
 * Estes testes verificam comportamentos comuns dos jogadores,
 * como início de turno, gestão de Mana, utilização de cartas,
 * perda e recuperação de vida, morte e identificação do tipo de jogador.
 */
class PlayerTest {

    private HumanPlayer player;

    /**
     * Prepara um jogador humano antes de cada teste.
     * Também adiciona cartas ao baralho para permitir testar a compra
     * de cartas durante o início do turno.
     */
    @BeforeEach
    void setUp() {
        player = new HumanPlayer("Jogador");
        for (int i = 0; i < 20; i++)
            player.getDeck().addCard(new UnitCard("C" + i, 1, "", 1, 1));
    }

    /**
     * Verifica se o método startTurn compra uma carta
     * e a adiciona à mão do jogador.
     *
     * @throws EmptyDeckException caso o baralho esteja vazio
     */
    @Test
    void startTurn_drawsCardIntoHand() throws EmptyDeckException {
        int handBefore = player.getHand().getCards().size();
        player.startTurn();
        assertEquals(handBefore + 1, player.getHand().getCards().size());
    }

    /**
     * Verifica se o método startTurn aumenta a Mana do jogador em uma unidade.
     *
     * @throws EmptyDeckException caso o baralho esteja vazio
     */
    @Test
    void startTurn_increasesManaByOne() throws EmptyDeckException {
        player.startTurn();
        assertEquals(1, player.getCurrentMana());
    }

    /**
     * Verifica se a Mana máxima do jogador fica limitada a 10,
     * mesmo após vários turnos.
     *
     * @throws EmptyDeckException caso o baralho esteja vazio
     */
    @Test
    void startTurn_manaCapAt10() throws EmptyDeckException {
        for (int i = 0; i < 15; i++) player.startTurn();
        assertEquals(10, player.getMaxMana());
        assertEquals(10, player.getCurrentMana());
    }

    /**
     * Verifica se iniciar o turno com o baralho vazio
     * lança a exceção EmptyDeckException.
     */
    @Test
    void startTurn_onEmptyDeck_throwsException() {
        HumanPlayer empty = new HumanPlayer("Empty");
        assertThrows(EmptyDeckException.class, empty::startTurn);
    }

    /**
     * Verifica se jogar uma carta consome a Mana correspondente
     * ao custo da carta.
     *
     * @throws EmptyDeckException caso o baralho esteja vazio
     * @throws InsufficientManaException caso não exista Mana suficiente
     */
    @Test
    void playCard_spendsMana() throws EmptyDeckException, InsufficientManaException {
        player.startTurn(); // 1 mana
        UnitCard card = new UnitCard("X", 1, "", 1, 1);
        player.getHand().addCard(card);
        player.playCard(card);
        assertEquals(0, player.getCurrentMana());
    }

    /**
     * Verifica se jogar uma carta remove essa carta da mão do jogador.
     *
     * @throws EmptyDeckException caso o baralho esteja vazio
     * @throws InsufficientManaException caso não exista Mana suficiente
     */
    @Test
    void playCard_removesCardFromHand() throws EmptyDeckException, InsufficientManaException {
        player.startTurn();
        UnitCard card = new UnitCard("X", 1, "", 1, 1);
        player.getHand().addCard(card);
        player.playCard(card);
        assertFalse(player.getHand().getCards().contains(card));
    }

    /**
     * Verifica se tentar jogar uma carta sem Mana suficiente
     * lança a exceção InsufficientManaException.
     *
     * @throws EmptyDeckException caso o baralho esteja vazio
     */
    @Test
    void playCard_withInsufficientMana_throwsException() throws EmptyDeckException {
        player.startTurn(); // 1 mana
        UnitCard expensive = new UnitCard("Expensive", 5, "", 1, 1);
        player.getHand().addCard(expensive);
        assertThrows(InsufficientManaException.class, () -> player.playCard(expensive));
    }

    /**
     * Verifica se receber dano reduz os pontos de vida do jogador.
     */
    @Test
    void receiveDamage_reducesHp() {
        player.receiveDamage(5);
        assertEquals(15, player.getCurrentHp());
    }

    /**
     * Verifica se os pontos de vida do jogador nunca ficam abaixo de zero.
     */
    @Test
    void receiveDamage_cannotGoBelowZero() {
        player.receiveDamage(100);
        assertEquals(0, player.getCurrentHp());
    }

    /**
     * Verifica se receber cura aumenta os pontos de vida do jogador.
     */
    @Test
    void receiveHealing_increasesHp() {
        player.receiveDamage(10);
        player.receiveHealing(5);
        assertEquals(15, player.getCurrentHp());
    }

    /**
     * Verifica se a cura não permite ultrapassar os pontos de vida máximos.
     */
    @Test
    void receiveHealing_cannotExceedMaxHp() {
        player.receiveHealing(100);
        assertEquals(player.getMaxHp(), player.getCurrentHp());
    }

    /**
     * Verifica se o jogador é considerado morto quando os pontos de vida
     * chegam a zero.
     */
    @Test
    void isDead_whenHpIsZero() {
        player.receiveDamage(player.getMaxHp());
        assertTrue(player.isDead());
    }

    /**
     * Verifica se o jogador não está morto no início.
     */
    @Test
    void isDead_false_initially() {
        assertFalse(player.isDead());
    }

    /**
     * Verifica se o dano de contra-ataque do jogador é zero.
     * Isto significa que, quando o jogador é atacado diretamente,
     * não causa dano de resposta à unidade atacante.
     */
    @Test
    void getCounterAttackDamage_returnsZero() {
        assertEquals(0, player.getCounterAttackDamage());
    }

    /**
     * Verifica se um HumanPlayer devolve o tipo PLAYER.
     */
    @Test
    void getPlayerType_humanPlayer_returnsPlayer() {
        assertEquals(com.example.projectopoopm05202300903.models.enums.PlayerType.PLAYER,
                player.getPlayerType());
    }

    /**
     * Verifica se um AiPlayer devolve o tipo AI.
     */
    @Test
    void getPlayerType_aiPlayer_returnsAi() {
        AiPlayer ai = new AiPlayer("PC");
        assertEquals(com.example.projectopoopm05202300903.models.enums.PlayerType.AI,
                ai.getPlayerType());
    }
}