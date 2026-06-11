package dannyundjan.bulletstorm;

import com.almasb.fxgl.app.GameApplication;
import com.almasb.fxgl.app.GameSettings;
import static com.almasb.fxgl.dsl.FXGL.*;
import com.almasb.fxgl.entity.Entity;
import com.almasb.fxgl.input.UserAction;
import javafx.scene.input.KeyCode;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;
import java.util.Map;

/**
 * =========================================================================
 * [HAUPTKLASSE - INITIALISIERT DIE NEUE 4-RICHTUNGEN-STEUERUNG]
 * =========================================================================
 */
public class MainSettings extends GameApplication {

    public enum Type {
        PLAYER, ZOMBIE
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
        // RECHTS (D)
        getInput().addAction(new UserAction("Move Right") {
            @Override
            protected void onAction() {
                player.setScaleX(1); // Normal ausrichten
                player.translateX(5);
                if (player.hasComponent(PlayerComponent.class)) {
                    player.getComponent(PlayerComponent.class).spieleLaufAnimationSeitwaerts();
                }
            }
            @Override
            protected void onActionEnd() {
                if (player.hasComponent(PlayerComponent.class)) {
                    player.getComponent(PlayerComponent.class).spieleIdleAnimation();
                }
            }
        }, KeyCode.D);

        // LINKS (A)
        getInput().addAction(new UserAction("Move Left") {
            @Override
            protected void onAction() {
                player.setScaleX(-1); // Grafik spiegeln
                player.translateX(-5);
                if (player.hasComponent(PlayerComponent.class)) {
                    player.getComponent(PlayerComponent.class).spieleLaufAnimationSeitwaerts();
                }
            }
            @Override
            protected void onActionEnd() {
                if (player.hasComponent(PlayerComponent.class)) {
                    player.getComponent(PlayerComponent.class).spieleIdleAnimation();
                }
            }
        }, KeyCode.A);

        // OBEN (W) -> Aktiviert die Rückenansicht
        getInput().addAction(new UserAction("Move Up") {
            @Override
            protected void onAction() {
                player.translateY(-5);
                if (player.hasComponent(PlayerComponent.class)) {
                    player.getComponent(PlayerComponent.class).spieleLaufAnimationOben();
                }
            }
            @Override
            protected void onActionEnd() {
                if (player.hasComponent(PlayerComponent.class)) {
                    player.getComponent(PlayerComponent.class).spieleIdleAnimation();
                }
            }
        }, KeyCode.W);

        // UNTEN (S) -> Aktiviert die Frontansicht
        getInput().addAction(new UserAction("Move Down") {
            @Override
            protected void onAction() {
                player.translateY(5);
                if (player.hasComponent(PlayerComponent.class)) {
                    player.getComponent(PlayerComponent.class).spieleLaufAnimationUnten();
                }
            }
            @Override
            protected void onActionEnd() {
                if (player.hasComponent(PlayerComponent.class)) {
                    player.getComponent(PlayerComponent.class).spieleIdleAnimation();
                }
            }
        }, KeyCode.S);
    }

    @Override
    protected void initGameVars(Map<String, Object> vars) {
        vars.put("pixelsMoved", 0);
    }

    @Override
    protected void initGame() {
        player = entityBuilder()
                .type(Type.PLAYER)
                .at(1920 / 2.0 - 50, 1080 / 2.0 - 50)
                // Die Hitbox passen wir leicht an die neue Grafikgröße an
                .viewWithBBox(new Rectangle(80, 80, Color.TRANSPARENT))
                .collidable()
                .with(new PlayerComponent())
                .buildAndAttach();

        enemiesManager = new Enemies(this);
        enemiesManager.startSpawner();
        
        uiManager = new UI();
        
        runOnce(() -> {
            uiManager.initUI();
        }, Duration.seconds(0.1));
    }

    @Override
    protected void initPhysics() {
        onCollisionBegin(Type.PLAYER, Type.ZOMBIE, (p, zombie) -> {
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
        launch(args);
    }
}