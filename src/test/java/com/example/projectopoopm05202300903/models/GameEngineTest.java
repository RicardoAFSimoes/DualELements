package com.example.projectopoopm05202300903.models;

import com.example.projectopoopm05202300903.models.card.SpellCard;
import com.example.projectopoopm05202300903.models.card.UnitCard;
import com.example.projectopoopm05202300903.models.enums.PlayerType;
import com.example.projectopoopm05202300903.models.enums.SpellType;
import com.example.projectopoopm05202300903.models.exceptions.EmptyDeckException;
import com.example.projectopoopm05202300903.models.exceptions.InsufficientManaException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Classe de testes unitários para a classe GameEngine.
 * Estes testes verificam o comportamento principal do motor do jogo,
 * incluindo a inicialização da partida, utilização de cartas,
 * sistema de combate, condições de fim de jogo e mudança de turno.
 */
class GameEngineTest {

    private GameEngine engine;

    /**
     * Prepara uma nova partida antes de cada teste.
     * O jogo é iniciado para garantir que os jogadores, baralhos,
     * mãos e estado inicial ficam configurados corretamente.
     *
     * @throws EmptyDeckException caso ocorra algum problema ao comprar cartas iniciais
     */
    @BeforeEach
    void setUp() throws EmptyDeckException {
        engine = new GameEngine("Jogador", msg -> {});
        engine.startGame();
    }

    // ── Initialisation ────────────────────────────────────────────────────────

    /**
     * Verifica se o jogador humano começa com quatro cartas na mão.
     * São distribuídas três cartas inicialmente e depois é comprada
     * mais uma carta ao iniciar o primeiro turno.
     */
    @Test
    void startGame_humanHasFourCardsInHand() {
        // 3 dealt + 1 drawn by startTurn
        assertEquals(4, engine.getHumanPlayer().getHand().getCards().size());
    }

    /**
     * Verifica se a inteligência artificial começa com três cartas na mão.
     */
    @Test
    void startGame_aiHasThreeCardsInHand() {
        assertEquals(3, engine.getAiPlayer().getHand().getCards().size());
    }

    /**
     * Verifica se o jogador humano começa a partida com uma unidade de Mana.
     */
    @Test
    void startGame_humanHasOneMana() {
        assertEquals(1, engine.getHumanPlayer().getCurrentMana());
    }

    /**
     * Verifica se o jogo não começa terminado
     * e se ainda não existe vencedor definido.
     */
    @Test
    void startGame_gameNotOver() {
        assertFalse(engine.isGameOver());
        assertNull(engine.getWinnerName());
    }

    /**
     * Verifica se o primeiro turno pertence ao jogador humano.
     */
    @Test
    void startGame_isHumanTurn() {
        assertTrue(engine.isHumanTurn());
    }

    // ── Playing cards ─────────────────────────────────────────────────────────

    /**
     * Verifica se jogar uma carta de unidade adiciona essa unidade
     * ao lado do jogador humano no tabuleiro.
     *
     * @throws InsufficientManaException caso não exista Mana suficiente
     */
    @Test
    void playUnitCard_addsUnitToPlayerBoard() throws InsufficientManaException {
        UnitCard unit = new UnitCard("Teste", 1, "", 2, 3);
        engine.getHumanPlayer().getHand().addCard(unit);
        engine.playCardFromHand(unit);
        assertTrue(engine.getBoard().getUnits(PlayerType.PLAYER).contains(unit));
    }

    /**
     * Verifica se jogar um feitiço de dano reduz os pontos de vida da IA.
     *
     * @throws InsufficientManaException caso não exista Mana suficiente
     */
    @Test
    void playDamageSpell_reducesAiHp() throws InsufficientManaException {
        int hpBefore = engine.getAiPlayer().getCurrentHp();
        SpellCard dmg = new SpellCard("Raio", 1, "", 3, SpellType.DAMAGE);
        engine.getHumanPlayer().getHand().addCard(dmg);
        engine.playCardFromHand(dmg);
        assertEquals(hpBefore - 3, engine.getAiPlayer().getCurrentHp());
    }

    /**
     * Verifica se jogar um feitiço de cura aumenta os pontos de vida
     * do jogador humano.
     *
     * @throws InsufficientManaException caso não exista Mana suficiente
     */
    @Test
    void playHealSpell_increasesPlayerHp() throws InsufficientManaException {
        engine.getHumanPlayer().receiveDamage(5);
        int hpBefore = engine.getHumanPlayer().getCurrentHp();
        SpellCard heal = new SpellCard("Cura", 1, "", 3, SpellType.HEAL);
        engine.getHumanPlayer().getHand().addCard(heal);
        engine.playCardFromHand(heal);
        assertEquals(hpBefore + 3, engine.getHumanPlayer().getCurrentHp());
    }

