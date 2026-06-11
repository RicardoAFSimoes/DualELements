package com.example.projectopoopm05202300903.models;

import com.example.projectopoopm05202300903.models.card.Card;
import com.example.projectopoopm05202300903.models.card.UnitCard;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Classe de testes unitários para a classe Hand.
 * Estes testes verificam se a mão do jogador adiciona, remove
 * e devolve corretamente as cartas disponíveis.
 */
class HandTest {

    private Hand hand;
    private UnitCard card;

    /**
     * Prepara uma nova mão vazia e uma carta antes de cada teste.
     */
    @BeforeEach
    void setUp() {
        hand = new Hand();
        card = new UnitCard("A", 1, "", 1, 1);
    }

    /**
     * Verifica se uma carta adicionada à mão aparece na lista devolvida
     * pelo método getCards.
     */
    @Test
    void addCard_appearsInGetCards() {
        hand.addCard(card);
        assertTrue(hand.getCards().contains(card));
    }

    /**
     * Verifica se uma carta removida da mão deixa de aparecer
     * na lista devolvida pelo método getCards.
     */
    @Test
    void removeCard_disappearsFromGetCards() {
        hand.addCard(card);
        hand.removeCard(card);
        assertFalse(hand.getCards().contains(card));
    }

    /**
     * Verifica se o método getCards devolve uma lista imutável.
     * Isto impede que a lista interna da mão seja alterada diretamente
     * a partir de outras classes.
     */
    @Test
    void getCards_returnsImmutableCopy() {
        hand.addCard(card);
        List<Card> snapshot = hand.getCards();
        assertThrows(UnsupportedOperationException.class, () -> snapshot.add(card));
    }

    /**
     * Verifica se a mão começa vazia.
     */
    @Test
    void getCards_initiallyEmpty() {
        assertTrue(hand.getCards().isEmpty());
    }

    /**
     * Verifica se várias cartas podem ser adicionadas à mão
     * e se todas ficam presentes.
     */
    @Test
    void addMultipleCards_allPresent() {
        UnitCard b = new UnitCard("B", 2, "", 2, 2);
        UnitCard c = new UnitCard("C", 3, "", 3, 3);
        hand.addCard(card);
        hand.addCard(b);
        hand.addCard(c);
        assertEquals(3, hand.getCards().size());
    }
}