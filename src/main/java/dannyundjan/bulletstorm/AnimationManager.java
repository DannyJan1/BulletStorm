package dannyundjan.bulletstorm;

import com.almasb.fxgl.dsl.FXGL;
import com.almasb.fxgl.entity.Entity;
import com.almasb.fxgl.app.scene.GameScene;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.geometry.Point2D;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Text;
import javafx.util.Duration;

public class AnimationManager {

    private final GameScene gameScene;
    private final Entity player;

    public AnimationManager(GameScene gameScene, Entity player) {
        this.gameScene = gameScene;
        this.player = player;
    }

    public void schockwelleAnimieren() {
        if (player == null || !player.isActive()) return;

        double cx = player.getX() + 25;
        double cy = player.getY() + 25;

        Circle ring = new Circle(cx, cy, 5, null);
        ring.setStroke(Color.CYAN);
        ring.setStrokeWidth(4);
        ring.setOpacity(0.7);
        gameScene.addUINode(ring);

        Timeline anim = new Timeline(
            new KeyFrame(Duration.ZERO,
                new KeyValue(ring.radiusProperty(), 5),
                new KeyValue(ring.opacityProperty(), 0.7)),
            new KeyFrame(Duration.seconds(0.5),
                new KeyValue(ring.radiusProperty(), 400),
                new KeyValue(ring.opacityProperty(), 0.0))
        );
        anim.setOnFinished(e -> gameScene.removeUINode(ring));
        anim.play();

        if (!player.getViewComponent().getChildren().isEmpty()) {
            Rectangle pView = (Rectangle) player.getViewComponent().getChildren().get(0);
            Color original = (Color) pView.getFill();
            pView.setFill(Color.WHITE);
            FXGL.runOnce(() -> {
                if (player.isActive()) pView.setFill(original);
            }, Duration.seconds(0.1));
        }
    }

    public void zombieTotAnimieren(Point2D pos) {
        Circle poof = new Circle(pos.getX() + 20, pos.getY() + 20, 3, Color.rgb(255, 100, 0, 0.5));
        poof.setStroke(Color.rgb(255, 200, 0, 0.3));
        poof.setStrokeWidth(2);
        gameScene.addUINode(poof);

        Timeline anim = new Timeline(
            new KeyFrame(Duration.ZERO,
                new KeyValue(poof.radiusProperty(), 3),
                new KeyValue(poof.opacityProperty(), 0.6)),
            new KeyFrame(Duration.seconds(0.3),
                new KeyValue(poof.radiusProperty(), 35),
                new KeyValue(poof.opacityProperty(), 0.0))
        );
        anim.setOnFinished(e -> gameScene.removeUINode(poof));
        anim.play();
    }

    public void xpTextAnimieren(Point2D pos) {
        Text txt = new Text(pos.getX() + 20, pos.getY(), "+25 XP");
        txt.setFill(Color.LIME);
        txt.setStyle("-fx-font: bold 14px 'monospace';");
        gameScene.addUINode(txt);

        Timeline anim = new Timeline(
            new KeyFrame(Duration.ZERO,
                new KeyValue(txt.opacityProperty(), 1.0),
                new KeyValue(txt.translateYProperty(), 0)),
            new KeyFrame(Duration.seconds(0.7),
                new KeyValue(txt.opacityProperty(), 0.0),
                new KeyValue(txt.translateYProperty(), -30))
        );
        anim.setOnFinished(e -> gameScene.removeUINode(txt));
        anim.play();
    }
}
