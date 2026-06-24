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
        
        // Eigenes Hauptmenü aktivieren
        settings.setMainMenuEnabled(false); 
    }

    @Override
    protected void initInput() {
        double speed = 5.0;

        // Bewegung
        onKey(KeyCode.D, () -> player.translateX(speed));
        onKey(KeyCode.A, () -> player.translateX(-speed));
        onKey(KeyCode.W, () -> player.translateY(-speed));
        onKey(KeyCode.S, () -> player.translateY(speed));

        // Schießen
        onBtnDown(MouseButton.PRIMARY, () -> {
            if (player.hasComponent(AttackComponent.class)) {
                player.getComponent(AttackComponent.class).shoot();
            }
        });

        // ESC-Taste: Bereinigt alte Entities und öffnet das Hauptmenü sauber neu
        onKeyDown(KeyCode.ESCAPE, () -> {
            getGameWorld().getEntitiesByType(Type.ZOMBIE).forEach(Entity::removeFromWorld);
            getGameWorld().getEntitiesByType(Type.BULLET).forEach(Entity::removeFromWorld);
            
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
        player = entityBuilder()
                .type(Type.PLAYER)
                .at(1920 / 2.0 - 25, 1080 / 2.0 - 25)
                .viewWithBBox(new Rectangle(50, 50, Color.BLUE))
                .collidable()
                .with(new AttackComponent())
                .with(new HealthComponent())
                .buildAndAttach();

        enemiesManager = new Enemies(this);
        enemiesManager.startSpawner();
        
        uiManager = new UI();
        
        runOnce(() -> {
            if (uiManager != null) uiManager.initUI();
        }, Duration.seconds(0.1));

        // Startet das Spiel direkt pausiert mit dem Hauptmenü-Overlay
        runOnce(() -> {
            MainMenu hauptMenue = new MainMenu();
            hauptMenue.anzeigen();
        }, Duration.seconds(0.1));
    }

    @Override
    protected void initPhysics() {
        onCollisionBegin(Type.PLAYER, Type.ZOMBIE, (p, zombie) -> {
            zombie.removeFromWorld(); 
            if (p.hasComponent(HealthComponent.class)) {
                p.getComponent(HealthComponent.class).schadenZufuegen(1);
            }
        });
        
        onCollisionBegin(Type.BULLET, Type.ZOMBIE, (bullet, zombie) -> {
            bullet.removeFromWorld(); 
            zombie.removeFromWorld(); 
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