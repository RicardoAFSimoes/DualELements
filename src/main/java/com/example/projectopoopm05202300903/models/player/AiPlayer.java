package com.example.projectopoopm05202300903.models.player;

import com.example.projectopoopm05202300903.models.enums.PlayerType;

/**
 * Representa o jogador controlado pela inteligência artificial.
 * Esta classe herda de Player e define automaticamente o tipo do jogador como AI.
 */
public class AiPlayer extends Player {
    /**
     * Cria um novo jogador controlado pela inteligência artificial.
     *
     * @param name nome atribuído ao jogador da IA
     */
    public AiPlayer(String name) {
        super(name, PlayerType.AI);
    }
}