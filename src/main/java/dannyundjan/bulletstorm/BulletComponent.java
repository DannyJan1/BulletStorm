package dannyundjan.bulletstorm;

import com.almasb.fxgl.entity.component.Component;
import javafx.geometry.Point2D;

/**
 * Steuert ausschließlich die Flugbewegung einer einzelnen Kugel.
 */
public class BulletComponent extends Component {

    private final Point2D richtung;
    private final double geschwindigkeit = 600.0;

    // Beim Erstellen der Kugel wird die berechnete Richtung übergeben
    public BulletComponent(Point2D richtung) {
        this.richtung = richtung;
    }

    @Override
    public void onUpdate(double tpf) {
        // Bewegt die Kugel Frame für Frame weiter
        entity.translate(richtung.multiply(geschwindigkeit * tpf));
    }
}