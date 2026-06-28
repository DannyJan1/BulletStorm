package dannyundjan.bulletstorm;

import static com.almasb.fxgl.dsl.FXGL.*;
import com.almasb.fxgl.entity.Entity;
import javafx.geometry.Point2D;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

public class PhysicsController {

    public static void registerCollisions(MainSettings app, UpgradeSystem upgrades,
                                           CurrencyManager currency, Enemies enemies,
                                           AnimationManager anim) {
        onCollisionBegin(MainSettings.Type.PLAYER, MainSettings.Type.ZOMBIE, (p, zombie) -> {
            if (p.hasComponent(HealthComponent.class)) {
                HealthComponent hp = p.getComponent(HealthComponent.class);
                if (!hp.istTot()) hp.schadenZufuegen(1);
            }
        });

        onCollisionBegin(MainSettings.Type.BULLET, MainSettings.Type.ZOMBIE, (bullet, zombie) -> {
            boolean piercing = bullet.hasComponent(BulletComponent.class)
                    && bullet.getComponent(BulletComponent.class).istPiercing();
            if (!piercing) bullet.removeFromWorld();

            int aktuellesLeben = (Integer) zombie.getPropertyOptional("leben").orElse(1);
            aktuellesLeben -= upgrades.getWaffenSchaden();

            if (aktuellesLeben <= 0) {
                Point2D zPos = zombie.getPosition();
                anim.zombieTotAnimieren(zPos);
                zombie.removeFromWorld();

                if (Math.random() < 0.7) {
                    currency.xpHinzufuegen(25);
                    anim.xpTextAnimieren(zPos);
                }
                enemies.zombieGetoetet();
            } else {
                zombie.setProperty("leben", aktuellesLeben);
                if (!zombie.getViewComponent().getChildren().isEmpty()) {
                    Rectangle zView = (Rectangle) zombie.getViewComponent().getChildren().get(0);
                    zView.setFill(Color.DARKRED);
                    runOnce(() -> { if (zombie.isActive()) zView.setFill(Color.RED); }, Duration.seconds(0.1));
                }
            }
        });

        onCollisionBegin(MainSettings.Type.BULLET, MainSettings.Type.WALL, (bullet, wall) -> bullet.removeFromWorld());
    }
}
