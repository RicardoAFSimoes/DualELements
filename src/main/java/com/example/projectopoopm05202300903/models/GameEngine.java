package com.example.projectopoopm05202300903.models;

import com.example.projectopoopm05202300903.models.card.Card;
import com.example.projectopoopm05202300903.models.card.CardFactory;
import com.example.projectopoopm05202300903.models.card.UnitCard;
import com.example.projectopoopm05202300903.models.enums.PlayerType;
import com.example.projectopoopm05202300903.models.exceptions.EmptyDeckException;
import com.example.projectopoopm05202300903.models.exceptions.InsufficientManaException;
import com.example.projectopoopm05202300903.models.interfaces.ITarget;
import com.example.projectopoopm05202300903.models.player.AiPlayer;
import com.example.projectopoopm05202300903.models.player.HumanPlayer;
import com.example.projectopoopm05202300903.models.player.Player;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Consumer;

/**
 * Classe responsável por controlar a lógica principal do jogo Elemental Duels.
 * Esta classe funciona como motor do jogo, coordenando os jogadores, o tabuleiro,
 * os turnos, as jogadas, os ataques e as condições de fim de jogo.
 */
public class GameEngine {

    private final Player humanPlayer;
    private final Player aiPlayer;
    private final Board board;

    private boolean humanTurn  = true;
    private int     turnNumber = 1;
    private boolean isGameOver = false;
    private String  winnerName = null;

    /**
     * Função utilizada para enviar mensagens para o registo de combate.
     */
    private final Consumer<String> logCallback;


    /**
     * Cria uma nova instância do motor de jogo.
     * Inicializa o jogador humano, o adversário controlado pela IA,
     * o tabuleiro e o mecanismo de registo de mensagens.
     *
     * @param playerName nome do jogador humano
     * @param logCallback função responsável por receber mensagens do jogo
     */
    public GameEngine(String playerName, Consumer<String> logCallback) {
        this.humanPlayer = new HumanPlayer(playerName);
        this.aiPlayer    = new AiPlayer("AI - Oponente");
        this.board       = new Board();
        this.logCallback = logCallback != null ? logCallback : s -> {};
    }

    /**
     * Inicia uma nova partida.
     * Cria os baralhos dos dois jogadores, baralha-os, distribui as cartas
     * iniciais e inicia o primeiro turno do jogador humano.
     *
     * @throws EmptyDeckException caso algum baralho fique sem cartas durante
     *                            a distribuição inicial
     */
    public void startGame() throws EmptyDeckException {
        List<Card> deck1 = CardFactory.createDeck();
        List<Card> deck2 = CardFactory.createDeck();
        deck1.forEach(humanPlayer.getDeck()::addCard);
        deck2.forEach(aiPlayer.getDeck()::addCard);
        humanPlayer.getDeck().shuffle();
        aiPlayer.getDeck().shuffle();

        for (int i = 0; i < 3; i++) {
            humanPlayer.getHand().addCard(humanPlayer.getDeck().drawCard());
            aiPlayer.getHand().addCard(aiPlayer.getDeck().drawCard());
        }

        humanPlayer.startTurn();
        log("Jogo iniciado! \nTurno 1 — " + humanPlayer.getName() + " começa.");
    }

    /**
     * Joga uma carta da mão do jogador humano.
     * Primeiro valida se o jogador tem Mana suficiente e remove a carta da mão.
     * Depois executa o efeito concreto da carta, que pode variar conforme o tipo.
     *
     * @param card carta a ser jogada pelo jogador humano
     * @throws InsufficientManaException caso o jogador não tenha Mana suficiente
     */
    public void playCardFromHand(Card card) throws InsufficientManaException {
        humanPlayer.playCard(card);
        log("Você " + card.play(humanPlayer, aiPlayer, board));
        checkWinConditions();
    }

    /**
     * Processa um ataque realizado por uma unidade.
     * O alvo pode ser uma unidade adversária ou um jogador, desde que implemente
     * a interface ITarget.
     *
     * @param attacker unidade que realiza o ataque
     * @param target alvo que irá receber o ataque
     */
    public void processAttack(UnitCard attacker, ITarget target) {
        if (attacker.hasAttackedThisTurn() || isGameOver) return;

        int dmg = attacker.getAttack();
        attacker.attackTarget(target);
        log(attacker.getName() + " atacou e causou " + dmg + " de dano!");

        board.removeDeadUnits();
        checkWinConditions();
    }

