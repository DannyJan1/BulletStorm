package dannyundjan.bulletstorm;

import com.almasb.fxgl.app.GameApplication;
import com.almasb.fxgl.app.GameSettings;
import static com.almasb.fxgl.dsl.FXGL.*;
import com.almasb.fxgl.entity.Entity;
import dannyundjan.bulletstorm.Enemies;
import javafx.scene.input.KeyCode;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import java.util.Map;

public class MainSettings extends GameApplication {

    // Definition der Typen für Kollisionen und KI
    public enum Type {
        PLAYER, ZOMBIE
    }

    private Entity player;
    private Enemies enemiesManager;

    // Getter-Methode für die Enemies-Klasse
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
        // Spieler erstellen mit dem korrekten Typ PLAYER und Kollisionsbox (.viewWithBBox)
        player = entityBuilder()
                .type(Type.PLAYER)
                .at(1920 / 2.0 - 12.5, 1080 / 2.0 - 12.5) // Startet genau in der Bildschirmmitte
                .viewWithBBox(new Rectangle(25, 25, Color.BLUE))
                .collidable()
                .buildAndAttach();

        // Hier wird der Zombie-Manager korrekt gestartet
        enemiesManager = new Enemies(this);
        enemiesManager.startSpawner();
    }

    @Override
    protected void initPhysics() {
        // Wenn ein Zombie den Spieler berührt, verschwindet er
        onCollisionBegin(Type.PLAYER, Type.ZOMBIE, (p, zombie) -> {
            zombie.removeFromWorld();
        });
    }

    @Override
    protected void onUpdate(double tpf) {
        // Ruft die Bewegung der Zombies in deiner Enemies-Klasse auf
        if (enemiesManager != null) {
            enemiesManager.updateMovement();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
