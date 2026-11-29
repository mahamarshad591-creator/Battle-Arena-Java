/** Archer: balanced and fast. Special = Aimed Shot with a chance of a critical hit. */
public class Archer extends Character {

    public Archer(String name) {
        super(name, 100, 13);
    }

    @Override
    public String specialAttack(Character target) {
        startCooldown();
        int damage = getAttackPower() + 6;
        if (random.nextInt(100) < 40) {   // 40% chance of critical hit
            int dealt = target.takeDamage(damage * 2);
            return getName() + " fires a CRITICAL SHOT at " + target.getName() + " for " + dealt + " damage!";
        }
        int dealt = target.takeDamage(damage);
        return getName() + " fires an aimed shot at " + target.getName() + " for " + dealt + " damage.";
    }

    @Override
    public String getDescription() {
        return "Health 100. Special: Aimed Shot, 40% chance of a critical hit.";
    }
}
