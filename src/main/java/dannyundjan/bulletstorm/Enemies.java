package dannyundjan.bulletstorm;

import static com.almasb.fxgl.dsl.FXGL.*;
import com.almasb.fxgl.entity.Entity;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;
import java.util.Random;

public class Enemies {

    private final MainSettings mainSettings;
    private final Random random = new Random();

    // Der Konstruktor übernimmt die korrekte Hauptklasse
    public Enemies(MainSettings mainSettings) {
        this.mainSettings = mainSettings;
    }

    // Startet den Timer für die Zombie-Wellen
    public void startSpawner() {
        run(() -> {
            int zombiesInDieseWelle = random.nextInt(4) + 3; // Zufällig 3 bis 6 Zombies
            for (int i = 0; i < zombiesInDieseWelle; i++) {
                spawnZombieNearPlayer();
            }
        }, Duration.seconds(5));
    }

    // Berechnet die Position und spawnt den Zombie
    private void spawnZombieNearPlayer() {
        Entity player = mainSettings.getPlayer();
        if (player == null) return;

        double radius = random.nextInt(300) + 400; // Zwischen 400 und 700 Pixel entfernt
        double winkel = random.nextDouble() * 2 * Math.PI;

        double zombieX = player.getX() + Math.cos(winkel) * radius;
        double zombieY = player.getY() + Math.sin(winkel) * radius;

        // Nutzt den EntityBuilder direkt mit der richtigen Kollisionsbox und Typ
        entityBuilder()
                .type(MainSettings.Type.ZOMBIE) // Verknüpft den Zombie mit dem Typ aus MainSettings
                .at(zombieX, zombieY)
                .viewWithBBox(new Rectangle(30, 30, Color.RED)) // Rotes Quadrat als Zombie
                .collidable() // Wichtig: Aktiviert die Kollision für die initPhysics()
                .buildAndAttach();
    }

    // Bewegt alle Zombies in Richtung des Spielers
    public void updateMovement() {
        Entity player = mainSettings.getPlayer();
        if (player == null) return;

        // Holt alle Zombies über den korrekten Enum-Typ aus MainSettings
        for (Entity zombie : getGameWorld().getEntitiesByType(MainSettings.Type.ZOMBIE)) {
            zombie.translateTowards(player.getCenter(), 2.0); // Geschwindigkeit: 2 Pixel pro Frame
        }
    }
}