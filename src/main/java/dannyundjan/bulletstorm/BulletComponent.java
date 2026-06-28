package dannyundjan.bulletstorm;

import com.almasb.fxgl.entity.component.Component;
import javafx.geometry.Point2D;

/**
 * Steuert die Flugbewegung einer einzelnen Kugel.
 * Neu: Kugel wird automatisch entfernt, wenn sie zu weit geflogen ist.
 */
public class BulletComponent extends Component {

    private final Point2D richtung;
    private final double geschwindigkeit = 600.0;

    // Maximale Flugdistanz in Pixeln – danach verschwindet die Kugel
    private final double maxReichweite = 1500.0;

    // Zählt, wie weit die Kugel schon geflogen ist
    private double geflogeneDistanz = 0.0;

    public BulletComponent(Point2D richtung) {
        this.richtung = richtung;
    }

    @Override
    public void onUpdate(double tpf) {
        // Berechne, wie weit die Kugel diesen Frame fliegt
        double schritt = geschwindigkeit * tpf;

        // Kugel bewegen
        entity.translate(richtung.multiply(schritt));

        // Distanz aufaddieren
        geflogeneDistanz += schritt;

        // Wenn die Kugel zu weit geflogen ist, aus der Welt entfernen
        if (geflogeneDistanz > maxReichweite) {
            entity.removeFromWorld();
        }
    }
}