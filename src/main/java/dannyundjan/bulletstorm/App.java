package dannyundjan.bulletstorm;

import com.almasb.fxgl.app.GameApplication;
import com.almasb.fxgl.app.GameSettings;
import com.almasb.fxgl.dsl.FXGL;
import com.almasb.fxgl.dsl.components.KeepOnScreenComponent;
import com.almasb.fxgl.dsl.components.ProjectileComponent;
import com.almasb.fxgl.entity.Entity;
import com.almasb.fxgl.entity.SpawnData;
import com.almasb.fxgl.entity.components.IrremovableComponent;
import com.almasb.fxgl.time.TimerAction;
import javafx.geometry.Point2D;
import javafx.scene.input.KeyCode;
import javafx.scene.input.MouseButton;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

public class App extends GameApplication {

    public enum Type {
        PLAYER, BULLET, ENEMY
    }

    private Entity player;
    
    private int wave = 1;          
    private int enemiesToSpawn;    
    private int enemiesAlive = 0;  
    private TimerAction spawnTimer; 
    private boolean gameStarted = false; 

    @Override
    protected void initSettings(GameSettings settings) {
        settings.setWidth(1920);
        settings.setHeight(1080);
        settings.setFullScreenAllowed(true);
        settings.setFullScreenFromStart(true);
        settings.setTitle("BulletStorm - Square Edition");
        settings.setVersion("1.0");
    }

    @Override
    protected void initGame() {
        FXGL.getGameScene().setBackgroundColor(Color.web("#222222"));

        // Registriert unsere neue Gegner-Klasse beim Spiel
        FXGL.getGameWorld().addEntityFactory(new BulletStormFactory());

        // Spieler erstellen
        player = FXGL.entityBuilder()
                .type(Type.PLAYER)
                .at(960, 540)
                .viewWithBBox(new Rectangle(40, 40, Color.BLUE))
                .collidable() 
                .buildAndAttach();
    }

    @Override
    protected void onUpdate(double tpf) {
        if (!gameStarted) {
            gameStarted = true;
            startNextWave();
        }
    }

    private void startNextWave() {
        enemiesToSpawn = wave * 5; 
        enemiesAlive = 0;
        
        FXGL.getNotificationService().pushNotification("Welle " + wave + " beginnt! (" + enemiesToSpawn + " Gegner)");

        spawnTimer = FXGL.run(() -> {
            if (enemiesToSpawn > 0) {
                spawnEnemy();
                enemiesToSpawn--;
                enemiesAlive++;
            } else {
                spawnTimer.expire();
            }
        }, Duration.seconds(1.5));
    }

    private void spawnEnemy() {
        double randomX = Math.random() * 1700 + 100;
        double randomY = Math.random() * 900 + 100;

        // Nutzt jetzt die neue BulletStormFactory Klasse!
        FXGL.spawn("enemy", new SpawnData(randomX, randomY));
    }

    @Override
    protected void initInput() {
        double speed = 5.0;

        FXGL.onKey(KeyCode.W, () -> player.translateY(-speed));
        FXGL.onKey(KeyCode.S, () -> player.translateY(speed));
        FXGL.onKey(KeyCode.A, () -> player.translateX(-speed));
        FXGL.onKey(KeyCode.D, () -> player.translateX(speed));

        FXGL.onBtnDown(MouseButton.PRIMARY, () -> shoot());
    }

    private void shoot() {
        Point2D mousePos = FXGL.getInput().getMousePositionWorld();
        Point2D playerPos = player.getCenter();
        Point2D direction = mousePos.subtract(playerPos).normalize();

        double angle = Math.toDegrees(Math.atan2(direction.getY(), direction.getX()));

        Entity bullet = FXGL.entityBuilder()
                .type(Type.BULLET)
                .at(playerPos.subtract(10, 10))
                .viewWithBBox(new Rectangle(20, 10, Color.YELLOW))
                .collidable() 
                .with(new IrremovableComponent())
                .with(new ProjectileComponent(direction, 900)) 
                .buildAndAttach();

        bullet.setRotation(angle);
    }

    @Override
    protected void initPhysics() {
        // WICHTIG: Schaltet die Schwerkraft ab, damit Gegner nicht nach unten fallen!
        FXGL.getPhysicsWorld().setGravity(0, 0);

        // Kollision: Kugel trifft Gegner
        FXGL.onCollisionBegin(Type.BULLET, Type.ENEMY, (bullet, enemy) -> {
            bullet.removeFromWorld();
            enemy.removeFromWorld();
            enemiesAlive--; 

            if (enemiesToSpawn == 0 && enemiesAlive <= 0) {
                wave++; 
                FXGL.getNotificationService().pushNotification("Welle geschafft! Nächste Welle startet gleich...");
                FXGL.getGameTimer().runOnceAfter(this::startNextWave, Duration.seconds(3));
            }
        });

        // Kollision: Gegner trifft Spieler
        FXGL.onCollisionBegin(Type.ENEMY, Type.PLAYER, (enemy, p) -> {
            p.setPosition(960, 540); 
            enemy.removeFromWorld();
            enemiesAlive--;
            
            if (enemiesToSpawn == 0 && enemiesAlive <= 0) {
                wave++;
                FXGL.getNotificationService().pushNotification("Welle geschafft! Nächste Welle startet gleich...");
                FXGL.getGameTimer().runOnceAfter(this::startNextWave, Duration.seconds(3));
            }
        });
    }

    public static void main(String[] args) {
        launch(args);
    }
}