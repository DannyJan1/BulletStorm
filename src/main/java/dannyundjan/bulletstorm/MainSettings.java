package dannyundjan.bulletstorm;

import com.almasb.fxgl.app.GameApplication;
import com.almasb.fxgl.app.GameSettings;
import static com.almasb.fxgl.dsl.FXGL.*;
import com.almasb.fxgl.entity.Entity;
import javafx.scene.input.KeyCode;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;
import java.util.Map;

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
        onKey(KeyCode.D, () -> {
            player.translateX(5);
            inc("pixelsMoved", +5);
        });
        onKey(KeyCode.A, () -> {
            player.translateX(-5);
            inc("pixelsMoved", -5);
        });
        onKey(KeyCode.W, () -> {
            player.translateY(-5);
            inc("pixelsMoved", -5);
        });
        onKey(KeyCode.S, () -> {
            player.translateY(5);
            inc("pixelsMoved", +5);
        });
    }

    @Override
    protected void initGameVars(Map<String, Object> vars) {
        vars.put("pixelsMoved", 0);
    }

    @Override
    protected void initGame() {
        // Spieler erstellen
        player = entityBuilder()
                .type(Type.PLAYER)
                .at(1920 / 2.0 - 12.5, 1080 / 2.0 - 12.5)
                .viewWithBBox(new Rectangle(25, 25, Color.BLUE))
                .collidable()
                .buildAndAttach();

        // Zombie-Manager starten
        enemiesManager = new Enemies(this);
        enemiesManager.startSpawner();
        
        // UI-Manager instanziieren
        uiManager = new UI();
        
        // BEHEBUNG: Warte 0.1 Sekunden, damit FXGL die Spielwelt zuerst zeichnet.
        // Dadurch liegt die UI danach garantiert "über" den Zombies und dem Hintergrund.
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