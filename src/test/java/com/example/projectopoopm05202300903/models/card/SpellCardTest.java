package com.example.projectopoopm05202300903.models.card;

import com.example.projectopoopm05202300903.models.Board;
import com.example.projectopoopm05202300903.models.enums.SpellType;
import com.example.projectopoopm05202300903.models.player.HumanPlayer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Classe de testes unitários para a classe SpellCard.
 * Estes testes verificam se as cartas de feitiço aplicam corretamente
 * os seus efeitos de cura e dano, devolvem mensagens adequadas
 * e mantêm corretamente os valores definidos no construtor.
 */
class SpellCardTest {

    private HumanPlayer caster;
    private HumanPlayer opponent;
    private Board board;

    /**
     * Prepara os jogadores e o tabuleiro antes de cada teste.
     */
    @BeforeEach
    void setUp() {
        caster   = new HumanPlayer("Caster");
        opponent = new HumanPlayer("Opponent");
        board    = new Board();
    }

    /**
     * Verifica se um feitiço de cura aumenta os pontos de vida
     * do jogador que lançou a carta.
     */
    @Test
    void healSpell_increasesHpOfCaster() {
        caster.receiveDamage(5);
        int hpBefore = caster.getCurrentHp();
        SpellCard heal = new SpellCard("Cura", 1, "", 3, SpellType.HEAL);
        heal.play(caster, opponent, board);
        assertEquals(hpBefore + 3, caster.getCurrentHp());
    }

    /**
     * Verifica se um feitiço de cura não permite ultrapassar
     * os pontos de vida máximos do jogador.
     */
    @Test
    void healSpell_cannotExceedMaxHp() {
        SpellCard heal = new SpellCard("Cura", 1, "", 50, SpellType.HEAL);
        heal.play(caster, opponent, board);
        assertEquals(caster.getMaxHp(), caster.getCurrentHp());
    }

    /**
     * Verifica se um feitiço de dano reduz os pontos de vida
     * do jogador adversário.
     */
    @Test
    void damageSpell_reducesOpponentHp() {
        int hpBefore = opponent.getCurrentHp();
        SpellCard dmg = new SpellCard("Bola de Fogo", 3, "", 4, SpellType.DAMAGE);
        dmg.play(caster, opponent, board);
        assertEquals(hpBefore - 4, opponent.getCurrentHp());
    }

    /**
     * Verifica se um feitiço de dano não afeta os pontos de vida
     * do jogador que lançou a carta.
     */
    @Test
    void damageSpell_doesNotAffectCaster() {
        int casterHp = caster.getCurrentHp();
        SpellCard dmg = new SpellCard("Raio", 2, "", 3, SpellType.DAMAGE);
        dmg.play(caster, opponent, board);
        assertEquals(casterHp, caster.getCurrentHp());
    }

    /**
     * Verifica se o método play devolve uma mensagem adequada
     * quando é utilizado um feitiço de cura.
     */
    @Test
    void play_returnsHealMessage() {
        SpellCard heal = new SpellCard("Toque", 1, "", 2, SpellType.HEAL);
        caster.receiveDamage(5);
        String msg = heal.play(caster, opponent, board);
        assertTrue(msg.contains("recuperou") && msg.contains("2"));
    }

    /**
     * Verifica se o método play devolve uma mensagem adequada
     * quando é utilizado um feitiço de dano.
     */
    @Test
    void play_returnsDamageMessage() {
        SpellCard dmg = new SpellCard("Flecha", 2, "", 3, SpellType.DAMAGE);
        String msg = dmg.play(caster, opponent, board);
        assertTrue(msg.contains("sofreu") && msg.contains("3"));
    }

    /**
     * Verifica se os métodos getters devolvem corretamente
     * os valores definidos no construtor da carta de feitiço.
     */
    @Test
    void getters_returnConstructorValues() {
        SpellCard spell = new SpellCard("Explosão", 4, "Desc", 5, SpellType.DAMAGE);
        assertEquals("Explosão", spell.getName());
        assertEquals(4, spell.getManaCost());
        assertEquals(5, spell.getEffectValue());
        assertEquals(SpellType.DAMAGE, spell.getType());
    }
}