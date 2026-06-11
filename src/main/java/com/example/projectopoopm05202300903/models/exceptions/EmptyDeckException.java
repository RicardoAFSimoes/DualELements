package com.example.projectopoopm05202300903.models.exceptions;

/**
 * Exceção lançada quando um jogador tenta comprar uma carta
 * de um baralho vazio.
 *
 * Esta exceção está associada à regra de que o baralho é finito.
 * Quando já não existem cartas disponíveis para comprar, esta situação
 * pode representar uma condição de fim de jogo.
 */
public class EmptyDeckException extends Exception {
    /**
     * Cria uma nova exceção de baralho vazio com uma mensagem explicativa.
     *
     * @param message mensagem que descreve o motivo da exceção
     */
    public EmptyDeckException(String message) {
        super(message);
    }
}