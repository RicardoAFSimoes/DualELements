package com.example.projectopoopm05202300903.models;

import com.example.projectopoopm05202300903.models.card.UnitCard;
import com.example.projectopoopm05202300903.models.exceptions.EmptyDeckException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Classe de testes unitários para a classe Deck.
 * Estes testes verificam se o baralho adiciona, remove, baralha
 * e conta corretamente as cartas.
 */
class DeckTest {

    private Deck deck;

    /**
     * Prepara um novo baralho vazio antes de cada teste.
     */
    @BeforeEach
    void setUp() {
        deck = new Deck();
    }

    /**
     * Verifica se adicionar uma carta aumenta o tamanho do baralho.
     */
    @Test
    void addCard_increasesSize() {
        deck.addCard(new UnitCard("A", 1, "", 1, 1));
        assertEquals(1, deck.size());
    }

    /**
     * Verifica se comprar uma carta devolve a mesma carta
     * que foi adicionada anteriormente ao baralho.
     *
     * @throws EmptyDeckException caso o baralho esteja vazio
     */
    @Test
    void drawCard_returnsAddedCard() throws EmptyDeckException {
        UnitCard card = new UnitCard("A", 1, "", 1, 1);
        deck.addCard(card);
        assertSame(card, deck.drawCard());
    }

    /**
     * Verifica se comprar uma carta diminui o tamanho do baralho.
     *
     * @throws EmptyDeckException caso o baralho esteja vazio
     */
    @Test
    void drawCard_decreasesSize() throws EmptyDeckException {
        deck.addCard(new UnitCard("A", 1, "", 1, 1));
        deck.drawCard();
        assertEquals(0, deck.size());
    }

    /**
     * Verifica se tentar comprar uma carta de um baralho vazio
     * lança a exceção EmptyDeckException.
     */
    @Test
    void drawCard_onEmptyDeck_throwsException() {
        assertThrows(EmptyDeckException.class, deck::drawCard);
    }

    /**
     * Verifica se baralhar o baralho não altera a quantidade de cartas.
     */
    @Test
    void shuffle_doesNotChangeSize() {
        for (int i = 0; i < 10; i++) deck.addCard(new UnitCard("C" + i, 1, "", 1, 1));
        deck.shuffle();
        assertEquals(10, deck.size());
    }

    /**
     * Verifica se o método size devolve corretamente
     * o número de cartas presentes no baralho.
     */
    @Test
    void size_returnsCorrectCount() {
        assertEquals(0, deck.size());
        deck.addCard(new UnitCard("A", 1, "", 1, 1));
        deck.addCard(new UnitCard("B", 1, "", 1, 1));
        assertEquals(2, deck.size());
    }
}