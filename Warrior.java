/** Warrior: strong and tough. Special = Heavy Strike (big damage, but can miss). */
public class Warrior extends Character {

    public Warrior(String name) {
        super(name, 120, 14);
    }

    @Override
    public String specialAttack(Character target) {
        startCooldown();
        if (random.nextInt(100) < 25) {   // 25% chance to miss
            return getName() + " swings a Heavy Strike but misses!";
        }
        int dealt = target.takeDamage(getAttackPower() * 2);
        return getName() + " lands a HEAVY STRIKE on " + target.getName() + " for " + dealt + " damage!";
    }

    @Override
    public String getDescription() {
        return "Health 120. Special: Heavy Strike, double damage but can miss.";
    }
}
