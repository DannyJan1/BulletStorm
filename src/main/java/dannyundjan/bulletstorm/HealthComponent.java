package dannyundjan.bulletstorm;

import com.almasb.fxgl.entity.component.Component;
import static com.almasb.fxgl.dsl.FXGL.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

/**
 * Verwaltet das Leben des Spielers, die Unverwundbarkeit und den Game-Over-Aufruf.
 */
public class HealthComponent extends Component {

    private int leben = 3;
    private int maxLeben = 3;
    private boolean istUnverwundbar = false;
    
    private final MainSettings mainApp;

    // Konstruktor bekommt die MainSettings übergeben
    public HealthComponent(MainSettings mainApp) {
        this.mainApp = mainApp;
    }

    public void schadenZufuegen(int schaden) {
        if (istUnverwundbar) return;

        leben -= schaden;
        System.out.println("Spieler Leben: " + leben);

        if (leben <= 0) {
            System.out.println("GAME OVER - Öffne Menü...");
            
            // Verhindert, dass der Spieler sich im Hintergrund weiterbewegt
            if (entity != null) {
                entity.removeFromWorld(); 
            }
            
            // BEHOBEN: Wir holen uns die erreichte Welle und übergeben sie der anzeigen()-Methode!
            int erreichteWelle = 1;
            if (mainApp != null && mainApp.getEnemiesManager() != null) {
                erreichteWelle = mainApp.getEnemiesManager().getAktuelleWelle();
            }
            
            GameOverMenu totMenue = new GameOverMenu();
            totMenue.anzeigen(erreichteWelle); // Jetzt passt die Argumenten-Länge perfekt!
            return;
        }

        istUnverwundbar = true;

        if (entity != null) {
            entity.getViewComponent().clearChildren();
            entity.getViewComponent().addChild(new Rectangle(50, 50, Color.LIGHTBLUE));
        }

        runOnce(() -> {
            istUnverwundbar = false;
            if (entity != null) {
                entity.getViewComponent().clearChildren();
                entity.getViewComponent().addChild(new Rectangle(50, 50, Color.BLUE));
            }
        }, Duration.seconds(1.5));
    }

    public int getLeben() {
        return leben;
    }

    public void setLeben(int neuesLeben) {
        this.leben = neuesLeben;
    }
}