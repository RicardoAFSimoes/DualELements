package com.example.projectopoopm05202300903.models.player;

import com.example.projectopoopm05202300903.models.enums.PlayerType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Classe de testes unitários para a classe AiPlayer.
 * Estes testes verificam se o jogador controlado pela inteligência artificial
 * é criado corretamente e se possui os comportamentos esperados.
 */
class AiPlayerTest {

    /**
     * Verifica se o tipo do jogador criado é AI.
     */
    @Test
    void getPlayerType_returnsAi() {
        AiPlayer ai = new AiPlayer("PC");
        assertEquals(PlayerType.AI, ai.getPlayerType());
    }

    /**
     * Verifica se o nome do jogador da inteligência artificial
     * corresponde ao valor passado no construtor.
     */
    @Test
    void getName_returnsConstructorValue() {
        AiPlayer ai = new AiPlayer("Oponente");
        assertEquals("Oponente", ai.getName());
    }

    /**
     * Verifica se o dano de contra-ataque da inteligência artificial é zero.
     * Isto significa que, quando o jogador AI é atacado diretamente,
     * não causa dano de resposta à unidade atacante.
     */
    @Test
    void counterAttackDamage_isZero() {
        AiPlayer ai = new AiPlayer("PC");
        assertEquals(0, ai.getCounterAttackDamage());
    }
}