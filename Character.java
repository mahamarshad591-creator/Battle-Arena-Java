import java.util.Random;

/**
 * Character is an ABSTRACT class (Abstraction).
 * It holds everything that all fighters have in common.
 * Warrior, Mage and Archer extend it (Inheritance).
 */
public abstract class Character {

    // private fields = Encapsulation (other classes can only use getters/methods)
    private String name;
    private int health;
    private int maxHealth;
    private int attackPower;
    private boolean defending;
    private int specialCooldown;   // turns to wait before the special can be used again

    protected Random random = new Random();

    public Character(String name, int maxHealth, int attackPower) {
        this.name = name;
        this.maxHealth = maxHealth;
        this.health = maxHealth;
        this.attackPower = attackPower;
        this.defending = false;
        this.specialCooldown = 0;
    }

    // ---------- Getters ----------
    public String getName() { return name; }
    public int getHealth() { return health; }
    public int getMaxHealth() { return maxHealth; }
    public int getAttackPower() { return attackPower; }
    public boolean isAlive() { return health > 0; }
    public boolean canUseSpecial() { return specialCooldown == 0; }
    public int getSpecialCooldown() { return specialCooldown; }

    // ---------- Common actions ----------

    /** Normal attack: same for every character. */
    public String attack(Character target) {
        int damage = attackPower + random.nextInt(5);   // attackPower + 0 to 4
        int dealt = target.takeDamage(damage);
        return name + " attacks " + target.getName() + " and deals " + dealt + " damage.";
    }

    /** Defend: the next hit received will do half damage. */
    public String defend() {
        defending = true;
        return name + " raises their guard and will take less damage.";
    }

    /** Reduces health. Health can never go below 0 (protected by encapsulation). */
    public int takeDamage(int damage) {
        if (defending) {
            damage = damage / 2;
        }
        health -= damage;
        if (health < 0) {
            health = 0;
        }
        return damage;
    }

    /** Restores health. Health can never go above maxHealth. */
    public int heal(int amount) {
        int before = health;
        health += amount;
        if (health > maxHealth) {
            health = maxHealth;
        }
        return health - before;
    }

    /** Called at the start of this character's turn. */
    public void startTurn() {
        defending = false;
        if (specialCooldown > 0) {
            specialCooldown--;
        }
    }

    /** Subclasses call this after using their special attack. */
    protected void startCooldown() {
        specialCooldown = 2;
    }

    // ---------- Abstract method: every subclass MUST write its own version ----------
    // This is what makes POLYMORPHISM possible.
    public abstract String specialAttack(Character target);

    /** Short description shown on the selection screen. */
    public abstract String getDescription();
}
