package dannyundjan.bulletstorm;

// Statische FXGL-Imports erlauben den direkten Zugriff auf Engine-Befehle (z.B. getGameWorld())
import static com.almasb.fxgl.dsl.FXGL.*;
import com.almasb.fxgl.entity.Entity;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;
import java.util.Random;

/**
 * Die Klasse Enemies verwaltet das Wellen-System, das Spawnen am Bildschirmrand
 * sowie die KI-Bewegung aller Zombies in Richtung des Spielers.
 */
public class Enemies {

    // Referenz auf die Hauptklasse, um Positionsdaten des Spielers abzufragen
    private final MainSettings mainSettings;
    
    // Ein zentrales Random-Objekt für alle Zufallsberechnungen (schont den Arbeitsspeicher)
    private final Random random = new Random();
    
    // Einstellungen für das dynamische Wellen-System
    private int aktuelleWelle = 1;
    private int zombiesInDieseWelle = 5;       // Start-Anzahl der Gegner in Welle 1
    private double zombieBasisGeschwindigkeit = 2.05; // Start-Geschwindigkeit der Gegner
    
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
        if (player == null) return; // Sicherheitsabfrage: Wenn kein Spieler existiert, abbrechen

        // Errechnet einen zufälligen Abstand zum Spieler (zwischen 400 und 700 Pixeln Entfernung)
        double radius = random.nextInt(300) + 500; 
        
        // Errechnet einen zufälligen Winkel im Bogenmaß (0 bis 2 * Pi entspricht 0° bis 360°)
        double winkel = random.nextDouble() * 2 * Math.PI;

        // Trigonometrie: Umwandlung von Polarkoordinaten (Radius/Winkel) in X- und Y-Bildschirmkoordinaten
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

    // Aktualisiert die Bewegung aller Zombies und prüft den Status der Welle (wird jeden Frame aufgerufen)
    public void updateMovement() {
        Entity player = mainSettings.getPlayer();
        if (player == null) return; // Sicherheitsabfrage

        // 1. Holt eine Liste aller aktuell lebenden Zombies aus der FXGL-Spielwelt
        var aktuelleZombies = getGameWorld().getEntitiesByType(MainSettings.Type.ZOMBIE);

        // 2. Bewegt jeden einzelnen Zombie aus der Liste direkt auf die Mitte des Spielers zu
        for (Entity zombie : aktuelleZombies) {
            zombie.translateTowards(player.getCenter(), zombieBasisGeschwindigkeit); 
        }

        // 3. Wenn alle Zombies besiegt wurden und nicht bereits die nächste Welle im Hintergrund lädt
        if (aktuelleZombies.isEmpty() && !welleWirdGeladen) {
            welleWirdGeladen = true; // Aktiviert die Sperre, damit dieser Block nur einmal ausgeführt wird
            
            // Schaltet die Wellen-Nummer eins hoch
            aktuelleWelle = aktuelleWelle + 1;
            
            // Formel für die Skalierung: Erhöht die Zombieanzahl pro Welle mathematisch fair um 1,5
            zombiesInDieseWelle = 5 + (int)Math.floor((aktuelleWelle - 1) * 1.5);
            
            // --- GESCHWINDIGKEITS-LIMIT (BALANCING) ---
            // Begrenzt die maximale Zombie-Geschwindigkeit auf 5.2 (Spieler läuft mit 5.0)
            double maxZombieGeschwindigkeit = 5.2; 
            
            // Wenn das Limit noch nicht erreicht ist, werden die Zombies um 2% schneller
            if (zombieBasisGeschwindigkeit < maxZombieGeschwindigkeit) {
                zombieBasisGeschwindigkeit = zombieBasisGeschwindigkeit * 1.02; 
                
                // Falls die Multiplikation knapp über das Limit geschossen ist, wird es hier exakt abgefangen
                if (zombieBasisGeschwindigkeit > maxZombieGeschwindigkeit) {
                    zombieBasisGeschwindigkeit = maxZombieGeschwindigkeit;
                }
            }
            // ------------------------------------------
            
            // Ein eingebauter FXGL-Timer: Wartet exakt 2 Sekunden, um dem Spieler eine Pause zu gönnen
            runOnce(() -> {
                spawnWelle(); // Startet nach Ablauf der Zeit die frisch berechnete Welle
            }, Duration.seconds(0.0));
        }
    }
}