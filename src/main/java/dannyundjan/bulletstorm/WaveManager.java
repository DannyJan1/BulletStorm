package dannyundjan.bulletstorm;

import static com.almasb.fxgl.dsl.FXGL.runOnce;
import javafx.util.Duration;

/**
 * WAVE MANAGER - Wellen-Manager.
 * Verwaltet die Wellen-Logik des Spiels:
 * - Wann beginnt/endet eine Welle?
 * - Wie viele Zombies spawnen pro Welle?
 * - Wann kommt die nächste Welle?
 */
public class WaveManager {

    private int aktuelleWelle = 1;               // In welcher Welle sind wir? (Start bei 1)
    private int zombiesInWelleSpawnen = 6;       // Wie viele Zombies kommen in dieser Welle?
    private int bereitsGespawnteZombies = 0;     // Wie viele wurden schon gespawnt?
    private int verbleibendeZombiesInWelle = 6;  // Wie viele leben noch?
    private boolean welleAktiv = true;           // Läuft gerade eine Welle?
    private boolean inPauseZwischenWellen = false;  // Pause zwischen zwei Wellen?

    /**
     * Prüft die Wellen-Logik und startet ggf. eine neue Welle.
     * Wird jeden Frame von der Spiel-Schleife aufgerufen.
     */
    public void pruefeWellenLogik() {
        // Wenn keine Welle aktiv und keine Pause: neue Welle starten
        if (!welleAktiv && !inPauseZwischenWellen) {
            welleAktiv = true;
            zombiesInWelleSpawnen = 6 + (aktuelleWelle - 1) * 5;  // Formel: 6 + (Welle-1) * 5
            verbleibendeZombiesInWelle = zombiesInWelleSpawnen;
        }

        // Wenn Welle aktiv und alle Zombies tot: Welle beenden, neue starten
        if (welleAktiv && verbleibendeZombiesInWelle <= 0) {
            welleAktiv = false;
            inPauseZwischenWellen = true;
            aktuelleWelle++;  // Nächste Welle

            // 3 Sekunden Pause, dann beginnt die nächste Welle
            runOnce(() -> {
                inPauseZwischenWellen = false;
                welleAktiv = true;
                bereitsGespawnteZombies = 0;
                zombiesInWelleSpawnen = 6 + (aktuelleWelle - 1) * 5;  // Mehr Zombies!
                verbleibendeZombiesInWelle = zombiesInWelleSpawnen;
            }, Duration.seconds(3.0));
        }
    }

    /**
     * Darf ein weiterer Zombie erscheinen?
     * Ja, wenn die Welle aktiv ist und noch nicht alle Zombies gespawnt wurden.
     */
    public boolean darfZombieSpawnen() {
        return welleAktiv && bereitsGespawnteZombies < zombiesInWelleSpawnen;
    }

    // Wird aufgerufen, wenn ein Zombie erscheint
    public void zombieWurdeGespawnt() {
        bereitsGespawnteZombies++;
    }

    // Wird aufgerufen, wenn ein Zombie stirbt
    public void zombieWurdeGetoetet() {
        if (verbleibendeZombiesInWelle > 0) {
            verbleibendeZombiesInWelle--;
        }
    }

    public int getAktuelleWelle() {
        return aktuelleWelle;
    }

    public int getVerbleibendeZombies() {
        return verbleibendeZombiesInWelle;
    }

    /**
     * Setzt alles auf Startwerte zurück (für Neustart).
     */
    public void reset() {
        this.aktuelleWelle = 1;
        this.zombiesInWelleSpawnen = 6;
        this.bereitsGespawnteZombies = 0;
        this.verbleibendeZombiesInWelle = 6;
        this.welleAktiv = false;
        this.inPauseZwischenWellen = false;
    }
}
