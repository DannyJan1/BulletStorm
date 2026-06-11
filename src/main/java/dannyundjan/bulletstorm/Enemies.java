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

    // ==========================================
    // 1. VARIABLEN & ABHÄNGIGKEITEN
    // ==========================================
    private final MainSettings mainSettings;
    private final Random random = new Random(); // Zentrales Zufallsobjekt
    
    private int aktuelleWelle = 1;
    private int zombiesInDieseWelle = 5;         
    private double zombieBasisGeschwindigkeit = 2.05;   
    private boolean welleWirdGeladen = false; // Sperre gegen Doppel-Trigger

    // ==========================================
    // 2. KONSTRUKTOR & START-METHODEN
    // ==========================================
    public Enemies(MainSettings mainSettings) {
        this.mainSettings = mainSettings;
    }

    /**
     * Startet die allererste Welle beim Spielbeginn.
     */
    public void startSpawner() {
        spawnWelle();
    }

    // ==========================================
    // 3. [ZOMBIE-SPAWNER] (Rechteckige Logik)
    // ==========================================
    
    /**
     * Schleife erzeugt die genaue Anzahl an Zombies für die aktuelle Welle.
     */
    private void spawnWelle() {
        welleWirdGeladen = false; 
        for (int i = 0; i < zombiesInDieseWelle; i++) {
            spawnZombieNearPlayer();
        }
    }

    /**
     * Spawnt Zombies in einem Rechteck knapp außerhalb des sichtbaren Bildschirms (1920x1080).
     */
    private void spawnZombieNearPlayer() {
        double breite = 1920;
        double hoehe = 1080;
        double offset = 50; // Abstand außerhalb des sichtbaren Feldes in Pixeln

        double zombieX = 0;
        double zombieY = 0;

        // Bestimmt per Zufall (0-3), von welcher Himmelsrichtung die Zombies einlaufen
        int kante = random.nextInt(4);

        switch (kante) {
            case 0: // OBEN außerhalb des Bildschirms
                zombieX = random.nextDouble() * breite; 
                zombieY = -offset;                      
                break;
                
            case 1: // UNTEN außerhalb des Bildschirms
                zombieX = random.nextDouble() * breite; 
                zombieY = hoehe + offset;               
                break;
                
            case 2: // LINKS außerhalb des Bildschirms
                zombieX = -offset;                      
                zombieY = random.nextDouble() * hoehe;  
                break;
                
            case 3: // RECHTS außerhalb des Bildschirms
                zombieX = breite + offset;              
                zombieY = random.nextDouble() * hoehe;  
                break;
        }

        // Erstellt die rote Zombie-Box in FXGL
        entityBuilder()
                .type(MainSettings.Type.ZOMBIE) 
                .at(zombieX, zombieY)           
                .viewWithBBox(new Rectangle(30, 30, Color.RED)) 
                .collidable()                   
                .buildAndAttach();              
    }

    // ==========================================
    // 4. [BEWEGUNGS-LOGIK & HORDEN-KOLLISION]
    // ==========================================
    
    /**
     * Berechnet jeden Frame die Bewegung der Zombies zum Spieler inklusive Jans Abstoßungs-Formel.
     */
    public void updateMovement() {
        Entity player = mainSettings.getPlayer();
        if (player == null) return; 

        // Liste aller lebenden Zombies holen
        List<Entity> aktuelleZombies = getGameWorld().getEntitiesByType(MainSettings.Type.ZOMBIE);

        for (Entity zombieA : aktuelleZombies) {
            // Schritt A: Vektor und Distanz zum Spieler berechnen
            double zuSpielerX = player.getCenter().getX() - zombieA.getCenter().getX();
            double zuSpielerY = player.getCenter().getY() - zombieA.getCenter().getY();
            double distanzZuSpieler = Math.sqrt(zuSpielerX * zuSpielerX + zuSpielerY * zuSpielerY);

            double bewegungX = 0;
            double bewegungY = 0;

            if (distanzZuSpieler > 0) {
                bewegungX = (zuSpielerX / distanzZuSpieler) * zombieBasisGeschwindigkeit;
                bewegungY = (zuSpielerY / distanzZuSpieler) * zombieBasisGeschwindigkeit;
            }

            // Schritt B: Jans Horden-Kollision (Zombies drücken sich gegenseitig weg)
            for (Entity zombieB : aktuelleZombies) {
                if (zombieA == zombieB) continue; 

                if (zombieA.isColliding(zombieB)) {
                    double dx = zombieA.getX() - zombieB.getX();
                    double dy = zombieA.getY() - zombieB.getY();
                    double abstand = Math.sqrt(dx * dx + dy * dy);

                    if (abstand == 0) {
                        dx = random.nextDouble() - 0.5;
                        dy = random.nextDouble() - 0.5;
                        abstand = Math.sqrt(dx * dx + dy * dy);
                    }

                    double abstossStaerke = 0.8;
                    bewegungX += (dx / abstand) * abstossStaerke;
                    bewegungY += (dy / abstand) * abstossStaerke;
                }
            }

            // Schritt C: Bewegung anwenden
            zombieA.translateX(bewegungX);
            zombieA.translateY(bewegungY);
        }

        // ==========================================
        // 5. [WELLEN-SYSTEM] (Nächste Welle triggern)
        // ==========================================
        if (aktuelleZombies.isEmpty() && !welleWirdGeladen) {
            welleWirdGeladen = true; 
            aktuelleWelle = aktuelleWelle + 1; // Wellen-Zähler erhöhen
            
            // Zombie-Anzahl skalieren (+1.5 pro Welle)
            zombiesInDieseWelle = 5 + (int)Math.floor((aktuelleWelle - 1) * 1.5);
            
            // Geschwindigkeits-Steigerung um 3% bis maximal 5.1
            double maxZombieGeschwindigkeit = 5.1; 
            if (zombieBasisGeschwindigkeit < maxZombieGeschwindigkeit) {
                zombieBasisGeschwindigkeit = zombieBasisGeschwindigkeit * 1.03; 
                if (zombieBasisGeschwindigkeit > maxZombieGeschwindigkeit) {
                    zombieBasisGeschwindigkeit = maxZombieGeschwindigkeit;
                }
            }
            
            // 2.5 Sekunden Pause vor der nächsten Welle
            runOnce(() -> {
                spawnWelle();
            }, Duration.seconds(2.5));
        }
    }

    // ==========================================
    // 6. SCHNITTSTELLEN (GETTER FÜR UI)
    // ==========================================
    public int getAktuelleWelle() {
        return aktuelleWelle;
    }

    public int getLebendeZombiesAnzahl() {
        return getGameWorld().getEntitiesByType(MainSettings.Type.ZOMBIE).size();
    }
}