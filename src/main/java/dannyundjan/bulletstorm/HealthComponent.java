package dannyundjan.bulletstorm;

import com.almasb.fxgl.entity.component.Component;
import static com.almasb.fxgl.dsl.FXGL.*;

/**
 * Verwaltet die Lebenspunkte des Spielers und das Game Over.
 */
public class HealthComponent extends Component {

    private int leben = 3; // Start mit 3 Leben

    public void schadenZufuegen(int menge) {
        leben -= menge;
        
        // Push-Benachrichtigung auf dem Bildschirm
        getNotificationService().pushNotification("Getroffen! Verbleibende Leben: " + leben);

        if (leben <= 0) {
            getNotificationService().pushNotification("Game Over! Die Welle hat dich überrannt.");
            
            // Spiel wird nach einer kurzen Pause neu gestartet
            runOnce(() -> {
                getGameController().startNewGame();
            }, javafx.util.Duration.seconds(2));
        }
    }

    public int getLeben() {
        return leben;
    }
}