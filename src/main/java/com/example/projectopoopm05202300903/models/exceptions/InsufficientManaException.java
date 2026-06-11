package com.example.projectopoopm05202300903.models.exceptions;

/**
 * Exceção lançada quando um jogador tenta jogar uma carta
 * sem ter Mana suficiente para pagar o seu custo.
 *
 * Esta exceção permite impedir jogadas inválidas e garantir
 * que a regra de gestão de Mana é respeitada durante a partida.
 */
public class InsufficientManaException extends Exception {
    /**
     * Cria uma nova exceção de Mana insuficiente com uma mensagem explicativa.
     *
     * @param message mensagem que descreve o motivo da exceção
     */
    public InsufficientManaException(String message) {
        super(message);
    }
}