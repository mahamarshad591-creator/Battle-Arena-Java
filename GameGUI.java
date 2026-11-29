import javax.swing.*;
import java.awt.*;

/**
 * GameGUI builds the window using Java Swing.
 * It has two screens: the selection screen and the battle screen.
 * CardLayout is used to switch between them.
 */
public class GameGUI extends JFrame {

    private CardLayout cards = new CardLayout();
    private JPanel mainPanel = new JPanel(cards);

    // Battle screen components
    private JLabel playerLabel = new JLabel();
    private JLabel enemyLabel = new JLabel();
    private JProgressBar playerBar = new JProgressBar();
    private JProgressBar enemyBar = new JProgressBar();
    private JTextArea battleLog = new JTextArea();
    private JButton attackButton = new JButton("Attack");
    private JButton specialButton = new JButton("Special Attack");
    private JButton defendButton = new JButton("Defend");

    private Battle battle;

    public GameGUI() {
        setTitle("Battle Arena");
        setSize(620, 480);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        mainPanel.add(buildSelectionScreen(), "select");
        mainPanel.add(buildBattleScreen(), "battle");
        add(mainPanel);
        cards.show(mainPanel, "select");
    }

    // ---------------- Screen 1: choose a character ----------------
    private JPanel buildSelectionScreen() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("BATTLE ARENA", SwingConstants.CENTER);
        title.setFont(new Font("Serif", Font.BOLD, 30));
        JLabel sub = new JLabel("Choose your fighter", SwingConstants.CENTER);
        sub.setFont(new Font("Serif", Font.PLAIN, 16));

        JPanel top = new JPanel(new GridLayout(2, 1));
        top.add(title);
        top.add(sub);
        panel.add(top, BorderLayout.NORTH);

        JPanel choices = new JPanel(new GridLayout(3, 1, 10, 10));
        choices.add(makeChoice("Warrior", new Warrior("Warrior")));
        choices.add(makeChoice("Mage", new Mage("Mage")));
        choices.add(makeChoice("Archer", new Archer("Archer")));
        panel.add(choices, BorderLayout.CENTER);

        return panel;
    }

    private JPanel makeChoice(String text, Character sample) {
        JPanel row = new JPanel(new BorderLayout(10, 0));
        JButton button = new JButton(text);
        button.setFont(new Font("Serif", Font.BOLD, 18));
        button.setPreferredSize(new Dimension(140, 60));
        JLabel description = new JLabel(sample.getDescription());   // POLYMORPHISM again

        // Event handling: what happens when the button is clicked
        button.addActionListener(e -> startBattle(text));

        row.add(button, BorderLayout.WEST);
        row.add(description, BorderLayout.CENTER);
        return row;
    }

    // ---------------- Screen 2: the battle ----------------
    private JPanel buildBattleScreen() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Top: both fighters and their health bars
        JPanel top = new JPanel(new GridLayout(1, 2, 20, 0));
        top.add(makeFighterPanel(playerLabel, playerBar));
        top.add(makeFighterPanel(enemyLabel, enemyBar));
        panel.add(top, BorderLayout.NORTH);

        // Middle: battle log
        battleLog.setEditable(false);
        battleLog.setLineWrap(true);
        battleLog.setWrapStyleWord(true);
        panel.add(new JScrollPane(battleLog), BorderLayout.CENTER);

        // Bottom: action buttons
        JPanel buttons = new JPanel(new GridLayout(1, 3, 10, 0));
        buttons.add(attackButton);
        buttons.add(specialButton);
        buttons.add(defendButton);
        panel.add(buttons, BorderLayout.SOUTH);

        attackButton.addActionListener(e -> takeTurn(battle.playerAttack()));
        specialButton.addActionListener(e -> takeTurn(battle.playerSpecial()));
        defendButton.addActionListener(e -> takeTurn(battle.playerDefend()));

        return panel;
    }

    private JPanel makeFighterPanel(JLabel label, JProgressBar bar) {
        JPanel p = new JPanel(new GridLayout(2, 1, 0, 5));
        label.setFont(new Font("Serif", Font.BOLD, 16));
        bar.setStringPainted(true);
        bar.setForeground(new Color(46, 160, 67));
        p.add(label);
        p.add(bar);
        return p;
    }

    // ---------------- Game flow ----------------
    private void startBattle(String choice) {
        Character player = createCharacter(choice, "You (" + choice + ")");

        // The computer picks a random opponent
        String[] types = {"Warrior", "Mage", "Archer"};
        String enemyType = types[new java.util.Random().nextInt(3)];
        Character enemy = createCharacter(enemyType, "Enemy " + enemyType);

        battle = new Battle(player, enemy);
        battleLog.setText("The battle begins! " + player.getName() + " vs " + enemy.getName() + "\n");
        refresh();
        cards.show(mainPanel, "battle");
    }

    /** Creates the right subclass. The rest of the code only sees "Character". */
    private Character createCharacter(String type, String name) {
        if (type.equals("Warrior")) return new Warrior(name);
        if (type.equals("Mage")) return new Mage(name);
        return new Archer(name);
    }

    /** Called after the player picks an action. */
    private void takeTurn(String playerMessage) {
        log(playerMessage);
        refresh();

        if (battle.isOver()) {
            endGame();
            return;
        }

        // Disable buttons while the computer "thinks", then play its turn after a short delay
        setButtonsEnabled(false);
        Timer timer = new Timer(900, e -> {
            log(battle.enemyTurn());
            refresh();
            if (battle.isOver()) {
                endGame();
            }
        });
        timer.setRepeats(false);
        timer.start();
    }

    /** Updates labels, health bars and button states. */
    private void refresh() {
        Character p = battle.getPlayer();
        Character e = battle.getEnemy();

        playerLabel.setText(p.getName());
        enemyLabel.setText(e.getName());

        playerBar.setMaximum(p.getMaxHealth());
        playerBar.setValue(p.getHealth());
        playerBar.setString(p.getHealth() + " / " + p.getMaxHealth());

        enemyBar.setMaximum(e.getMaxHealth());
        enemyBar.setValue(e.getHealth());
        enemyBar.setString(e.getHealth() + " / " + e.getMaxHealth());

        if (!battle.isOver()) {
            setButtonsEnabled(true);
        }
    }

    private void setButtonsEnabled(boolean enabled) {
        attackButton.setEnabled(enabled);
        defendButton.setEnabled(enabled);
        boolean ready = battle != null && battle.getPlayer().canUseSpecial();
        specialButton.setEnabled(enabled && ready);
        specialButton.setText(ready || battle == null ? "Special Attack" : "Special (recharging)");
    }

    private void log(String message) {
        battleLog.append(message + "\n");
        battleLog.setCaretPosition(battleLog.getDocument().getLength());
    }

    private void endGame() {
        setButtonsEnabled(false);
        attackButton.setEnabled(false);
        defendButton.setEnabled(false);
        specialButton.setEnabled(false);

        String result = battle.playerWon() ? "You win! Congratulations!" : "You lost. Better luck next time!";
        log(result);

        Object[] options = {"Play Again", "Exit"};
        int choice = JOptionPane.showOptionDialog(this, result, "Game Over",
                JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE, null, options, options[0]);

        if (choice == 0) {
            cards.show(mainPanel, "select");
        } else {
            System.exit(0);
        }
    }
}
