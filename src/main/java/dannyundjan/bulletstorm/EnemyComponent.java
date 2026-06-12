package dannyundjan.bulletstorm;

import com.almasb.fxgl.dsl.FXGL;
import com.almasb.fxgl.entity.Entity;
import com.almasb.fxgl.entity.component.Component;
import com.almasb.fxgl.physics.PhysicsComponent;
import javafx.geometry.Point2D;

public class EnemyComponent extends Component {

    private Entity player;
    private PhysicsComponent physics;
    private double speed = 100.0; // Geschwindigkeit der Gegner

    @Override
    public void onAdded() {
        // Wir holen uns die PhysicsComponent, die wir in der Factory hinzugefügt haben
        physics = entity.getComponent(PhysicsComponent.class);
        player = FXGL.getGameWorld().getSingleton(App.Type.PLAYER);
    }

    @Override
    public void onUpdate(double tpf) {
        if (player != null && player.isActive()) {
            // Berechne die Richtung zum Spieler
            Point2D direction = player.getCenter().subtract(entity.getCenter()).normalize();
            
            // Setze die physikalische Geschwindigkeit
            // Wir multiplizieren die Richtung mit der Geschwindigkeit
            physics.setVelocityX(direction.getX() * speed);
            physics.setVelocityY(direction.getY() * speed);
        }
    }
}