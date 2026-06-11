package com.example.projectopoopm05202300903.models;

import com.example.projectopoopm05202300903.models.card.Card;

import java.util.ArrayList;
import java.util.List;

/**
 * Representa a mão de cartas de um jogador.
 * Esta classe armazena as cartas que o jogador tem disponíveis
 * para jogar durante a partida.
 */
public class Hand {
    private final List<Card> cards = new ArrayList<>();

    /**
     * Adiciona uma carta à mão do jogador.
     *
     * @param card carta a adicionar à mão
     */
    public void addCard(Card card) { cards.add(card); }

    /**
     * Remove uma carta da mão do jogador.
     *
     * @param card carta a remover da mão
     */
    public void removeCard(Card card) { cards.remove(card); }

    /**
     * Devolve uma cópia da lista de cartas presentes na mão.
     * A cópia impede que a lista interna seja alterada diretamente
     * por outras classes.
     *
     * @return lista imutável com as cartas presentes na mão
     */
    public List<Card> getCards() { return List.copyOf(cards); }
}