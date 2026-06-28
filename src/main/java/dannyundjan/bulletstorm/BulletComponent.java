package dannyundjan.bulletstorm;

import com.almasb.fxgl.entity.component.Component;
import javafx.geometry.Point2D;

public class BulletComponent extends Component {

    private final Point2D richtung;
    private final boolean piercing;
    private final double geschwindigkeit = 600.0;
    private final double maxReichweite   = 1500.0;
    private double geflogeneDistanz      = 0.0;

    public BulletComponent(Point2D richtung, boolean piercing) {
        this.richtung = richtung;
        this.piercing = piercing;
    }

    public boolean istPiercing() { return piercing; }

    @Override
    public void onUpdate(double tpf) {
        double schritt = geschwindigkeit * tpf;
        entity.translate(richtung.multiply(schritt));
        geflogeneDistanz += schritt;

        double x = entity.getX();
        double y = entity.getY();
        if (geflogeneDistanz > maxReichweite || x < -50 || x > 2000 || y < -50 || y > 1150) {
            entity.removeFromWorld();
        }
    }
}