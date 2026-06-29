package dannyundjan.bulletstorm;

// ===== FXGL-Imports =====
import static com.almasb.fxgl.dsl.FXGL.runOnce;
import com.almasb.fxgl.entity.component.Component;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

/**
 * HEALTH COMPONENT - Lebenspunkte-Komponente.
 * Diese Komponente wird an den Spieler angehängt und verwaltet seine Leben.
 * Wenn der Spieler keinen Schaden mehr nehmen kann (unverwundbar) oder tot ist.
 */
public class HealthComponent extends Component {

    private int leben;                      // Aktuelle Lebenspunkte
    private final UpgradeSystem upgrades;   // Zugriff auf die Upgrade-Daten (maximale Leben)
    private final MainSettings mainApp;     // Referenz zur Hauptklasse
    private boolean istUnverwundbar = false;// Nach Treffer kurz unverwundbar?
    private boolean istTot = false;         // Ist der Spieler tot?

    public HealthComponent(MainSettings mainApp, UpgradeSystem upgrades) {
        this.mainApp  = mainApp;
        this.upgrades = upgrades;
        this.leben    = upgrades.getMaxLeben();  // Startleben = maximales Leben
    }

    public int getLeben() { return leben; }

    /**
     * Setzt die Leben neu (zwischen 0 und Maximum).
     */
    public void setLeben(int neuesLeben) {
        this.leben = Math.max(0, Math.min(neuesLeben, upgrades.getMaxLeben()));
    }

    public boolean istTot() { return istTot; }

    /**
     * Fügt dem Spieler Schaden zu.
     * - Wenn unverwundbar oder tot: nichts tun
     * - Wenn Leben <= 0: Spieler stirbt (Highscore eintragen, GameOver-Menü zeigen)
     * - Sonst: Schaden nehmen, kurz unverwundbar werden und aufblitzen
     */
    public void schadenZufuegen(int schaden) {
        if (istUnverwundbar || istTot) return;  // Nichts tun, wenn unverwundbar oder tot

        leben -= schaden;  // Schaden abziehen

        if (leben <= 0) {
            // === SPIELER IST GESTORBEN ===
            leben  = 0;
            istTot = true;
            int erreichteWelle = (mainApp != null && mainApp.getEnemiesManager() != null)
                    ? mainApp.getEnemiesManager().getAktuelleWelle()
                    : 1;
            HighscoreManager.getInstance().eintragHinzufuegen(erreichteWelle);  // Highscore speichern
            new GameOverMenu().anzeigen(erreichteWelle);  // GameOver-Bildschirm zeigen
            return;
        }

        // === NUR EIN TREFFER (nicht tödlich) ===
        istUnverwundbar = true;        // Kurze Unverwundbarkeit (damit nicht sofort der nächste Treffer kommt)
        setzeSpielFarbe(Color.LIGHTBLUE);  // Farbe ändern (visuelles Feedback)

        // Nach 0,5 Sekunden Unverwundbarkeit aufheben und Farbe zurücksetzen
        runOnce(() -> {
            istUnverwundbar = false;
            if (entity != null && entity.isActive()) {
                setzeSpielFarbe(Color.BLUE);  // Wieder normale Farbe
            }
        }, Duration.seconds(0.5));
    }

    /**
     * Ändert die Farbe des Spieler-Quadrats.
     * Dient als visuelles Feedback bei Treffern.
     */
    private void setzeSpielFarbe(Color farbe) {
        if (entity != null && entity.isActive() && !entity.getViewComponent().getChildren().isEmpty()) {
            ((Rectangle) entity.getViewComponent().getChildren().get(0)).setFill(farbe);
        }
    }
}