    /**
     * Termina o turno do jogador humano e inicia o turno da inteligência artificial.
     * Após a IA jogar, caso o jogo ainda não tenha terminado, inicia um novo turno
     * para o jogador humano.
     */
    public void endHumanTurn() {
        if (!humanTurn || isGameOver) return;
        log("Fim do teu turno.\n");

        board.getUnits(PlayerType.PLAYER).forEach(UnitCard::resetAttackStatus);
        humanTurn = false;
        turnNumber++;

        try {
            processAiTurn();
        } catch (EmptyDeckException e) {log("O baralho do oponente esgotou! Vitória tua!");
            isGameOver = true;
            winnerName = humanPlayer.getName();
        }

        if (!isGameOver) {
            try {
                humanPlayer.startTurn();
            } catch (EmptyDeckException e) {
                log("O teu baralho esgotou! Derrota!");
                isGameOver = true;
                winnerName = aiPlayer.getName();
                return;
            }
            humanTurn = true;
            log("\nTurno " + turnNumber + " — " + humanPlayer.getName() + ".");
        }
    }

    /**
     * Processa o turno da inteligência artificial.
     * A IA compra carta, recupera Mana, tenta jogar cartas e realiza ataques
     * com as unidades disponíveis.
     *
     * @throws EmptyDeckException caso a IA tente comprar uma carta de um baralho vazio
     */
    private void processAiTurn() throws EmptyDeckException {
        aiPlayer.startTurn();
        board.getUnits(PlayerType.AI).forEach(UnitCard::resetAttackStatus);
        log("[Oponente] A jogar...");

        playAiCards();
        if (!isGameOver) performAiAttacks();
    }

    /**
     * Tenta jogar automaticamente as cartas da mão da inteligência artificial.
     * As cartas são ordenadas pelo custo de Mana, dando prioridade às cartas
     * com menor custo.
     */
    private void playAiCards() {
        List<Card> hand = new ArrayList<>(aiPlayer.getHand().getCards());
        hand.sort(Comparator.comparingInt(Card::getManaCost));

        for (Card card : hand) {
            if (card.getManaCost() > aiPlayer.getCurrentMana()) continue;
            try {
                aiPlayer.playCard(card);
                log("[Oponente] " + card.play(aiPlayer, humanPlayer, board));
                checkWinConditions();
                if (isGameOver) return;
            } catch (InsufficientManaException e) {
                /*
                 * Caso a IA tente jogar uma carta sem Mana suficiente,
                 * a jogada é ignorada e o turno continua.
                 */
            }
        }
    }

    /**
     * Realiza automaticamente os ataques das unidades da inteligência artificial.
     * A IA ataca primeiro as unidades do jogador humano. Caso não existam unidades
     * inimigas no tabuleiro, ataca diretamente o jogador humano.
     */
    private void performAiAttacks() {
        for (UnitCard attacker : new ArrayList<>(board.getUnits(PlayerType.AI))) {
            if (attacker.isDead() || attacker.hasAttackedThisTurn()) continue;

            List<UnitCard> targets = board.getUnits(PlayerType.PLAYER);
            if (!targets.isEmpty()) {
                UnitCard target = targets.getFirst();
                attacker.attackTarget(target);
                log("[Oponente] " + attacker.getName() + " atacou " + target.getName() + " e causou " + attacker.getAttack() + " de dano!");
            } else {
                attacker.attackTarget(humanPlayer);
                log("[Oponente] " + attacker.getName() + " atacou-te diretamente por "
                        + attacker.getAttack() + " de dano!");
            }

            board.removeDeadUnits();
            checkWinConditions();
            if (isGameOver) return;
        }
    }

    /**
     * Verifica se algum dos jogadores perdeu todos os pontos de vida.
     * Caso isso aconteça, termina a partida e define o vencedor.
     */
    private void checkWinConditions() {
        if (humanPlayer.isDead()) {
            isGameOver = true;
            winnerName = aiPlayer.getName();
            log("DERROTA! " + aiPlayer.getName() + " venceu o duelo.");
        } else if (aiPlayer.isDead()) {
            isGameOver = true;
            winnerName = humanPlayer.getName();
            log("VITÓRIA! " + humanPlayer.getName() + " venceu o duelo!");
        }
    }

    /**
     * Envia uma mensagem para o registo de combate.
     *
     * @param msg mensagem a apresentar no registo
     */
    private void log(String msg) {
        logCallback.accept(msg);
    }

    public Player  getHumanPlayer() { return humanPlayer; }
    public Player  getAiPlayer()    { return aiPlayer; }
    public Board   getBoard()       { return board; }
    public boolean isHumanTurn()    { return humanTurn; }
    public boolean isGameOver()     { return isGameOver; }
    public String  getWinnerName()  { return winnerName; }
}