    /**
     * Verifica se tentar jogar uma carta sem Mana suficiente
     * lança a exceção InsufficientManaException.
     */
    @Test
    void playCard_withInsufficientMana_throwsException() {
        UnitCard expensive = new UnitCard("Caro", 10, "", 5, 5);
        engine.getHumanPlayer().getHand().addCard(expensive);
        assertThrows(InsufficientManaException.class,
                () -> engine.playCardFromHand(expensive));
    }

    // ── Combat ────────────────────────────────────────────────────────────────

    /**
     * Verifica se um combate entre duas unidades aplica dano a ambas.
     */
    @Test
    void processAttack_unitVsUnit_dealsMutualDamage() {
        UnitCard attacker = new UnitCard("Att", 0, "", 3, 5);
        UnitCard defender = new UnitCard("Def", 0, "", 2, 4);
        engine.getBoard().addUnit(PlayerType.PLAYER, attacker);
        engine.getBoard().addUnit(PlayerType.AI,     defender);

        engine.processAttack(attacker, defender);

        assertEquals(1, defender.getCurrentHealth()); // 4 - 3
        assertEquals(3, attacker.getCurrentHealth()); // 5 - 2
    }

    /**
     * Verifica se uma unidade consegue causar dano diretamente ao jogador adversário.
     */
    @Test
    void processAttack_unitVsPlayer_dealsDamageToPlayer() {
        UnitCard attacker = new UnitCard("Att", 0, "", 5, 5);
        engine.getBoard().addUnit(PlayerType.PLAYER, attacker);
        int hpBefore = engine.getAiPlayer().getCurrentHp();

        engine.processAttack(attacker, engine.getAiPlayer());

        assertEquals(hpBefore - 5, engine.getAiPlayer().getCurrentHp());
    }

    /**
     * Verifica se uma unidade atacante não recebe dano de contra-ataque
     * quando ataca diretamente um jogador.
     */
    @Test
    void processAttack_playerTakesNoCounterDamageFromPlayer() {
        UnitCard attacker = new UnitCard("Att", 0, "", 5, 5);
        engine.getBoard().addUnit(PlayerType.PLAYER, attacker);

        engine.processAttack(attacker, engine.getAiPlayer());

        // Attacker should not take damage from player (counter = 0)
        assertEquals(5, attacker.getCurrentHealth());
    }

    /**
     * Verifica se uma unidade derrotada é removida do tabuleiro
     * após o ataque.
     */
    @Test
    void processAttack_deadUnitRemovedFromBoard() {
        UnitCard attacker = new UnitCard("Att", 0, "", 10, 5);
        UnitCard weakDef  = new UnitCard("Def", 0, "", 0,  1);
        engine.getBoard().addUnit(PlayerType.PLAYER, attacker);
        engine.getBoard().addUnit(PlayerType.AI,     weakDef);

        engine.processAttack(attacker, weakDef);

        assertFalse(engine.getBoard().getUnits(PlayerType.AI).contains(weakDef));
    }

    // ── Win conditions ────────────────────────────────────────────────────────

    /**
     * Verifica se o jogo termina com vitória do jogador humano
     * quando a IA fica sem pontos de vida.
     */
    @Test
    void processAttack_aiDies_setsGameOver() {
        UnitCard finisher = new UnitCard("Finisher", 0, "", 20, 1);
        engine.getBoard().addUnit(PlayerType.PLAYER, finisher);

        engine.processAttack(finisher, engine.getAiPlayer());

        assertTrue(engine.isGameOver());
        assertEquals("Jogador", engine.getWinnerName());
    }

    /**
     * Verifica se o jogo termina com vitória da IA
     * quando o jogador humano fica sem pontos de vida.
     */
    @Test
    void processAttack_playerDies_setsGameOver() {
        UnitCard finisher = new UnitCard("Finisher", 0, "", 20, 1);
        engine.getBoard().addUnit(PlayerType.AI, finisher);

        engine.processAttack(finisher, engine.getHumanPlayer());

        assertTrue(engine.isGameOver());
        assertEquals("AI - Oponente", engine.getWinnerName());
    }

    /**
     * Verifica se, ao terminar o turno humano, o jogo processa o turno da IA
     * e volta novamente ao turno do jogador humano.
     */
    @Test
    void endHumanTurn_switchesToNextTurn() {
        engine.endHumanTurn();
        assertTrue(engine.isHumanTurn()); // back to human after AI turn
    }

    /**
     * Verifica se o jogo não está terminado no início da partida.
     */
    @Test
    void isGameOver_false_initially() {
        assertFalse(engine.isGameOver());
    }
}