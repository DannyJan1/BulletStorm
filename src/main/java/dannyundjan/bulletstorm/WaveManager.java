package dannyundjan.bulletstorm;

import static com.almasb.fxgl.dsl.FXGL.runOnce;
import javafx.util.Duration;

public class WaveManager {

    private int aktuelleWelle = 1;
    private int zombiesInWelleSpawnen = 6;
    private int bereitsGespawnteZombies = 0;
    private int verbleibendeZombiesInWelle = 6;
    private boolean welleAktiv = true;
    private boolean inPauseZwischenWellen = false;

    public void pruefeWellenLogik() {
        if (!welleAktiv && !inPauseZwischenWellen) {
            welleAktiv = true;
            zombiesInWelleSpawnen = 6 + (aktuelleWelle - 1) * 5;
            verbleibendeZombiesInWelle = zombiesInWelleSpawnen;
        }

        if (welleAktiv && verbleibendeZombiesInWelle <= 0) {
            welleAktiv = false;
            inPauseZwischenWellen = true;
            aktuelleWelle++;

            runOnce(() -> {
                inPauseZwischenWellen = false;
                welleAktiv = true;
                bereitsGespawnteZombies = 0;
                zombiesInWelleSpawnen = 6 + (aktuelleWelle - 1) * 5;
                verbleibendeZombiesInWelle = zombiesInWelleSpawnen;
            }, Duration.seconds(3.0));
        }
    }

    public boolean darfZombieSpawnen() {
        return welleAktiv && bereitsGespawnteZombies < zombiesInWelleSpawnen;
    }

    public void zombieWurdeGespawnt() {
        bereitsGespawnteZombies++;
    }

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

    public void reset() {
        this.aktuelleWelle = 1;
        this.zombiesInWelleSpawnen = 6;
        this.bereitsGespawnteZombies = 0;
        this.verbleibendeZombiesInWelle = 6;
        this.welleAktiv = false;
        this.inPauseZwischenWellen = false;
    }
}
