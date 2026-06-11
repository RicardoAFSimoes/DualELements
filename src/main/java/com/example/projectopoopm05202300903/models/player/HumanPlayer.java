package com.example.projectopoopm05202300903.models.player;

import com.example.projectopoopm05202300903.models.enums.PlayerType;

/**
 * Representa o jogador humano da partida.
 * Esta classe herda de Player e define automaticamente
 * o tipo do jogador como PLAYER.
 */
public class HumanPlayer extends Player {
    /**
     * Cria um novo jogador humano.
     *
     * @param name nome atribuído ao jogador
     */
    public HumanPlayer(String name) {
        super(name, PlayerType.PLAYER);
    }
}