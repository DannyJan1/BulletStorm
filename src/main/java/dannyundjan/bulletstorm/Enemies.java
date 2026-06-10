package dannyundjan.bulletstorm;

import static com.almasb.fxgl.dsl.FXGL.*;
import com.almasb.fxgl.entity.Entity;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;
import java.util.List;
import java.util.Random;

/**
 * Die Klasse Enemies verwaltet das Wellen-System, das Spawnen am Bildschirmrand
 * sowie die KI-Bewegung samt gegenseitiger Kollisions-Vermeidung (Horden-Verhalten).
 */
public class Enemies {

    private final MainSettings mainSettings;
    
    // Ein zentrales Random-Objekt für alle Zufallsberechnungen (schont den Arbeitsspeicher)
    private final Random random = new Random();
    
    // Einstellungen für das dynamische Wellen-System
    private int aktuelleWelle = 1;
    private int zombiesInDieseWelle = 5;         // Start-Anzahl der Gegner in Welle 1
    private double zombieBasisGeschwindigkeit = 2.05;   // Start-Geschwindigkeit der Gegner
    
    // Sicherheits-Sperre (Flag): Verhindert, dass eine neue Welle im selben Frame mehrfach startet
    private boolean welleWirdGeladen = false; 

    // Konstruktor: Verknüpft den Manager beim Start mit der MainSettings-Instanz
    public Enemies(MainSettings mainSettings) {
        this.mainSettings = mainSettings;
    }

    // Startet die allererste Welle beim Spielbeginn
    public void startSpawner() {
        spawnWelle();
    }

    // Schleife, die genau so viele Zombies erzeugt, wie für die aktuelle Welle berechnet wurden
    private void spawnWelle() {
        welleWirdGeladen = false; // Die Welle ist aktiv geladen, Sperre wird aufgehoben
        for (int i = 0; i < zombiesInDieseWelle; i++) {
            spawnZombieNearPlayer();
        }
    }

    // Berechnet eine zufällige Position in einem Kreis-Ring um den Spieler herum
    private void spawnZombieNearPlayer() {
        Entity player = mainSettings.getPlayer();
        if (player == null) return; // Sicherheitsabfrage

        // Errechnet einen zufälligen Abstand zum Spieler (Euer getestetes Balancing)
        double radius = random.nextInt(200) + 750; 
        
        // Errechnet einen zufälligen Winkel im Bogenmaß (0 bis 2 * Pi entspricht 0° bis 360°)
        double winkel = random.nextDouble() * 2 * Math.PI;

        // Trigonometrie: Umwandlung von Polarkoordinaten in X- und Y-Bildschirmkoordinaten
        double zombieX = player.getX() + Math.cos(winkel) * radius;
        double zombieY = player.getY() + Math.sin(winkel) * radius;

        // Erstellt die Zombie-Entität mithilfe des FXGL Entity-Builders
        entityBuilder()
                .type(MainSettings.Type.ZOMBIE) // Setzt den Typ für die Kollisionserkennung
                .at(zombieX, zombieY)           // Platziert den Zombie auf den berechneten Koordinaten
                .viewWithBBox(new Rectangle(30, 30, Color.RED)) // Verpasst ihm eine rote Box und Hitbox
                .collidable()                   // Aktiviert die physikalische Berührungs-Erkennung
                .buildAndAttach();              // Erzeugt den Zombie und fügt ihn der Spielwelt hinzu
    }

