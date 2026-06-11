package com.example.projectopoopm05202300903.models.card;

import com.example.projectopoopm05202300903.models.Board;
import com.example.projectopoopm05202300903.models.enums.SpellType;
import com.example.projectopoopm05202300903.models.player.Player;

/**
 * Representa uma carta de feitiço do jogo.
 * As cartas de feitiço produzem um efeito imediato quando são jogadas,
 * podendo recuperar vida do jogador ou causar dano ao adversário.
 */
public class SpellCard extends Card {
    private final int effectValue;
    private final SpellType type;

    /**
     * Cria uma nova carta de feitiço.
     *
     * @param name nome da carta
     * @param manaCost custo de Mana da carta
     * @param description descrição da carta
     * @param effectValue valor do efeito aplicado pelo feitiço
     * @param type tipo do feitiço
     */
    public SpellCard(String name, int manaCost, String description, int effectValue, SpellType type) {
        super(name, manaCost, description);
        this.effectValue = effectValue;
        this.type = type;
    }

    /**
     * Executa o efeito do feitiço.
     * Se o tipo for HEAL, o jogador que lançou a carta recupera vida.
     * Caso contrário, o adversário recebe dano.
     *
     * @param caster jogador que utiliza a carta
     * @param opponent jogador adversário
     * @param board tabuleiro da partida
     * @return mensagem descritiva da ação realizada
     */
    @Override
    public String play(Player caster, Player opponent, Board board) {
        if (type == SpellType.HEAL) {
            caster.receiveHealing(effectValue);
            return "usou " + name + " e recuperou " + effectValue + " de vida!";
        }
        opponent.receiveDamage(effectValue);
        return "usou " + name + " — " + opponent.getName() + " sofreu " + effectValue + " de dano!";
    }

    /**
     * Devolve os dados necessários para construir a aparência visual da carta.
     * A aparência muda consoante o feitiço seja de dano ou de cura.
     *
     * @param onBoard indica se a carta está a ser apresentada no tabuleiro
     * @return matriz de strings com informação visual da carta
     */
    @Override
    public String[][] getCardAppearance(boolean onBoard) {
        boolean isDmg = type == SpellType.DAMAGE;
        return new String[][] {
            {"MAGIA", "#8e44ad", "#8e44ad"},
            {(isDmg ? "DMG " : "CURA ") + effectValue,
             isDmg ? "#ff6b6b" : "#69db7c",
             "#00000055",
             "9px"}
        };
    }

    public int getEffectValue() { return this.effectValue; }
    public SpellType getType() { return this.type; }
}