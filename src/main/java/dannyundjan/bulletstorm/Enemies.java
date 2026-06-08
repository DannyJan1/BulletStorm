package dannyundjan.bulletstorm;

import static com.almasb.fxgl.dsl.FXGL.*;
import com.almasb.fxgl.entity.Entity;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

public class Enemies {

    private final MainSettings mainSettings;
    
    // Einstellungen für die Wellen
    private int aktuelleWelle = 1;
    private int zombiesInDieseWelle = 5; // Startet fest mit genau 5 Zombies
    private double zombieBasisGeschwindigkeit = 2.0;

    public Enemies(MainSettings mainSettings) {
        this.mainSettings = mainSettings;
    }

    // Startet die allererste Welle
    public void startSpawner() {
        spawnWelle();
    }

    // Spawnt die berechnete Anzahl an Zombies
    private void spawnWelle() {
        for (int i = 0; i < zombiesInDieseWelle; i++) {
            spawnZombieNearPlayer();
        }
    }

    private void spawnZombieNearPlayer() {
        Entity player = mainSettings.getPlayer();
        if (player == null) return;

        java.util.Random random = new java.util.Random();
        double radius = random.nextInt(300) + 400; 
        double winkel = random.nextDouble() * 2 * Math.PI;

        double zombieX = player.getX() + Math.cos(winkel) * radius;
        double zombieY = player.getY() + Math.sin(winkel) * radius;

        entityBuilder()
                .type(MainSettings.Type.ZOMBIE) 
                .at(zombieX, zombieY)
                .viewWithBBox(new Rectangle(30, 30, Color.RED)) 
                .collidable() 
                .buildAndAttach();
    }

    // Bewegt alle Zombies und prüft, ob die Welle vorbei ist
    public void updateMovement() {
        Entity player = mainSettings.getPlayer();
        if (player == null) return;

        // 1. Alle aktuellen Zombies aus der Spielwelt heraussuchen
        var aktuelleZombies = getGameWorld().getEntitiesByType(MainSettings.Type.ZOMBIE);

        // 2. Zombies bewegen
        for (Entity zombie : aktuelleZombies) {
            zombie.translateTowards(player.getCenter(), zombieBasisGeschwindigkeit); 
        }

        // 3. WICHTIG: Prüfen, ob alle Zombies besiegt/weg sind
        if (aktuelleZombies.isEmpty()) {
            // Berechne die nächste Welle, da die alte Welle komplett "gecleart" wurde
            aktuelleWelle = aktuelleWelle + 1;
            
            // Faires Wachstum der Zombie-Anzahl (die besprochene Formel)
            zombiesInDieseWelle = 5 + (int)Math.floor((aktuelleWelle - 1) * 1.5);
            
            // Zombies werden pro Welle ca. 4% schneller
            zombieBasisGeschwindigkeit = zombieBasisGeschwindigkeit * 1.04; 
            
            // Starte die nächste Welle direkt nach dem Clear
            spawnWelle();
        }
    }
}
