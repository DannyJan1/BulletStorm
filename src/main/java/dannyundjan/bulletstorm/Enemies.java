package dannyundjan.bulletstorm;

import static com.almasb.fxgl.dsl.FXGL.*;
import com.almasb.fxgl.entity.Entity;
import java.util.List;
import java.util.Random;

/**
 * Kümmert sich NUR noch um das KI-Hordenverhalten (Bewegung & Abstoßung).
 */
public class Enemies {

    private final MainSettings mainSettings;
    private final WaveManager waveManager;
    private final Random random = new Random();

    public Enemies(MainSettings mainSettings) {
        this.mainSettings = mainSettings;
        this.waveManager = new WaveManager(mainSettings); // Startet den Wellen-Manager intern
    }

    public void startSpawner() {
        waveManager.start();
    }

    public void updateMovement() {
        Entity player = mainSettings.getPlayer();
        if (player == null) return;

        List<Entity> aktuelleZombies = getGameWorld().getEntitiesByType(MainSettings.Type.ZOMBIE);
        double speed = waveManager.getZombieBasisGeschwindigkeit();

        // 1. BEWEGUNG UND ABSTOẞUNG (Eure Horden-KI)
        for (Entity zombieA : aktuelleZombies) {
            double zuSpielerX = player.getCenter().getX() - zombieA.getCenter().getX();
            double zuSpielerY = player.getCenter().getY() - zombieA.getCenter().getY();
            double distanzZuSpieler = Math.sqrt(zuSpielerX * zuSpielerX + zuSpielerY * zuSpielerY);

            double bewegungX = distanzZuSpieler > 0 ? (zuSpielerX / distanzZuSpieler) * speed : 0;
            double bewegungY = distanzZuSpieler > 0 ? (zuSpielerY / distanzZuSpieler) * speed : 0;

            // Separation (Abstoßung)
            for (Entity zombieB : aktuelleZombies) {
                if (zombieA == zombieB) continue;

                if (zombieA.isColliding(zombieB)) {
                    double dx = zombieA.getX() - zombieB.getX();
                    double dy = zombieA.getY() - zombieB.getY();
                    double abstand = Math.sqrt(dx * dx + dy * dy);

                    if (abstand == 0) {
                        dx = random.nextDouble() - 0.5;
                        dy = random.nextDouble() - 0.5;
                        abstand = Math.sqrt(dx * dx + dy * dy);
                    }

                    double abstossStaerke = 0.8;
                    bewegungX += (dx / abstand) * abstossStaerke;
                    bewegungY += (dy / abstand) * abstossStaerke;
                }
            }

            zombieA.translateX(bewegungX);
            zombieA.translateY(bewegungY);
        }

        // 2. Wellen-Prüfung an die spezialisierte Klasse übergeben
        waveManager.pruefeWellenStatus();
    }

    // Interfaces für die UI werden einfach durchgereicht
    public int getAktuelleWelle() { return waveManager.getAktuelleWelle(); }
    public int getLebendeZombiesAnzahl() { return getGameWorld().getEntitiesByType(MainSettings.Type.ZOMBIE).size(); }
}