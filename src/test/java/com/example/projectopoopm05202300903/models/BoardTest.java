package com.example.projectopoopm05202300903.models;

import com.example.projectopoopm05202300903.models.card.UnitCard;
import com.example.projectopoopm05202300903.models.enums.PlayerType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Classe de testes unitários para a classe Board.
 * Estes testes verificam se o tabuleiro gere corretamente as unidades
 * do jogador humano e da inteligência artificial.
 */
class BoardTest {

    private Board board;
    private UnitCard playerUnit;
    private UnitCard aiUnit;

    /**
     * Prepara os objetos necessários antes de cada teste.
     * É criado um novo tabuleiro e duas unidades, uma para cada jogador.
     */
    @BeforeEach
    void setUp() {
        board      = new Board();
        playerUnit = new UnitCard("PUnit", 1, "", 2, 4);
        aiUnit     = new UnitCard("AiUnit", 1, "", 3, 5);
    }

    /**
     * Verifica se uma unidade adicionada ao tabuleiro aparece
     * na lista de unidades do jogador correspondente.
     */
    @Test
    void addUnit_appearsInGetUnits() {
        board.addUnit(PlayerType.PLAYER, playerUnit);
        assertTrue(board.getUnits(PlayerType.PLAYER).contains(playerUnit));
    }

    /**
     * Verifica se uma unidade adicionada ao lado do jogador humano
     * não aparece na lista de unidades da inteligência artificial.
     */
    @Test
    void addUnit_doesNotAppearInOpponentUnits() {
        board.addUnit(PlayerType.PLAYER, playerUnit);
        assertFalse(board.getUnits(PlayerType.AI).contains(playerUnit));
    }

    /**
     * Verifica se o método removeDeadUnits remove corretamente
     * uma unidade cuja vida chegou a zero.
     */
    @Test
    void removeDeadUnits_removesDeadCard() {
        board.addUnit(PlayerType.PLAYER, playerUnit);
        playerUnit.receiveDamage(100);
        board.removeDeadUnits();
        assertFalse(board.getUnits(PlayerType.PLAYER).contains(playerUnit));
    }

    /**
     * Verifica se o método removeDeadUnits mantém no tabuleiro
     * as unidades que ainda estão vivas.
     */
    @Test
    void removeDeadUnits_keepsAliveCards() {
        board.addUnit(PlayerType.PLAYER, playerUnit);
        board.removeDeadUnits();
        assertTrue(board.getUnits(PlayerType.PLAYER).contains(playerUnit));
    }

    /**
     * Verifica se o método getEnemiesOf devolve apenas as unidades
     * pertencentes ao jogador adversário.
     */
    @Test
    void getEnemiesOf_returnsOppositePlayerUnits() {
        board.addUnit(PlayerType.PLAYER, playerUnit);
        board.addUnit(PlayerType.AI, aiUnit);
        assertTrue(board.getEnemiesOf(PlayerType.PLAYER).contains(aiUnit));
        assertFalse(board.getEnemiesOf(PlayerType.PLAYER).contains(playerUnit));
    }

    /**
     * Verifica se o método getAllUnits devolve as unidades
     * dos dois lados do tabuleiro.
     */
    @Test
    void getAllUnits_returnsBothSides() {
        board.addUnit(PlayerType.PLAYER, playerUnit);
        board.addUnit(PlayerType.AI, aiUnit);
        assertTrue(board.getAllUnits().contains(playerUnit));
        assertTrue(board.getAllUnits().contains(aiUnit));
    }

    /**
     * Verifica se o tabuleiro começa vazio,
     * tanto para o jogador humano como para a inteligência artificial.
     */
    @Test
    void initiallyEmpty() {
        assertTrue(board.getUnits(PlayerType.PLAYER).isEmpty());
        assertTrue(board.getUnits(PlayerType.AI).isEmpty());
    }
}