    // Aktualisiert die Bewegung aller Zombies, berechnet Horden-Abstoßung und prüft Wellenstatus
    public void updateMovement() {
        Entity player = mainSettings.getPlayer();
        if (player == null) return; // Sicherheitsabfrage

        // 1. Holt eine Liste aller aktuell lebenden Zombies aus der FXGL-Spielwelt
        List<Entity> aktuelleZombies = getGameWorld().getEntitiesByType(MainSettings.Type.ZOMBIE);

        // 2. BEWEGUNG UND ABSTOẞUNG (Jans Horden-Logik integriert)
        for (Entity zombieA : aktuelleZombies) {
            // Richtung Vektor zum Spieler berechnen
            double zuSpielerX = player.getCenter().getX() - zombieA.getCenter().getX();
            double zuSpielerY = player.getCenter().getY() - zombieA.getCenter().getY();

            // Satz des Pythagoras, um die echte Distanz zum Spieler zu berechnen
            double distanzZuSpieler = Math.sqrt(zuSpielerX * zuSpielerX + zuSpielerY * zuSpielerY);

            // Startwerte für die Bewegung in diesem Frame (0.0 bedeutet Stillstand)
            double bewegungX = 0;
            double bewegungY = 0;

            // Wenn der Zombie nicht exakt auf dem Spieler steht, Richtung normieren und Geschwindigkeit anwenden
            if (distanzZuSpieler > 0) {
                bewegungX = (zuSpielerX / distanzZuSpieler) * zombieBasisGeschwindigkeit;
                bewegungY = (zuSpielerY / distanzZuSpieler) * zombieBasisGeschwindigkeit;
            }

            // Schleife über alle ANDEREN Zombies, um Überlappungen zu verhindern (Separation)
            for (Entity zombieB : aktuelleZombies) {
                if (zombieA == zombieB) continue; // Sich selbst nicht wegdrücken

                // Wenn sich zwei Zombies laut Hitbox berühren, drücken wir sie auseinander
                if (zombieA.isColliding(zombieB)) {
                    double dx = zombieA.getX() - zombieB.getX();
                    double dy = zombieA.getY() - zombieB.getY();
                    double abstand = Math.sqrt(dx * dx + dy * dy);

                    // Falls sie exakt aufeinander spawnen, erzeugen wir einen minimalen Zufallsschubs
                    if (abstand == 0) {
                        dx = random.nextDouble() - 0.5;
                        dy = random.nextDouble() - 0.5;
                        abstand = Math.sqrt(dx * dx + dy * dy);
                    }

                    // Kraft berechnen: Je näher sie sich sind, desto stärker drücken sie sich weg
                    double abstossStaerke = 0.8;
                    bewegungX += (dx / abstand) * abstossStaerke;
                    bewegungY += (dy / abstand) * abstossStaerke;
                }
            }

            // Erst nach Berechnung aller Kräfte den Zombie final auf dem Bildschirm bewegen
            zombieA.translateX(bewegungX);
            zombieA.translateY(bewegungY);
        }

        // 3. PRÜFEN, OB DIE WELLE VORBEI IST (Mit eurer Atempause-Sperre)
        if (aktuelleZombies.isEmpty() && !welleWirdGeladen) {
            welleWirdGeladen = true; // Aktiviert die Sperre
            
            // Schaltet die Wellen-Nummer eins hoch
            aktuelleWelle = aktuelleWelle + 1;
            
            // Formel für die Skalierung der Gegneranzahl pro Welle (Anstieg um 1.5)
            zombiesInDieseWelle = 5 + (int)Math.floor((aktuelleWelle - 1) * 1.5);
            
            // --- GESCHWINDIGKEITS-LIMIT (Euer Balancing: Limit 5.1, Steigerung um 3%) ---
            double maxZombieGeschwindigkeit = 5.1; 
            
            if (zombieBasisGeschwindigkeit < maxZombieGeschwindigkeit) {
                zombieBasisGeschwindigkeit = zombieBasisGeschwindigkeit * 1.03; 
                
                // Exaktes Abfangen am Limit-Deckel
                if (zombieBasisGeschwindigkeit > maxZombieGeschwindigkeit) {
                    zombieBasisGeschwindigkeit = maxZombieGeschwindigkeit;
                }
            }
            // --------------------------------------------------------------------------
            
            // Ein eingebauter FXGL-Timer: Wartet exakt 2.5 Sekunden, bevor die neue Welle kommt
            runOnce(() -> {
                spawnWelle();
            }, Duration.seconds(2.5));
        }
    }

    // --- INTERFACES FÜR DIE UI-KLASSE (GETTER) ---
    
    /**
     * @return Gibt die aktuelle Wellen-Nummer zurück
     */
    public int getAktuelleWelle() {
        return aktuelleWelle;
    }

    /**
     * Ermittelt die Anzahl der Zombies, die aktuell in der Spielwelt existieren.
     * @return Anzahl der lebenden Zombies
     */
    public int getLebendeZombiesAnzahl() {
        return getGameWorld().getEntitiesByType(MainSettings.Type.ZOMBIE).size();
    }
}