package com.example.projectopoopm05202300903.models.card;

import com.example.projectopoopm05202300903.models.Board;
import com.example.projectopoopm05202300903.models.interfaces.ITarget;
import com.example.projectopoopm05202300903.models.player.Player;

/**
 * Representa uma carta de unidade do jogo.
 * As unidades podem ser colocadas no tabuleiro, atacar alvos,
 * receber dano e permanecer em campo enquanto tiverem vida.
 *
 * Esta classe implementa a interface ITarget, permitindo que uma unidade
 * também possa ser alvo de ataques.
 */
public class UnitCard extends Card implements ITarget {
    private final int attack;
    private final int maxHealth;
    private int currentHealth;
    private boolean hasAttackedThisTurn;

    /**
     * Cria uma nova carta de unidade.
     *
     * @param name nome da carta
     * @param manaCost custo de Mana da carta
     * @param description descrição da carta
     * @param attack valor de ataque da unidade
     * @param health valor de vida da unidade
     */
    public UnitCard(String name, int manaCost, String description, int attack, int health) {
        super(name, manaCost, description);
        this.attack = attack;
        this.maxHealth = health;
        this.currentHealth = health;
    }

    /**
     * Realiza um ataque contra um alvo.
     * Caso a unidade já tenha atacado neste turno, o ataque é ignorado.
     *
     * @param target alvo que será atacado
     */
    public void attackTarget(ITarget target) {
        if (hasAttackedThisTurn) return;
        target.takeAttackFrom(attack, this);
        hasAttackedThisTurn = true;
    }

    /**
     * Processa um ataque recebido por outra entidade.
     * A unidade recebe o dano do ataque e causa dano de resposta
     * ao atacante com base no seu próprio valor de ataque.
     *
     * @param incomingDamage dano recebido
     * @param attacker entidade que realizou o ataque
     */
    @Override
    public void takeAttackFrom(int incomingDamage, ITarget attacker) {
        receiveDamage(incomingDamage);
        attacker.receiveDamage(attack);
    }

    /**
     * Joga a carta de unidade, colocando-a no tabuleiro
     * no lado pertencente ao jogador que a utilizou.
     *
     * @param caster jogador que utiliza a carta
     * @param opponent jogador adversário
     * @param board tabuleiro da partida
     * @return mensagem descritiva da ação realizada
     */
    @Override
    public String play(Player caster, Player opponent, Board board) {
        board.addUnit(caster.getPlayerType(), this);
        return "invocou " + name + " no campo de batalha!";
    }

    /**
     * Devolve os dados necessários para construir a aparência visual da carta.
     * Quando a unidade está no tabuleiro, é apresentada a vida atual e máxima.
     * Caso a unidade já tenha atacado, é acrescentada a indicação de que já foi usada.
     *
     * @param onBoard indica se a carta está a ser apresentada no tabuleiro
     * @return matriz de strings com informação visual e estatística da unidade
     */
    @Override
    public String[][] getCardAppearance(boolean onBoard) {
        String hpText = onBoard ? currentHealth + "/" + maxHealth : String.valueOf(maxHealth);
        String[][] base = {
            {"UNIDADE",        "#e74c3c",    "#c0392b"},
            {"ATK " + attack,  "#ffd700",    "#e74c3c44",   "9px"},
            {"HP "  + hpText,  "#ff6b6b",    "#c0392b44",   "9px"}
        };
        if (!onBoard || !hasAttackedThisTurn) return base;
        return new String[][] { base[0], base[1], base[2],
            {"(usado)", "#868e96", "transparent", "7px"}
        };
    }

    /**
     * Aplica dano à unidade.
     * A vida atual nunca fica abaixo de zero.
     *
     * @param amount quantidade de dano recebido
     */
    @Override
    public void receiveDamage(int amount) {
        currentHealth = Math.max(0, currentHealth - amount);
    }

    /**
     * Recupera vida da unidade.
     * A vida atual nunca ultrapassa a vida máxima.
     *
     * @param amount quantidade de vida a recuperar
     */
    public void receiveHealing(int amount) {
        currentHealth = Math.min(maxHealth, currentHealth + amount);
    }

    /**
     * Verifica se a unidade está morta.
     *
     * @return true se a vida atual for igual ou inferior a zero, false caso contrário
     */
    public boolean isDead() { return currentHealth <= 0; }

    public int getAttack() { return attack; }
    public int getCurrentHealth() { return currentHealth; }
    public int getMaxHealth() { return maxHealth; }
    public int getCounterAttackDamage() { return getAttack(); }
    public void resetAttackStatus() { hasAttackedThisTurn = false; }
    public boolean hasAttackedThisTurn() { return hasAttackedThisTurn; }
}