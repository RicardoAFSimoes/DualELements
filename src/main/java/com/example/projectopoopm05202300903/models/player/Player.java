package com.example.projectopoopm05202300903.models.player;

import com.example.projectopoopm05202300903.models.Deck;
import com.example.projectopoopm05202300903.models.Hand;
import com.example.projectopoopm05202300903.models.card.Card;
import com.example.projectopoopm05202300903.models.enums.PlayerType;
import com.example.projectopoopm05202300903.models.exceptions.EmptyDeckException;
import com.example.projectopoopm05202300903.models.exceptions.InsufficientManaException;
import com.example.projectopoopm05202300903.models.interfaces.ITarget;

/**
 * Representa um jogador genérico do jogo.
 * Esta classe contém os atributos e comportamentos comuns
 * ao jogador humano e ao jogador controlado pela inteligência artificial.
 *
 * A classe é abstrata porque não deve ser instanciada diretamente.
 * As subclasses HumanPlayer e AiPlayer definem o tipo concreto de jogador.
 */
public abstract class Player implements ITarget {
    private static final int MAX_HP  = 20;
    private static final int MAX_MANA = 10;

    private final String name;
    private final PlayerType playerType;
    private final Deck deck = new Deck();
    private final Hand hand = new Hand();
    private int currentHp = MAX_HP;
    private int maxMana = 0;
    private int currentMana = 0;

    /**
     * Cria um jogador genérico.
     *
     * @param name nome do jogador
     * @param playerType tipo do jogador
     */
    protected Player(String name, PlayerType playerType) {
        this.name = name;
        this.playerType = playerType;
    }

    /**
     * Devolve o tipo do jogador.
     *
     * @return tipo do jogador
     */
    public PlayerType getPlayerType() { return playerType; }

    /**
     * Inicia o turno do jogador.
     * Aumenta a Mana máxima até ao limite permitido, repõe a Mana atual
     * e compra uma carta do baralho.
     *
     * @throws EmptyDeckException caso o jogador tente comprar uma carta
     *                            de um baralho vazio
     */
    public void startTurn() throws EmptyDeckException {
        if (maxMana < MAX_MANA) maxMana++;
        currentMana = maxMana;
        hand.addCard(deck.drawCard());
    }

    /**
     * Joga uma carta da mão do jogador.
     * Verifica se existe Mana suficiente, desconta o custo da carta
     * e remove a carta da mão.
     *
     * @param card carta que o jogador pretende jogar
     * @throws InsufficientManaException caso o jogador não tenha Mana suficiente
     */
    public void playCard(Card card) throws InsufficientManaException {
        if (card.getManaCost() > currentMana)
            throw new InsufficientManaException("Mana insuficiente para jogar " + card.getName());
        currentMana -= card.getManaCost();
        hand.removeCard(card);
    }

    /**
     * Aplica dano ao jogador.
     * Os pontos de vida nunca ficam abaixo de zero.
     *
     * @param amount quantidade de dano recebido
     */
    @Override
    public void receiveDamage(int amount) {
        currentHp = Math.max(0, currentHp - amount);
    }

    /**
     * Processa um ataque recebido por outro alvo.
     * No caso do jogador, apenas é aplicado o dano recebido.
     *
     * @param incomingDamage quantidade de dano recebido
     * @param attacker entidade que realizou o ataque
     */
    @Override
    public void takeAttackFrom(int incomingDamage, ITarget attacker) {
        receiveDamage(incomingDamage);
    }

    /**
     * Recupera pontos de vida do jogador.
     * A vida recuperada nunca ultrapassa o valor máximo.
     *
     * @param amount quantidade de vida a recuperar
     */
    public void receiveHealing(int amount) {
        currentHp = Math.min(MAX_HP, currentHp + amount);
    }

    /**
     * Verifica se o jogador foi derrotado.
     *
     * @return true se os pontos de vida forem iguais ou inferiores a zero,
     *         false caso contrário
     */
    public boolean isDead() {
        return currentHp <= 0;
    }

    public String getName() {
        return name;
    }

    public int getCounterAttackDamage() { return 0; }
    public int getMaxHp()       { return MAX_HP; }
    public int getCurrentHp()   { return currentHp; }
    public int getMaxMana()     { return maxMana; }
    public int getCurrentMana() { return currentMana; }
    public int getManaLimit() { return MAX_MANA; }
    public Deck getDeck()       { return deck; }
    public Hand getHand()       { return hand; }

}
