package dannyundjan.bulletstorm;

public class Player {
    private double x;
    private double y;
    private double speed;
    private int health;
    private int maxHealth;
    private int score;

    public Player(double startX, double startY) {
        this.x = startX;
        this.y = startY;
        this.speed = 4.0; 
        this.maxHealth = 100;
        this.health = maxHealth;
        this.score = 0;
    }

    public void move(double dx, double dy) {
        this.x += dx * speed;
        this.y += dy * speed;
    }

    // Getter und Setter
    public double getX() { return x; }
    public void setX(double x) { this.x = x; }
    public double getY() { return y; }
    public void setY(double y) { this.y = y; }
    public int getHealth() { return health; }
    public void setHealth(int health) { this.health = health; }
    public int getScore() { return score; }
    public void addScore(int points) { this.score += points; }
}