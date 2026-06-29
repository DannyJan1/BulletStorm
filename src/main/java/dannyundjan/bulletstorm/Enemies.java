package dannyundjan.bulletstorm;

// ===== FXGL-Imports =====
import static com.almasb.fxgl.dsl.FXGL.*;
import com.almasb.fxgl.entity.Entity;
import com.almasb.fxgl.time.TimerAction;
import javafx.geometry.Point2D;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;
import java.util.List;

/**
 * ENEMIES - Gegner-Manager.
 * Kümmert sich darum, Zombies zu spawnen, zu bewegen und Wellen zu verwalten.
 */
public class Enemies {

    private final MainSettings mainApp;       // Referenz zur Hauptklasse
    private final WaveManager waveManager;    // Verwaltet die Wellen-Logik
    private TimerAction spawnerTimer = null;  // Timer, der regelmäßig Zombies spawnen lässt

    public Enemies(MainSettings mainApp) {
        this.mainApp     = mainApp;
        this.waveManager = new WaveManager();
    }

    /**
     * Startet den Spawn-Timer.
     * Alle 0,6 Sekunden wird versucht, einen Zombie zu spawnen.
     */
    public void startSpawner() {
        if (spawnerTimer != null) {
            spawnerTimer.expire();  // Alten Timer löschen
        }

        spawnerTimer = run(() -> {
            if (waveManager.darfZombieSpawnen()) {  // Darf ein Zombie erscheinen?
                spawnZombie();
                waveManager.zombieWurdeGespawnt();   // Einen hochzählen
            }
        }, Duration.seconds(0.6));  // Alle 0,6 Sekunden
    }

    /**
     * Erstellt einen Zombie an einer zufälligen Kante des Bildschirms.
     * Zombies sind rote 40x40 Quadrate und haben soviel Leben wie die aktuelle Wellennummer.
     */
    private void spawnZombie() {
        double x, y;
        int seite = (int) (Math.random() * 4);  // Zufällige Seite: 0=links, 1=rechts, 2=oben, 3=unten
        switch (seite) {
            case 0: x = -40;  y = Math.random() * 1080;        break;  // Links
            case 1: x = 1960; y = Math.random() * 1080;        break;  // Rechts
            case 2: x = Math.random() * 1920; y = -40;         break;  // Oben
            default: x = Math.random() * 1920; y = 1120;       break;  // Unten
        }

        entityBuilder()
                .type(MainSettings.Type.ZOMBIE)                          // Typ: Zombie
                .at(x, y)                                                 // Position
                .viewWithBBox(new Rectangle(40, 40, Color.RED))           // Optik: Rotes Quadrat
                .collidable()                                             // Kollisionen erkennen
                .buildAndAttach()                                         // Erstellen und zur Welt hinzufügen
                .setProperty("leben", waveManager.getAktuelleWelle());    // Leben = aktuelle Welle (höhere Welle = härtere Zombies)
    }

    /**
     * Bewegt alle Zombies auf den Spieler zu.
     * Außerdem wird verhindert, dass Zombies ineinander laufen (Abstoßung).
     */
    public void updateMovement() {
        Entity player = mainApp.getPlayer();
        if (player == null || !player.isActive()) return;

        List<Entity> zombies = getGameWorld().getEntitiesByType(MainSettings.Type.ZOMBIE);
        if (zombies.isEmpty()) return;

        Point2D playerPos = player.getPosition();
        // Geschwindigkeit: Basis 1.8 + 0.15 pro Welle (maximal 5.0)
        double geschwindigkeit = Math.min(1.8 + (waveManager.getAktuelleWelle() * 0.15), 5.0);

        // 1) Jeder Zombie bewegt sich auf den Spieler zu
        for (Entity zombie : zombies) {
            Point2D richtung = playerPos.subtract(zombie.getPosition()).normalize();
            zombie.translate(richtung.multiply(geschwindigkeit));
        }

        // 2) Zombies stoßen sich gegenseitig ab (damit sie nicht übereinander liegen)
        for (int i = 0; i < zombies.size(); i++) {
            for (int j = i + 1; j < zombies.size(); j++) {
                Entity a = zombies.get(i);
                Entity b = zombies.get(j);
                double dist = a.distance(b);
                if (dist < 44.0 && dist > 0.5) {  // Zu nah beieinander?
                    Point2D weg = a.getPosition().subtract(b.getPosition()).normalize();
                    double staerke = (1.0 - (dist / 44.0)) * 2.0;  // Je näher, desto stärker abstoßen
                    a.translate(weg.multiply(staerke));
                    b.translate(weg.multiply(-staerke));
                }
            }
        }
    }

    /**
     * Delegiert die Wellen-Logik an den WaveManager.
     */
    public void pruefeWelle() {
        waveManager.pruefeWellenLogik();
    }

    /**
     * Wird aufgerufen, wenn ein Zombie getötet wurde.
     */
    public void zombieGetoetet() {
        waveManager.zombieWurdeGetoetet();
    }

    public int getAktuelleWelle() {
        return waveManager.getAktuelleWelle();
    }

    public int getLebendeZombiesAnzahl() {
        return waveManager.getVerbleibendeZombies();
    }

    /**
     * Setzt alles zurück (für einen Neustart).
     */
    public void reset() {
        if (spawnerTimer != null) {
            spawnerTimer.expire();
            spawnerTimer = null;
        }
        waveManager.reset();
    }
}
