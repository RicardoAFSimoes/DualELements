package com.example.projectopoopm05202300903.models.interfaces;

/**
 * Interface que representa uma entidade que pode ser alvo de ataques ou dano.
 * Esta interface é implementada por classes que podem receber dano durante
 * a partida, como jogadores e unidades.
 */
public interface ITarget {
    /**
     * Aplica dano direto ao alvo.
     *
     * @param amount quantidade de dano a aplicar
     */
    void receiveDamage(int amount);

    /**
     * Processa um ataque recebido por outro alvo.
     * Este método permite que diferentes entidades reajam de forma própria
     * quando são atacadas.
     *
     * @param incomingDamage quantidade de dano recebido
     * @param attacker entidade que realizou o ataque
     */
    void takeAttackFrom(int incomingDamage, ITarget attacker);
}