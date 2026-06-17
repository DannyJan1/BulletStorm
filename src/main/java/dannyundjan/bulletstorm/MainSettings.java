package dannyundjan.bulletstorm;

import com.almasb.fxgl.app.GameApplication;
import com.almasb.fxgl.app.GameSettings;
import static com.almasb.fxgl.dsl.FXGL.*;
import com.almasb.fxgl.entity.Entity;
import javafx.scene.input.KeyCode;
import javafx.scene.input.MouseButton;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;
import java.util.Map;

/**
 * =========================================================================
 * [MAINSETTINGS - DER ZENTRALE DREH- UND ANGELPUNKT EURER ENGINE]
 * =========================================================================
 */
public class MainSettings extends GameApplication {

    public enum Type {
        PLAYER, ZOMBIE, BULLET
    }

    private Entity player;
    private Enemies enemiesManager;
    private UI uiManager; 

    public Entity getPlayer() {
        return player;
    }

    @Override
    protected void initSettings(GameSettings settings) {
        settings.setWidth(1920);
        settings.setHeight(1080);
        settings.setTitle("BulletStorm");
        settings.setVersion("0.1");
        settings.setFullScreenAllowed(true);
        settings.setFullScreenFromStart(true);
    }

    @Override
    protected void initInput() {
        double speed = 5.0;

        // Flüssige Tastatur-Bewegung für den Spieler
        onKey(KeyCode.D, () -> player.translateX(speed));
        onKey(KeyCode.A, () -> player.translateX(-speed));
        onKey(KeyCode.W, () -> player.translateY(-speed));
        onKey(KeyCode.S, () -> player.translateY(speed));

        // Schuss-Trigger bei Linksklick leitet den Befehl an die AttackComponent weiter
        onBtnDown(MouseButton.PRIMARY, () -> {
            if (player.hasComponent(AttackComponent.class)) {
                player.getComponent(AttackComponent.class).shoot();
            }
        });
    }

    @Override
    protected void initGameVars(Map<String, Object> vars) {
        vars.put("pixelsMoved", 0);
    }

    @Override
    protected void initGame() {
        // Spieler erstellen und mit allen spezialisierten Komponenten ausstatten
        player = entityBuilder()
                .type(Type.PLAYER)
                .at(1920 / 2.0 - 25, 1080 / 2.0 - 25)
                .viewWithBBox(new Rectangle(50, 50, Color.BLUE))
                .collidable()
                .with(new AttackComponent()) // Steuert Jans Schuss-Logik
                .with(new HealthComponent()) // Steuert eure 3 Leben und das Game Over
                .buildAndAttach();

        // Startet das Gegner- und Wellen-System
        enemiesManager = new Enemies(this);
        enemiesManager.startSpawner();
        
        // Aktiviert das Interface (UI)
        uiManager = new UI();
        
        runOnce(() -> {
            if (uiManager != null) uiManager.initUI();
        }, Duration.seconds(0.1));
    }

    @Override
    protected void initPhysics() {
        // KOLLISION 1: Ein Zombie erwischt den Spieler
        onCollisionBegin(Type.PLAYER, Type.ZOMBIE, (p, zombie) -> {
            // Der Zombie wird bei Berührung gelöscht (z.B. er explodiert oder löst sich auf)
            zombie.removeFromWorld(); 
            
            // Verringert die Leben des Spielers um 1 Punkt
            if (p.hasComponent(HealthComponent.class)) {
                p.getComponent(HealthComponent.class).schadenZufuegen(1);
            }
        });
        
        // KOLLISION 2: Jans Kugel trifft einen Zombie
        onCollisionBegin(Type.BULLET, Type.ZOMBIE, (bullet, zombie) -> {
            bullet.removeFromWorld(); 
            zombie.removeFromWorld(); 
        });
    }

    @Override
    protected void onUpdate(double tpf) {
        if (enemiesManager != null) {
            // Aktualisiert in jedem Frame die KI-Bewegungen der Zombie-Horde
            enemiesManager.updateMovement();
            
            // Sendet die aktuellen Daten live an die Bildschirmanzeige
            if (uiManager != null) {
                uiManager.updateUI(enemiesManager.getAktuelleWelle(), enemiesManager.getLebendeZombiesAnzahl());
            }
        }
    }

    public static void main(String[] args) {
        // Führt das Spiel direkt aus und beugt Fehlermeldungen in eurer IDE vor
        com.almasb.fxgl.app.GameApplication.launch(args);
    }
}