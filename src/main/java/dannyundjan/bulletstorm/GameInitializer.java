package dannyundjan.bulletstorm;

// ===== FXGL-Imports =====
import static com.almasb.fxgl.dsl.FXGL.*;
import com.almasb.fxgl.entity.Entity;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

/**
 * GAME INITIALIZER - Hilfsklasse zum Erstellen von Spiel-Objekten.
 * Trennt die Erstellung von der Hauptlogik, damit der Code übersichtlich bleibt.
 */
public class GameInitializer {

    /**
     * Erstellt den Spieler in der Bildschirmmitte.
     * Der Spieler ist ein blaues 50x50 Rechteck mit:
     * - Angriffs-Komponente (Schießen, Nachladen)
     * - Gesundheits-Komponente (Leben, Schaden nehmen)
     */
    public static Entity createPlayer(UpgradeSystem upgrades, MainSettings app) {
        return entityBuilder()
                .type(MainSettings.Type.PLAYER)                 // Typ: Spieler
                .at(1920 / 2.0 - 25, 1080 / 2.0 - 25)          // Startposition: Bildschirmmitte
                .viewWithBBox(new Rectangle(50, 50, Color.BLUE))// Optik: Blaues Quadrat (50x50)
                .collidable()                                   // Kollisionen erkennen
                .with(new AttackComponent(upgrades))            // Kann schießen
                .with(new HealthComponent(app, upgrades))       // Hat Leben
                .buildAndAttach();                              // Erstellen und zur Spielwelt hinzufügen
    }

    /**
     * Initialisiert die UI (Benutzeroberfläche) leicht verzögert.
     * Das kleine Delay (0,1 Sek.) stellt sicher, dass die Spielwelt bereit ist.
     */
    public static void initUIAsync(UI ui) {
        runOnce(() -> ui.initUI(), Duration.seconds(0.1));
    }
}
