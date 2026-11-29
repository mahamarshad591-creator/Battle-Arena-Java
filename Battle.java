/**
 * Battle controls the game logic (turns, computer moves, winner).
 * It does NOT know anything about buttons or windows. That is the GUI's job.
 */
public class Battle {

    private Character player;
    private Character enemy;
    private java.util.Random random = new java.util.Random();

    public Battle(Character player, Character enemy) {
        this.player = player;
        this.enemy = enemy;
    }

    public Character getPlayer() { return player; }
    public Character getEnemy() { return enemy; }

    // ---------- Player actions ----------
    public String playerAttack() {
        return player.attack(enemy);
    }

    public String playerSpecial() {
        return player.specialAttack(enemy);   // POLYMORPHISM: runs Warrior/Mage/Archer version
    }

    public String playerDefend() {
        return player.defend();
    }

    // ---------- Computer's turn ----------
    public String enemyTurn() {
        enemy.startTurn();
        String message = chooseEnemyMove();
        player.startTurn();   // get the player ready for their next turn
        return message;
    }

    private String chooseEnemyMove() {
        // Smart move: if health is low and the special is ready, use it (Mage will heal)
        if (enemy.getHealth() < enemy.getMaxHealth() * 0.35 && enemy.canUseSpecial()) {
            return enemy.specialAttack(player);
        }

        int roll = random.nextInt(100);
        if (roll < 60) {
            return enemy.attack(player);
        } else if (roll < 85) {
            return enemy.canUseSpecial() ? enemy.specialAttack(player) : enemy.attack(player);
        } else {
            return enemy.defend();
        }
    }

    // ---------- Game state ----------
    public boolean isOver() {
        return !player.isAlive() || !enemy.isAlive();
    }

    public boolean playerWon() {
        return player.isAlive() && !enemy.isAlive();
    }
}
