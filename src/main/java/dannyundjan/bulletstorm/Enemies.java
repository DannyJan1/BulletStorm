package dannyundjan.bulletstorm;

import static com.almasb.fxgl.dsl.FXGL.*;
import com.almasb.fxgl.entity.Entity;
import com.almasb.fxgl.time.TimerAction;
import javafx.geometry.Point2D;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;
import java.util.List;

public class Enemies {

    private final MainSettings mainApp;
    private final WaveManager waveManager;
    private TimerAction spawnerTimer = null;

    public Enemies(MainSettings mainApp) {
        this.mainApp     = mainApp;
        this.waveManager = new WaveManager();
    }

    public void startSpawner() {
        if (spawnerTimer != null) {
            spawnerTimer.expire();
        }

        spawnerTimer = run(() -> {
            if (waveManager.darfZombieSpawnen()) {
                spawnZombie();
                waveManager.zombieWurdeGespawnt();
            }
        }, Duration.seconds(0.6));
    }

    private void spawnZombie() {
        double x, y;
        int seite = (int) (Math.random() * 4);
        switch (seite) {
            case 0: x = -40;  y = Math.random() * 1080;        break;
            case 1: x = 1960; y = Math.random() * 1080;        break;
            case 2: x = Math.random() * 1920; y = -40;         break;
            default: x = Math.random() * 1920; y = 1120;       break;
        }

        entityBuilder()
                .type(MainSettings.Type.ZOMBIE)
                .at(x, y)
                .viewWithBBox(new Rectangle(40, 40, Color.RED))
                .collidable()
                .buildAndAttach()
                .setProperty("leben", waveManager.getAktuelleWelle());
    }

    public void updateMovement() {
        Entity player = mainApp.getPlayer();
        if (player == null || !player.isActive()) return;

        List<Entity> zombies = getGameWorld().getEntitiesByType(MainSettings.Type.ZOMBIE);
        if (zombies.isEmpty()) return;

        Point2D playerPos = player.getPosition();
        double geschwindigkeit = Math.min(1.8 + (waveManager.getAktuelleWelle() * 0.15), 5.0);

        for (Entity zombie : zombies) {
            Point2D richtung = playerPos.subtract(zombie.getPosition()).normalize();
            zombie.translate(richtung.multiply(geschwindigkeit));
        }

        for (int i = 0; i < zombies.size(); i++) {
            for (int j = i + 1; j < zombies.size(); j++) {
                Entity a = zombies.get(i);
                Entity b = zombies.get(j);
                double dist = a.distance(b);
                if (dist < 44.0 && dist > 0.5) {
                    Point2D weg = a.getPosition().subtract(b.getPosition()).normalize();
                    double staerke = (1.0 - (dist / 44.0)) * 2.0;
                    a.translate(weg.multiply(staerke));
                    b.translate(weg.multiply(-staerke));
                }
            }
        }
    }

    public void pruefeWelle() {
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
        if (spawnerTimer != null) {
            spawnerTimer.expire();
            spawnerTimer = null;
        }
        waveManager.reset();
    }
}
