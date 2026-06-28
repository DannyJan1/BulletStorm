package dannyundjan.bulletstorm;

import static com.almasb.fxgl.dsl.FXGL.runOnce;
import com.almasb.fxgl.entity.component.Component;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

public class HealthComponent extends Component {

    private int leben;
    private final UpgradeSystem upgrades;
    private final MainSettings mainApp;
    private boolean istUnverwundbar = false;
    private boolean istTot = false;

    public HealthComponent(MainSettings mainApp, UpgradeSystem upgrades) {
        this.mainApp  = mainApp;
        this.upgrades = upgrades;
        this.leben    = upgrades.getMaxLeben();
    }

    public int getLeben() { return leben; }

    public void setLeben(int neuesLeben) {
        this.leben = Math.max(0, Math.min(neuesLeben, upgrades.getMaxLeben()));
    }

    public boolean istTot() { return istTot; }

    public void schadenZufuegen(int schaden) {
        if (istUnverwundbar || istTot) return;

        leben -= schaden;

        if (leben <= 0) {
            leben  = 0;
            istTot = true;
            int erreichteWelle = (mainApp != null && mainApp.getEnemiesManager() != null)
                    ? mainApp.getEnemiesManager().getAktuelleWelle()
                    : 1;
            HighscoreManager.getInstance().eintragHinzufuegen(erreichteWelle);
            new GameOverMenu().anzeigen(erreichteWelle);
            return;
        }

        istUnverwundbar = true;
        setzeSpielFarbe(Color.LIGHTBLUE);

        runOnce(() -> {
            istUnverwundbar = false;
            if (entity != null && entity.isActive()) {
                setzeSpielFarbe(Color.BLUE);
            }
        }, Duration.seconds(0.5));
    }

    private void setzeSpielFarbe(Color farbe) {
        if (entity != null && entity.isActive() && !entity.getViewComponent().getChildren().isEmpty()) {
            ((Rectangle) entity.getViewComponent().getChildren().get(0)).setFill(farbe);
        }
    }
}
