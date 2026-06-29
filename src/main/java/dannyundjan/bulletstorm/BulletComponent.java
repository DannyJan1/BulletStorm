package dannyundjan.bulletstorm;

import com.almasb.fxgl.entity.component.Component;
import javafx.geometry.Point2D;

/**
 * BULLET COMPONENT - Kugel-Komponente.
 * Diese Komponente wird an jede abgefeuerte Kugel angehängt.
 * Sie bewegt die Kugel in eine bestimmte Richtung und entfernt sie,
 * wenn sie zu weit geflogen ist oder den Bildschirm verlassen hat.
 */
public class BulletComponent extends Component {

    private final Point2D richtung;       // In welche Richtung fliegt die Kugel?
    private final boolean piercing;       // Durchschlagend? (trifft mehrere Gegner)
    private final double geschwindigkeit = 600.0;  // Wie schnell fliegt die Kugel?
    private final double maxReichweite   = 1500.0; // Maximale Flugweite
    private double geflogeneDistanz      = 0.0;    // Wie weit ist sie schon geflogen?

    public BulletComponent(Point2D richtung, boolean piercing) {
        this.richtung = richtung;
        this.piercing = piercing;
    }

    public boolean istPiercing() { return piercing; }

    /**
     * Wird jeden Frame aufgerufen.
     * Bewegt die Kugel in die gespeicherte Richtung und prüft,
     * ob sie entfernt werden muss (zu weit geflogen oder Bildschirm verlassen).
     */
    @Override
    public void onUpdate(double tpf) {
        double schritt = geschwindigkeit * tpf;                  // Strecke für diesen Frame
        entity.translate(richtung.multiply(schritt));            // Kugel bewegen
        geflogeneDistanz += schritt;                              // Zurückgelegte Strecke erhöhen

        // Kugel entfernen, wenn: zu weit geflogen ODER außerhalb des Bildschirms
        double x = entity.getX();
        double y = entity.getY();
        if (geflogeneDistanz > maxReichweite || x < -50 || x > 2000 || y < -50 || y > 1150) {
            entity.removeFromWorld();  // Kugel aus der Spielwelt entfernen
        }
    }
}
