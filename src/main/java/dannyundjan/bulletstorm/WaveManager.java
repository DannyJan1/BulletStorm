package dannyundjan.bulletstorm;

import static com.almasb.fxgl.dsl.FXGL.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;
import java.util.Random;

/**
 * Verwaltet rein das mathematische Wellen-System und das Spawnen am Rand.
 */
public class WaveManager {

    private final MainSettings mainSettings;
    private final Random random = new Random();

    private int aktuelleWelle = 1;
    private int zombiesInDieseWelle = 5;
    private double zombieBasisGeschwindigkeit = 2.05;
    private boolean welleWirdGeladen = false;

    public WaveManager(MainSettings mainSettings) {
        this.mainSettings = mainSettings;
    }

    public void start() {
        spawnWelle();
    }

    private void spawnWelle() {
        welleWirdGeladen = false;
        for (int i = 0; i < zombiesInDieseWelle; i++) {
            spawnZombieOutside();
        }
    }

    private void spawnZombieOutside() {
        var player = mainSettings.getPlayer();
        if (player == null) return;

        double radius = random.nextInt(200) + 750; 
        double winkel = random.nextDouble() * 2 * Math.PI;

        double zombieX = player.getX() + Math.cos(winkel) * radius;
        double zombieY = player.getY() + Math.sin(winkel) * radius;

        // Sicherheits-Gürtel außerhalb des sichtbaren Bildschirms
        if (zombieX > 0 && zombieX < 1920 && zombieY > 0 && zombieY < 1080) {
            zombieX = random.nextBoolean() ? -100 : 2020;
        } else {
            if (zombieX < -100) zombieX = -100;
            if (zombieX > 2020) zombieX = 2020;
            if (zombieY < -100) zombieY = -100;
            if (zombieY > 1180) zombieY = 1180;
        }

        entityBuilder()
                .type(MainSettings.Type.ZOMBIE)
                .at(zombieX, zombieY)
                .viewWithBBox(new Rectangle(30, 30, Color.RED))
                .collidable()
                .buildAndAttach();
    }

    public void pruefeWellenStatus() {
        int lebendeZombies = getGameWorld().getEntitiesByType(MainSettings.Type.ZOMBIE).size();

        if (lebendeZombies == 0 && !welleWirdGeladen) {
            welleWirdGeladen = true;
            aktuelleWelle++;
            
            zombiesInDieseWelle = 5 + (int)Math.floor((aktuelleWelle - 1) * 1.5);
            
            double maxSpeed = 5.2; 
            if (zombieBasisGeschwindigkeit < maxSpeed) {
                zombieBasisGeschwindigkeit *= 1.05; 
                if (zombieBasisGeschwindigkeit > maxSpeed) zombieBasisGeschwindigkeit = maxSpeed;
            }
            
            runOnce(this::spawnWelle, Duration.seconds(2.5));
        }
    }

    // GETTER FÜR DIE UI
    public int getAktuelleWelle() { return aktuelleWelle; }
    public double getZombieBasisGeschwindigkeit() { return zombieBasisGeschwindigkeit; }
}