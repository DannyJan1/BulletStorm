package dannyundjan.bulletstorm;

import static com.almasb.fxgl.dsl.FXGL.*;
import com.almasb.fxgl.entity.Entity;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

public class GameInitializer {

    public static Entity createPlayer(UpgradeSystem upgrades, MainSettings app) {
        return entityBuilder()
                .type(MainSettings.Type.PLAYER)
                .at(1920 / 2.0 - 25, 1080 / 2.0 - 25)
                .viewWithBBox(new Rectangle(50, 50, Color.BLUE))
                .collidable()
                .with(new AttackComponent(upgrades))
                .with(new HealthComponent(app, upgrades))
                .buildAndAttach();
    }

    public static void initUIAsync(UI ui) {
        runOnce(() -> ui.initUI(), Duration.seconds(0.1));
    }
}
