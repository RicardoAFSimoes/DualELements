package com.example.projectopoopm05202300903.models;

import com.example.projectopoopm05202300903.models.card.Card;
import com.example.projectopoopm05202300903.models.exceptions.EmptyDeckException;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;


/**
 * Representa o baralho de cartas de um jogador.
 * Esta classe permite adicionar cartas, baralhar o baralho,
 * comprar cartas e consultar o número de cartas restantes.
 */
public class Deck {
    /**
     * Estrutura interna onde são guardadas as cartas do baralho.
     * É utilizado um Deque para permitir remover cartas do início
     * e adicionar cartas ao fim do baralho.
     */
    private final Deque<Card> cards = new ArrayDeque<>();

    /**
     * Adiciona uma carta ao fim do baralho.
     *
     * @param card carta a adicionar ao baralho
     */
    public void addCard(Card card) {
        cards.addLast(card);
    }

    /**
     * Baralha as cartas existentes no baralho.
     * Para isso, as cartas são copiadas para uma lista,
     * baralhadas e depois colocadas novamente no Deque.
     */
    public void shuffle() {
        List<Card> list = new ArrayList<>(cards);
        Collections.shuffle(list);
        cards.clear();
        cards.addAll(list);
    }

    /**
     * Compra a primeira carta do baralho.
     * A carta comprada é removida do baralho.
     *
     * @return carta comprada do topo do baralho
     * @throws EmptyDeckException caso o baralho esteja vazio
     */
    public Card drawCard() throws EmptyDeckException {
        if (cards.isEmpty()) throw new EmptyDeckException("O baralho está vazio!");
        return cards.removeFirst();
    }

    /**
     * Devolve o número de cartas existentes no baralho.
     *
     * @return quantidade de cartas restantes
     */
    public int size() {
        return cards.size();
    }
}