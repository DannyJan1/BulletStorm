package dannyundjan.bulletstorm;

// ===== FXGL-Imports =====
import static com.almasb.fxgl.dsl.FXGL.*;
import com.almasb.fxgl.entity.Entity;
import javafx.geometry.Point2D;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

/**
 * PHYSICS CONTROLLER - Kollisions-Manager.
 * Registriert alle Kollisionen zwischen Spiel-Objekten:
 * - Spieler <-> Zombie (Spieler nimmt Schaden)
 * - Kugel <-> Zombie (Zombie nimmt Schaden oder stirbt)
 * - Kugel <-> Wand (Kugel wird zerstört)
 */
public class PhysicsController {

    /**
     * Registriert alle Kollisionen, die im Spiel passieren können.
     * Wird einmalig beim Spielstart aufgerufen.
     */
    public static void registerCollisions(MainSettings app, UpgradeSystem upgrades,
                                           CurrencyManager currency, Enemies enemies,
                                           AnimationManager anim) {

        // === KOLLISION: SPIELER <-> ZOMBIE ===
        // Wenn der SpielER einen ZombieE berührt, bekommt der Spieler 1 Schaden
        onCollisionBegin(MainSettings.Type.PLAYER, MainSettings.Type.ZOMBIE, (p, zombie) -> {
            if (p.hasComponent(HealthComponent.class)) {
                HealthComponent hp = p.getComponent(HealthComponent.class);
                if (!hp.istTot()) hp.schadenZufuegen(1);  // 1 Schaden
            }
        });

        // === KOLLISION: KUGEL <-> ZOMBIE ===
        // Wenn eine Kugel einen Zombie trifft:
        onCollisionBegin(MainSettings.Type.BULLET, MainSettings.Type.ZOMBIE, (bullet, zombie) -> {
            // Piercing-Kugeln bleiben erhalten, sonst werden sie zerstört
            boolean piercing = bullet.hasComponent(BulletComponent.class)
                    && bullet.getComponent(BulletComponent.class).istPiercing();
            if (!piercing) bullet.removeFromWorld();  // Normale Kugel: entfernen

            // Leben des Zombies verringern (Waffenschaden abziehen)
            int aktuellesLeben = (Integer) zombie.getPropertyOptional("leben").orElse(1);
            aktuellesLeben -= upgrades.getWaffenSchaden();

            if (aktuellesLeben <= 0) {
                // === ZOMBIE STIRBT ===
                Point2D zPos = zombie.getPosition();
                anim.zombieTotAnimieren(zPos);  // Todes-Animation abspielen
                zombie.removeFromWorld();        // Zombie aus der Welt entfernen

                // 70% Chance auf 25 XP
                if (Math.random() < 0.7) {
                    currency.xpHinzufuegen(25);
                    anim.xpTextAnimieren(zPos);  // "+25 XP"-Text einblenden
                }
                enemies.zombieGetoetet();  // Dem Wellen-Manager Bescheid sagen
            } else {
                // === ZOMBIE ÜBERLEBT (aber verwundet) ===
                zombie.setProperty("leben", aktuellesLeben);  // Leben speichern
                // Zombie kurz dunkelrot färben (visuelles Feedback)
                if (!zombie.getViewComponent().getChildren().isEmpty()) {
                    Rectangle zView = (Rectangle) zombie.getViewComponent().getChildren().get(0);
                    zView.setFill(Color.DARKRED);
                    runOnce(() -> { if (zombie.isActive()) zView.setFill(Color.RED); }, Duration.seconds(0.1));
                }
            }
        });

        // === KOLLISION: KUGEL <-> WAND ===
        // Kugeln werden zerstört, wenn sie eine Wand treffen
        onCollisionBegin(MainSettings.Type.BULLET, MainSettings.Type.WALL, (bullet, wall) -> bullet.removeFromWorld());
    }
}
