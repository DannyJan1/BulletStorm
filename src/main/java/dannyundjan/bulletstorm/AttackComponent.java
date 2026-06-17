package dannyundjan.bulletstorm;

import com.almasb.fxgl.entity.component.Component;
import com.almasb.fxgl.entity.Entity;
import com.almasb.fxgl.dsl.FXGL;
import com.almasb.fxgl.dsl.components.ProjectileComponent;
import com.almasb.fxgl.entity.components.IrremovableComponent;
import javafx.geometry.Point2D;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

/**
 * Diese Komponente steuert exakt das Schuss-Verhalten des Spielers.
 * Sie berechnet die Flugrichtung zur Maus und spawnt das Projektil.
 */
public class AttackComponent extends Component {

    // Wird aufgerufen, wenn der Spieler die linke Maustaste drückt
    public void shoot() {
        // 1. Positionen ermitteln
        Point2D mousePos = FXGL.getInput().getMousePositionWorld();
        Point2D playerPos = entity.getCenter();
        
        // 2. Richtungsvektor berechnen und normalisieren (Länge auf 1 setzen)
        Point2D direction = mousePos.subtract(playerPos).normalize();

        // 3. Rotationswinkel für die Kugel berechnen
        double angle = Math.toDegrees(Math.atan2(direction.getY(), direction.getX()));

        // 4. Den Spieler flink in die Schussrichtung schauen lassen (Spiegelung)
        if (mousePos.getX() < playerPos.getX()) {
            entity.setScaleX(-1); // Nach links schauen
        } else {
            entity.setScaleX(1);  // Nach rechts schauen
        }

        // 5. Das Kugel-Objekt (Projektil) erzeugen und in die Welt setzen
        Entity bullet = FXGL.entityBuilder()
                .type(MainSettings.Type.BULLET)
                .at(playerPos.subtract(10, 10)) // Startet leicht versetzt in der Spielermitte
                .viewWithBBox(new Rectangle(20, 10, Color.YELLOW))
                .collidable() 
                .with(new IrremovableComponent())
                .with(new ProjectileComponent(direction, 900)) // Jans Kugel-Geschwindigkeit
                .buildAndAttach();

        // Kugel in Flugrichtung drehen
        bullet.setRotation(angle);
    }
}