package dannyundjan.bulletstorm;

import com.almasb.fxgl.entity.component.Component;
import com.almasb.fxgl.dsl.FXGL;
import javafx.geometry.Point2D;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

public class AttackComponent extends Component {

    private final UpgradeSystem upgrades;
    private int aktuelleMunition;
    private boolean amNachladen = false;
    private double nachladeTimer = 0.0;

    private double schussCooldown = 0.0;
    private static final double MIN_SCHUSS_DELAY = 0.15;

    public AttackComponent(UpgradeSystem upgrades) {
        this.upgrades = upgrades;
        this.aktuelleMunition = upgrades.getMaxMagazin();
    }

    public int getAktuelleMunition()    { return aktuelleMunition; }
    public int getMaxMagazin()          { return upgrades.getMaxMagazin(); }
    public boolean istAmNachladen()     { return amNachladen; }

    public double getNachladeFortschritt() {
        if (!amNachladen) return 0.0;
        return nachladeTimer / upgrades.getNachladeZeit();
    }

    public void synchronisiereMagazin() {
        if (!amNachladen && aktuelleMunition > upgrades.getMaxMagazin()) {
            aktuelleMunition = upgrades.getMaxMagazin();
        }
    }

    public void schiessen() {
        synchronisiereMagazin();

        if (amNachladen || aktuelleMunition <= 0 || schussCooldown > 0 || entity == null) return;

        aktuelleMunition--;
        schussCooldown = MIN_SCHUSS_DELAY;

        Point2D spielerMitte = entity.getPosition().add(25, 25);
        Point2D mausPos = FXGL.getInput().getMousePositionWorld();
        Point2D richtung = mausPos.subtract(spielerMitte).normalize();

        if (richtung.magnitude() < 0.001) return;

        double winkelInGrad = Math.toDegrees(Math.atan2(richtung.getY(), richtung.getX()));

        FXGL.entityBuilder()
                .type(MainSettings.Type.BULLET)
                .at(spielerMitte.getX() - 7.5, spielerMitte.getY() - 2.5)
                .viewWithBBox(new Rectangle(15, 5, Color.BLACK))
                .collidable()
                .rotate(winkelInGrad)
                .with(new BulletComponent(richtung, upgrades.hatPiercing()))
                .buildAndAttach();

        if (aktuelleMunition <= 0) {
            starteNachladen();
        }
    }

    public void starteNachladen() {
        if (amNachladen || aktuelleMunition == upgrades.getMaxMagazin()) return;
        amNachladen = true;
        nachladeTimer = 0.0;
    }

    @Override
    public void onUpdate(double tpf) {
        if (schussCooldown > 0) {
            schussCooldown -= tpf;
        }

        if (amNachladen) {
            nachladeTimer += tpf;
            if (nachladeTimer >= upgrades.getNachladeZeit()) {
                aktuelleMunition = upgrades.getMaxMagazin();
                amNachladen = false;
            }
        }
    }
}