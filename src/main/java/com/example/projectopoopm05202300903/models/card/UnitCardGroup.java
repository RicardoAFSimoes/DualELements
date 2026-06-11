package com.example.projectopoopm05202300903.models.card;

import com.example.projectopoopm05202300903.models.enums.PlayerType;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Classe responsável por agrupar as cartas de unidade por tipo de jogador.
 * Esta classe permite separar as unidades pertencentes ao jogador humano
 * das unidades pertencentes à inteligência artificial.
 *
 * É utilizada pela classe Board para organizar as unidades que estão em campo.
 */
public class UnitCardGroup {
    /**
     * Mapa que associa cada tipo de jogador à respetiva lista de unidades em campo.
     * É utilizado um EnumMap por ser adequado para chaves do tipo enum.
     */
    private final Map<PlayerType, List<UnitCard>> units = new EnumMap<>(PlayerType.class);

    /**
     * Cria um novo grupo de unidades.
     * Inicializa uma lista vazia de unidades para cada tipo de jogador existente.
     */
    public UnitCardGroup() {
        for (PlayerType type : PlayerType.values()) {
            units.put(type, new ArrayList<>());
        }
    }

    /**
     * Devolve a lista de unidades associadas a um determinado tipo de jogador.
     *
     * @param type tipo de jogador cujas unidades serão devolvidas
     * @return lista de unidades pertencentes ao tipo de jogador indicado
     */
    public List<UnitCard> getUnits(PlayerType type) {
        return units.get(type);
    }

    /**
     * Adiciona uma unidade à lista correspondente ao tipo de jogador indicado.
     *
     * @param type tipo de jogador a que a unidade pertence
     * @param unit unidade a adicionar
     */
    public void addUnit(PlayerType type, UnitCard unit) {
        units.get(type).add(unit);
    }

    /**
     * Remove uma unidade da lista correspondente ao tipo de jogador indicado.
     *
     * @param type tipo de jogador a que a unidade pertence
     * @param unit unidade a remover
     */
    public void removeUnit(PlayerType type, UnitCard unit) {
        units.get(type).remove(unit);
    }

    /**
     * Devolve todas as unidades presentes no tabuleiro,
     * independentemente do jogador a que pertencem.
     *
     * @return lista com todas as unidades em campo
     */
    public List<UnitCard> getAllUnits() {
        List<UnitCard> all = new ArrayList<>();
        for (List<UnitCard> list : units.values()) {
            all.addAll(list);
        }
        return all;
    }

    /**
     * Devolve todas as unidades inimigas de um determinado tipo de jogador.
     * Por exemplo, se o tipo indicado for PLAYER, devolve as unidades da AI.
     *
     * @param type tipo de jogador usado como referência
     * @return lista com as unidades pertencentes ao adversário
     */
    public List<UnitCard> getEnemiesOf(PlayerType type) {
        List<UnitCard> enemies = new ArrayList<>();
        for (Map.Entry<PlayerType, List<UnitCard>> entry : units.entrySet()) {
            if (entry.getKey() != type) {
                enemies.addAll(entry.getValue());
            }
        }
        return enemies;
    }
}
