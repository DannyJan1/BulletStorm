package dannyundjan.bulletstorm;

import com.almasb.fxgl.entity.component.Component;
import com.almasb.fxgl.entity.Entity;
import static com.almasb.fxgl.dsl.FXGL.*;
import javafx.geometry.Point2D;
import java.util.List;

/**
 * Steuert das Verhalten der Gegner (Abstoßung untereinander), unabhängig von der späteren Grafik.
 */
public class EnemyComponent extends Component {

    @Override
    public void onUpdate(double tpf) {
        // Wir holen alle Gegner über den allgemeinen Typ ZOMBIE aus der Spielwelt
        // (Der Enum-Name 'ZOMBIE' in MainSettings dient hier einfach als technischer Identifikator für 'Gegner')
        List<Entity> alleGegner = getGameWorld().getEntitiesByType(MainSettings.Type.ZOMBIE);
        
        double abstandsRadius = 42.0; // Abstand (etwas mehr als die 40px Breite des Quadrats)
        double abstossungsKraft = 1.5; // Wie stark sich die Gegner wegschieben

        for (Entity andererGegner : alleGegner) {
            if (andererGegner == entity) continue;

            double distanz = entity.distance(andererGegner);

            if (distanz < abstandsRadius && distanz > 0) {
                // Vektor weg vom anderen Gegner berechnen
                Point2D wegRichtung = entity.getPosition().subtract(andererGegner.getPosition()).normalize();
                
                // Schiebt die Gegner sanft auseinander
                entity.translate(wegRichtung.multiply(abstossungsKraft));
            }
        }
    }
}