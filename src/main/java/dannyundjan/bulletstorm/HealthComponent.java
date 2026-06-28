package dannyundjan.bulletstorm;

import com.almasb.fxgl.entity.component.Component;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

public class HealthComponent extends Component {

    private int leben = 3;
    
    // BUGFIX: maxLeben kommt jetzt aus dem UpgradeSystem, nicht mehr hardcoded.
    // Vorher war es "private final int maxLeben = 3" – das konnte sich nie ändern!
    private final UpgradeSystem upgrades;
    private final MainSettings mainApp;
    private boolean istUnverwundbar = false;

    public HealthComponent(MainSettings mainApp, UpgradeSystem upgrades) {
        this.mainApp = mainApp;
        this.upgrades = upgrades;
    }

    public int getLeben() {
        return leben;
    }

    public void setLeben(int neuesLeben) {
        // Math.min verhindert, dass man über das aktuelle Maximum geht
        this.leben = Math.min(neuesLeben, upgrades.getMaxLeben());
    }

    public void schadenZufuegen(int schaden) {
        if (istUnverwundbar) return;

        leben -= schaden;
        System.out.println("Spieler Leben: " + leben);

        if (leben <= 0) {
            // Welle aus dem EnemiesManager holen für den GameOver-Screen
            int erreichteWelle = 1;
            if (mainApp != null && mainApp.getEnemiesManager() != null) {
                erreichteWelle = mainApp.getEnemiesManager().getAktuelleWelle();
            }
            new GameOverMenu().anzeigen(erreichteWelle);
            return;
        }

        // Kurze Unverwundbarkeitsphase nach dem Treffer (0.5 Sekunden)
        istUnverwundbar = true;
        if (entity != null) {
            entity.getViewComponent().clearChildren();
            entity.getViewComponent().addChild(new Rectangle(50, 50, Color.LIGHTBLUE));
        }

        com.almasb.fxgl.dsl.FXGL.runOnce(() -> {
            istUnverwundbar = false;
            if (entity != null) {
                entity.getViewComponent().clearChildren();
                entity.getViewComponent().addChild(new Rectangle(50, 50, Color.BLUE));
            }
        }, javafx.util.Duration.seconds(0.5));
    }
}