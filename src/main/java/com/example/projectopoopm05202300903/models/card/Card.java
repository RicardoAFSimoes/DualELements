package com.example.projectopoopm05202300903.models.card;

import com.example.projectopoopm05202300903.models.Board;
import com.example.projectopoopm05202300903.models.player.Player;

/**
 * Representa uma carta genérica do jogo.
 * Esta classe abstrata contém os atributos comuns a todas as cartas,
 * como o nome, o custo de Mana e a descrição.
 *
 * As classes UnitCard e SpellCard herdam desta classe e implementam
 * o comportamento específico de cada tipo de carta.
 */
public abstract class Card {
    protected final String name;
    protected final int manaCost;
    protected final String description;

    /**
     * Cria uma carta genérica.
     *
     * @param name nome da carta
     * @param manaCost custo de Mana da carta
     * @param description descrição da carta
     */
    protected Card(String name, int manaCost, String description) {
        this.name = name;
        this.manaCost = manaCost;
        this.description = description;
    }

    /**
     * Executa o efeito da carta quando esta é jogada.
     * O comportamento concreto depende do tipo da carta.
     *
     * @param caster jogador que joga a carta
     * @param opponent jogador adversário
     * @param board tabuleiro da partida
     * @return mensagem descritiva da ação realizada pela carta
     */
    public abstract String play(Player caster, Player opponent, Board board);

    /**
     * Devolve os dados necessários para construir a aparência visual da carta.
     * Estes dados são utilizados pela interface gráfica para apresentar a carta.
     *
     * @param onBoard indica se a carta está a ser apresentada no tabuleiro
     * @return matriz de strings com informação visual e estatística da carta
     */
    public abstract String[][] getCardAppearance(boolean onBoard);

    public String getName() { return this.name; }
    public int getManaCost() { return this.manaCost; }
    public String getDescription() { return this.description; }
}