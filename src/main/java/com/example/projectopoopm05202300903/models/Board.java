package com.example.projectopoopm05202300903.models;

import com.example.projectopoopm05202300903.models.card.UnitCard;
import com.example.projectopoopm05202300903.models.card.UnitCardGroup;
import com.example.projectopoopm05202300903.models.enums.PlayerType;

import java.util.List;

/**
 * Representa o tabuleiro do jogo.
 * Esta classe é responsável por gerir as unidades que estão em campo,
 * separando as unidades do jogador humano das unidades da inteligência artificial.
 */
public class Board {
    /**
     * Estrutura responsável por agrupar as unidades de cada jogador.
     */
    private final UnitCardGroup units = new UnitCardGroup();

    /**
     * Adiciona uma unidade ao tabuleiro, associando-a ao tipo de jogador indicado.
     *
     * @param type tipo de jogador a que a unidade pertence
     * @param card carta de unidade a adicionar ao tabuleiro
     */
    public void addUnit(PlayerType type, UnitCard card) {
        units.addUnit(type, card);
    }

    /**
     * Remove do tabuleiro todas as unidades que já não têm vida.
     * A verificação é feita para todos os tipos de jogador existentes.
     */
    public void removeDeadUnits() {
        for (PlayerType type : PlayerType.values()) {
            units.getUnits(type).removeIf(UnitCard::isDead);
        }
    }

    /**
     * Devolve as unidades pertencentes a um determinado tipo de jogador.
     *
     * @param type tipo de jogador cujas unidades serão devolvidas
     * @return lista de unidades pertencentes ao tipo de jogador indicado
     */
    public List<UnitCard> getUnits(PlayerType type) {
        return units.getUnits(type);
    }

    /**
     * Devolve as unidades inimigas de um determinado tipo de jogador.
     *
     * @param type tipo de jogador usado como referência
     * @return lista de unidades pertencentes ao adversário
     */
    public List<UnitCard> getEnemiesOf(PlayerType type) {
        return units.getEnemiesOf(type);
    }

    /**
     * Devolve todas as unidades presentes no tabuleiro,
     * independentemente do jogador a que pertencem.
     *
     * @return lista com todas as unidades em campo
     */
    public List<UnitCard> getAllUnits() {
        return units.getAllUnits();
    }
}