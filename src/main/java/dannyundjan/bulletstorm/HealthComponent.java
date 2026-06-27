package dannyundjan.bulletstorm;

import com.almasb.fxgl.entity.component.Component;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

public class HealthComponent extends Component {

    private int leben = 3;
    private final int maxLeben = 3;
    private final MainSettings mainApp;
    private boolean istUnverwundbar = false;

    public HealthComponent(MainSettings mainApp) {
        this.mainApp = mainApp;
    }

    public int getLeben() {
        return leben;
    }

    public void setLeben(int neuesLeben) {
        this.leben = Math.min(neuesLeben, maxLeben);
    }

    public void schadenZufuegen(int schaden) {
        if (istUnverwundbar) return;

        leben -= schaden;
        System.out.println("Spieler Leben: " + leben);

        if (leben <= 0) {
            // FIX: Holt die aktuelle Welle aus dem Enemies-Manager
            int erreichteWelle = 1;
            if (mainApp != null && mainApp.getEnemiesManager() != null) {
                erreichteWelle = mainApp.getEnemiesManager().getAktuelleWelle();
            }
            
            GameOverMenu totMenue = new GameOverMenu();
            totMenue.anzeigen(erreichteWelle); // Übergibt die Welle an das Menü
            return;
        }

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