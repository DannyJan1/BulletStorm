package dannyundjan.bulletstorm;

import com.almasb.fxgl.entity.component.Component;
import static com.almasb.fxgl.dsl.FXGL.*;
import javafx.geometry.Point2D;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

/**
 * Steuert das Schießen, das Magazin und das automatische Nachladen des Spielers.
 */
public class AttackComponent extends Component {

    private int maxMagazin = 6;       
    private double schussPause = 0.3; 
    private double nachladeZeit = 1.5; 

    private int aktuelleMunition = maxMagazin; 
    private double letzterSchussTimer = 0;
    private double nachladeTimer = 0;
    private boolean laedtNach = false;

    @Override
    public void onUpdate(double tpf) {
        if (letzterSchussTimer > 0) {
            letzterSchussTimer -= tpf;
        }

        if (laedtNach) {
            nachladeTimer += tpf;
            if (nachladeTimer >= nachladeZeit) {
                aktuelleMunition = maxMagazin; 
                laedtNach = false;
                nachladeTimer = 0;
                // Pop-up gelöscht!
            }
        }
    }

    public void shoot() {
        if (laedtNach || letzterSchussTimer > 0) {
            return;
        }

        if (aktuelleMunition <= 0) {
            starteNachladen();
            return;
        }

        aktuelleMunition--; 
        letzterSchussTimer = schussPause; 

        Point2D spielerPos = entity.getPosition().add(25, 25);
        Point2D mausPos = getInput().getMousePositionWorld();
        Point2D richtung = mausPos.subtract(spielerPos).normalize();

        entityBuilder()
                .type(MainSettings.Type.BULLET)
                .at(spielerPos.getX() - 5, spielerPos.getY() - 5)
                .viewWithBBox(new Rectangle(10, 10, Color.BLACK))
                .collidable()
                .with(new com.almasb.fxgl.dsl.components.ProjectileComponent(richtung, 600))
                .buildAndAttach();
                
        if (aktuelleMunition <= 0) {
            starteNachladen();
        }
    }

    private void starteNachladen() {
        if (!laedtNach) {
            laedtNach = true;
            nachladeTimer = 0;
            // Pop-up gelöscht!
        }
    }

    // --- GETTER FÜR DIE UI ---
    public int getAktuelleMunition() { return aktuelleMunition; }
    public int getMaxMagazin() { return maxMagazin; }
    public boolean istAmNachladen() { return laedtNach; }
    public double getNachladeFortschritt() {
        // Gibt einen Wert von 0.0 bis 1.0 zurück, wie weit das Nachladen ist
        return Math.min(nachladeTimer / nachladeZeit, 1.0);
    }
}