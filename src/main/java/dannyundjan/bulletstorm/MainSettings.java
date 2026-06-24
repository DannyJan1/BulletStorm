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
    
    // Verhindert, dass das Hauptmenü beim In-Game-Reset ungewollt aufploppt
    private boolean istErsterStart = true;

    public Entity getPlayer() {
        return player;
    }

    public Enemies getEnemiesManager() {
        return enemiesManager;
    }

    @Override
    protected void initSettings(GameSettings settings) {
        settings.setWidth(1920);
        settings.setHeight(1080);
        settings.setTitle("BulletStorm");
        settings.setVersion("0.1");
        settings.setFullScreenAllowed(true);
        settings.setFullScreenFromStart(true);
        
        // FXGL-eigene Menüs ausschalten
        settings.setMainMenuEnabled(false); 
        settings.setGameMenuEnabled(false);
    }

    @Override
    protected void initInput() {
        double speed = 5.0;

        // Bewegung des Spielers
        onKey(KeyCode.D, () -> {
            if (player != null && player.isActive()) player.translateX(speed);
        });
        onKey(KeyCode.A, () -> {
            if (player != null && player.isActive()) player.translateX(-speed);
        });
        onKey(KeyCode.W, () -> {
            if (player != null && player.isActive()) player.translateY(-speed);
        });
        onKey(KeyCode.S, () -> {
            if (player != null && player.isActive()) player.translateY(speed);
        });

        // Schießen über die linke Maustaste
        onBtnDown(MouseButton.PRIMARY, () -> {
            if (player != null && player.isActive() && player.hasComponent(AttackComponent.class)) {
                player.getComponent(AttackComponent.class).shoot();
            }
        });

        // ESC-Taste öffnet euer Hauptmenü
        onKeyDown(KeyCode.ESCAPE, () -> {
            MainMenu hauptMenue = new MainMenu();
            hauptMenue.anzeigen();
        });
    }

    @Override
    protected void initGameVars(Map<String, Object> vars) {
        vars.put("pixelsMoved", 0);
    }

    @Override
    protected void initGame() {
        // Spieler erstellen mit Übergabe der MainSettings an die HealthComponent
        player = entityBuilder()
                .type(Type.PLAYER)
                .at(1920 / 2.0 - 25, 1080 / 2.0 - 25)
                .viewWithBBox(new Rectangle(50, 50, Color.BLUE))
                .collidable()
                .with(new AttackComponent())
                .with(new HealthComponent(this)) // ANGEPASST
                .buildAndAttach();

        // Manager initialisieren
        enemiesManager = new Enemies(this);
        enemiesManager.startSpawner();
        
        uiManager = new UI();
        
        // UI leicht verzögert laden
        runOnce(() -> {
            if (uiManager != null) uiManager.initUI();
        }, Duration.seconds(0.1));

        if (istErsterStart) {
            istErsterStart = false; 
            MainMenu hauptMenue = new MainMenu();
            hauptMenue.anzeigen();
        }
    }

    public void spielZuruecksetzen() { // Behebt den Fehler aus ehemals image_dd649e.png
        // 1. Alle Zombies und Kugeln löschen
        getGameWorld().getEntitiesByType(Type.ZOMBIE).forEach(Entity::removeFromWorld);
        getGameWorld().getEntitiesByType(Type.BULLET).forEach(Entity::removeFromWorld);

        // 2. Den Enemies-Manager komplett zurücksetzen
        if (enemiesManager != null) {
            enemiesManager.reset();
        }

        // 3. Spieler neu erstellen, falls er gelöscht wurde, oder Werte resetten
        if (player == null || !player.isActive()) {
            player = entityBuilder()
                    .type(Type.PLAYER)
                    .at(1920 / 2.0 - 25, 1080 / 2.0 - 25)
                    .viewWithBBox(new Rectangle(50, 50, Color.BLUE))
                    .collidable()
                    .with(new AttackComponent())
                    .with(new HealthComponent(this))
                    .buildAndAttach();
        } else {
            player.setPosition(1920 / 2.0 - 25, 1080 / 2.0 - 25);
            if (player.hasComponent(HealthComponent.class)) {
                player.getComponent(HealthComponent.class).setLeben(3); // FIX: Nutzt jetzt setLeben
            }
        }
    }

    @Override
    protected void initPhysics() {
        onCollisionBegin(Type.PLAYER, Type.ZOMBIE, (p, zombie) -> {
            if (p.hasComponent(HealthComponent.class)) {
                p.getComponent(HealthComponent.class).schadenZufuegen(1);
            }
        });
        
        onCollisionBegin(Type.BULLET, Type.ZOMBIE, (bullet, zombie) -> {
            bullet.removeFromWorld(); 
            
            int aktuellesLeben = (Integer) zombie.getPropertyOptional("leben").orElse(1);
            aktuellesLeben--; 
            
            if (aktuellesLeben <= 0) {
                zombie.removeFromWorld(); 
                if (enemiesManager != null) {
                    enemiesManager.zombieGetoetet();
                }
            } else {
                zombie.setProperty("leben", aktuellesLeben);
                
                zombie.getViewComponent().clearChildren();
                zombie.getViewComponent().addChild(new Rectangle(40, 40, Color.DARKRED));
                
                runOnce(() -> {
                    zombie.getViewComponent().clearChildren();
                    zombie.getViewComponent().addChild(new Rectangle(40, 40, Color.RED));
                }, Duration.seconds(0.1));
            }
        });
    }

    @Override
    protected void onUpdate(double tpf) {
        if (enemiesManager != null) {
            enemiesManager.updateMovement();
            if (uiManager != null) {
                uiManager.updateUI(enemiesManager.getAktuelleWelle(), enemiesManager.getLebendeZombiesAnzahl());
            }
        }
    }

    public static void main(String[] args) {
        com.almasb.fxgl.app.GameApplication.launch(args);
    }
}