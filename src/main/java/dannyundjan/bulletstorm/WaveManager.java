package dannyundjan.bulletstorm;

import static com.almasb.fxgl.dsl.FXGL.*;
import javafx.util.Duration;

/**
 * Verwaltet die Wellen-Logik basierend auf dem originalen Call of Duty System.
 */
public class WaveManager {

    private int aktuelleWelle = 1;
    private int zombiesInWelleSpawnen = 6; // CoD startet mit 6 Zombies in Welle 1
    private int bereitsGespawnteZombies = 0;
    private int verbleibendeZombiesInWelle = 6;
    
    private boolean welleAktiv = false;
    private boolean inPauseZwischenWellen = false;

    public WaveManager() {
    }

    public void pruefeWellenLogik() {
        // 1. Spiel-Start: Erste Welle aktivieren
        if (!welleAktiv && !inPauseZwischenWellen && aktuelleWelle == 1 && bereitsGespawnteZombies == 0) {
            welleAktiv = true;
            zombiesInWelleSpawnen = 6;
            verbleibendeZombiesInWelle = 6;
        }
        
        // 2. Welle vorbei? Wenn alle verbleibenden Zombies auf 0 sind
        if (welleAktiv && verbleibendeZombiesInWelle <= 0) {
            welleAktiv = false;
            inPauseZwischenWellen = true;
            aktuelleWelle++; 
            
            // 3 Sekunden Pause (CoD Game-Loop-Gefühl)
            runOnce(() -> {
                inPauseZwischenWellen = false;
                welleAktiv = true;
                bereitsGespawnteZombies = 0;
                
                // Originale Call of Duty Skalierung:
                // Welle 1: 6 | Welle 2: 11 | Welle 3: 16 | Welle 4: 21 ...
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