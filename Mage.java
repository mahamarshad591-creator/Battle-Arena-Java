/** Mage: low health but powerful magic. Special = Fireball, or Heal when badly hurt. */
public class Mage extends Character {

    public Mage(String name) {
        super(name, 100, 13);
    }

    @Override
    public String specialAttack(Character target) {
        startCooldown();
        // If health is below 40%, the mage heals instead of attacking
        if (getHealth() < getMaxHealth() * 0.4) {
            int healed = heal(20);
            return getName() + " casts a healing spell and recovers " + healed + " health.";
        }
        int dealt = target.takeDamage(getAttackPower() * 2 + 4);
        return getName() + " casts a FIREBALL at " + target.getName() + " for " + dealt + " damage!";
    }

    @Override
    public String getDescription() {
        return "Health 100. Special: Fireball, or heals when health is low.";
    }
}
