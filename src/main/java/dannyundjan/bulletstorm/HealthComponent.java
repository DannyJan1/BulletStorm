package dannyundjan.bulletstorm;

import com.almasb.fxgl.entity.component.Component;
import static com.almasb.fxgl.dsl.FXGL.*;

/**
 * Verwaltet die Lebenspunkte des Spielers und öffnet das Game Over Menü bei 0 Leben.
 */
public class HealthComponent extends Component {

    private int leben = 3;

    public void schadenZufuegen(int menge) {
        leben -= menge;

        if (leben <= 0) {
            MainSettings mainSettings = (MainSettings) getApp();
            int echteWelle = 1;

            // Holt sich die Welle live aus eurem Enemies-Manager
            if (mainSettings.getEnemiesManager() != null) {
                echteWelle = mainSettings.getEnemiesManager().getAktuelleWelle();
            }

            // Erstellt das Game Over Menü (Jetzt sauber ohne Parameter!)
            GameOverMenu gameOverMenu = new GameOverMenu();
            gameOverMenu.anzeigen(echteWelle);
        }
    }

    public int getLeben() {
        return leben;
    }
}