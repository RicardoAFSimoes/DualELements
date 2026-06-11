package com.example.projectopoopm05202300903.models.card;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Classe de testes unitários para a classe UnitCard.
 * Estes testes verificam se as cartas de unidade atacam corretamente,
 * recebem dano, recuperam vida, controlam o estado de ataque
 * e devolvem corretamente os valores definidos no construtor.
 */
class UnitCardTest {

    private UnitCard attacker;
    private UnitCard target;

    /**
     * Prepara duas unidades antes de cada teste.
     * Uma unidade será usada como atacante e a outra como alvo.
     */
    @BeforeEach
    void setUp() {
        attacker = new UnitCard("Atacante", 2, "", 3, 5);
        target   = new UnitCard("Alvo",    2, "", 2, 4);
    }

    /**
     * Verifica se o ataque causa o dano correto à unidade alvo.
     */
    @Test
    void attack_dealsCorrectDamageToTarget() {
        attacker.attackTarget(target);
        assertEquals(1, target.getCurrentHealth()); // 4 - 3 = 1
    }

    /**
     * Verifica se, ao atacar uma unidade, o atacante recebe dano
     * de contra-ataque.
     */
    @Test
    void attack_triggersCounterAttack() {
        attacker.attackTarget(target);
        assertEquals(3, attacker.getCurrentHealth()); // 5 - 2 = 3
    }

    /**
     * Verifica se, depois de atacar, a unidade fica marcada
     * como já tendo atacado neste turno.
     */
    @Test
    void attack_setsHasAttackedFlag() {
        attacker.attackTarget(target);
        assertTrue(attacker.hasAttackedThisTurn());
    }

    /**
     * Verifica se uma unidade não consegue atacar novamente
     * no mesmo turno.
     */
    @Test
    void attack_isBlockedWhenAlreadyAttackedThisTurn() {
        UnitCard noAttack = new UnitCard("Weak", 0, "", 0, 10);
        attacker.attackTarget(noAttack);
        int healthAfterFirst = noAttack.getCurrentHealth();

        attacker.attackTarget(noAttack); // second attack — blocked
        assertEquals(healthAfterFirst, noAttack.getCurrentHealth());
    }

    /**
     * Verifica se o método resetAttackStatus permite que a unidade
     * volte a atacar no mesmo teste, simulando um novo turno.
     */
    @Test
    void resetAttackStatus_allowsAttackingAgain() {
        UnitCard dummy = new UnitCard("Dummy", 0, "", 0, 100);
        attacker.attackTarget(dummy);
        attacker.resetAttackStatus();
        assertFalse(attacker.hasAttackedThisTurn());
        attacker.attackTarget(dummy);
        assertEquals(94, dummy.getCurrentHealth()); // 100 - 3 - 3
    }

    /**
     * Verifica se a vida da unidade nunca fica abaixo de zero
     * ao receber dano.
     */
    @Test
    void receiveDamage_cannotGoBelowZero() {
        attacker.receiveDamage(100);
        assertEquals(0, attacker.getCurrentHealth());
    }

    /**
     * Verifica se a cura não permite que a unidade ultrapasse
     * a sua vida máxima.
     */
    @Test
    void receiveHealing_cannotExceedMaxHealth() {
        attacker.receiveDamage(3);
        attacker.receiveHealing(100);
        assertEquals(attacker.getMaxHealth(), attacker.getCurrentHealth());
    }

    /**
     * Verifica se a unidade é considerada morta quando a sua vida
     * chega a zero.
     */
    @Test
    void isDead_whenHealthIsZero() {
        attacker.receiveDamage(attacker.getMaxHealth());
        assertTrue(attacker.isDead());
    }

    /**
     * Verifica se a unidade não é considerada morta
     * enquanto tiver vida superior a zero.
     */
    @Test
    void isNotDead_whenHealthAboveZero() {
        assertFalse(attacker.isDead());
    }

    /**
     * Verifica se o dano de contra-ataque da unidade corresponde
     * ao seu valor de ataque.
     */
    @Test
    void getCounterAttackDamage_returnsAttackStat() {
        assertEquals(3, attacker.getCounterAttackDamage());
    }

    /**
     * Verifica se os métodos getters devolvem corretamente
     * os valores definidos no construtor da unidade.
     */
    @Test
    void getters_returnConstructorValues() {
        assertEquals("Atacante", attacker.getName());
        assertEquals(2, attacker.getManaCost());
        assertEquals(3, attacker.getAttack());
        assertEquals(5, attacker.getMaxHealth());
        assertEquals(5, attacker.getCurrentHealth());
    }
}