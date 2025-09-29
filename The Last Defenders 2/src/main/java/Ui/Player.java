package Ui;

public class Player {
    // --- Attributes ---
    private String name;
    private int health;
    private int maxHealth;
    private int money;      // Main currency
    private int attack;
    private int influence;
    private int medicine;
    private int pos;     // board position
    private String color; // token color
    private boolean inQuarantine; // for quarantine mechanics

    // --- Constructor ---
    public Player(String name, String color) {
        this.name = name;
        this.maxHealth = 1500;
        this.health = maxHealth;
        this.money = 0;
        this.attack = 100;
        this.influence = 0;
        this.medicine = 0;
        this.pos = 0;
        this.color = color;
        this.inQuarantine = false;
    }

    // --- Getters ---
    public String getName() { return name; }
    public int getHealth() { return health; }
    public int getMaxHealth() { return maxHealth; }
    public int getMoney() { return money; }
    public int getAttack() { return attack; }
    public int getInfluence() { return influence; }
    public int getMedicine() { return medicine; }
    public int getPos() { return pos; }
    public String getColor() { return color; }
    public boolean isInQuarantine() { return inQuarantine; }

    // --- Setters ---
    public void setName(String name) { this.name = name; }
    public void setMoney(int money) { this.money = Math.max(0, money); }
    public void setAttack(int attack) { this.attack = Math.max(0, attack); }
    public void setInfluence(int influence) { this.influence = Math.max(0, influence); }
    public void setMedicine(int medicine) { this.medicine = Math.max(0, medicine); }
    public void setPos(int pos) { this.pos = Math.max(0, pos); }
    public void setColor(String color) { this.color = color; }
    public void setInQuarantine(boolean inQuarantine) { this.inQuarantine = inQuarantine; }

    // --- Game logic ---
    public void takeDamage(int damage) {
        this.health -= damage;
        if (this.health < 0) this.health = 0;
    }

    public void heal(int amount) {
        this.health += amount;
        if (this.health > this.maxHealth) this.health = this.maxHealth;
    }
    
    public void increaseMaxHealth(int amount) {
        this.maxHealth += amount;
        this.health += amount; // Also increase current health
    }

    public void addMoney(int amount) { this.money += amount; }
    public void spendMoney(int amount) { this.money = Math.max(0, this.money - amount); }
    public void increaseAttack(int amount) { this.attack += amount; }
    public void increaseInfluence(int amount) { this.influence += amount; }

    public void addMedicine(int amount) {
        this.medicine += amount;
    }

    public boolean useMedicine() {
        if (this.medicine > 0) {
            this.heal(50); // Standard rate: 1 medicine = 50 health
            this.medicine--;
            return true;
        } else {
            System.out.println(name + " has no medicine!");
            return false;
        }
    }

    public void attackPlayer(Player target) {
        target.takeDamage(this.attack);
    }

    @Override
    public String toString() {
        return "Player{" +
                "name='" + name + '\'' +
                ", health=" + health + "/" + maxHealth +
                ", money=" + money +
                ", attack=" + attack +
                ", influence=" + influence +
                ", medicine=" + medicine +
                ", pos=" + pos +
                ", color=" + color +
                '}';
    }
}
