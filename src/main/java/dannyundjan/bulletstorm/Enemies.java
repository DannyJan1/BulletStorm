package dannyundjan.bulletstorm;

import static com.almasb.fxgl.dsl.FXGL.*;
import com.almasb.fxgl.entity.Entity;
import javafx.geometry.Point2D;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;
import java.util.List;

public class Enemies {

    private final MainSettings mainApp;
    private final WaveManager waveManager;

    public Enemies(MainSettings mainApp) {
        this.mainApp = mainApp;
        this.waveManager = new WaveManager();
    }

    public void startSpawner() {
        run(() -> {
            if (waveManager.darfZombieSpawnen()) {
                spawnZombie();
                waveManager.zombieWurdeGespawnt();
            }
        }, Duration.seconds(0.6));
    }

    private void spawnZombie() {
        double x = Math.random() > 0.5 ? -40 : 1960;
        double y = Math.random() * 1080;

        int gegnerLeben = waveManager.getAktuelleWelle();

        entityBuilder()
                .type(MainSettings.Type.ZOMBIE)
                .at(x, y)
                // TIPP: Wenn du Grafiken hast, tauschst du das Rectangle einfach gegen texture("bild.png") aus!
                .viewWithBBox(new Rectangle(40, 40, Color.RED))
                .collidable()
                // Hier wird jetzt die allgemeine EnemyComponent angehängt:
                .with(new EnemyComponent())
                .buildAndAttach()
                .setProperty("leben", gegnerLeben);
    }

    public void updateMovement() {
        Entity player = mainApp.getPlayer();
        if (player == null) return;

        Point2D playerPos = player.getPosition();
        List<Entity> zombies = getGameWorld().getEntitiesByType(MainSettings.Type.ZOMBIE);

        for (Entity zombie : zombies) {
            Point2D zombiePos = zombie.getPosition();
            Point2D richtung = playerPos.subtract(zombiePos).normalize();
            
            double geschwindigkeit = 1.8 + (waveManager.getAktuelleWelle() * 0.15);
            zombie.translate(richtung.multiply(geschwindigkeit));
        }

        waveManager.pruefeWellenLogik();
    }

    public void zombieGetoetet() {
        waveManager.zombieWurdeGetoetet();
    }

    public int getAktuelleWelle() {
        return waveManager.getAktuelleWelle();
    }

    public int getLebendeZombiesAnzahl() {
        return waveManager.getVerbleibendeZombies();
    }

    public void reset() {
        waveManager.reset();
    }
}