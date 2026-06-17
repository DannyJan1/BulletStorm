package dannyundjan.bulletstorm;

import static com.almasb.fxgl.dsl.FXGL.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.Text;

/**
 * Verwaltet alle Bildschirmanzeigen (In-Game Overlay) wie Leben, Wellen und Gegnerzahlen.
 */
public class UI {

    private Text txtWelle;
    private Text txtZombies;
    private Text txtLeben;

    /**
     * Initialisiert die grafischen Text-Elemente und fügt sie dem Spielbildschirm hinzu.
     */
    public void initUI() {
        // 1. Text für die aktuelle Welle erstellen
        txtWelle = new Text();
        txtWelle.setFont(Font.font("Arial", 28));
        txtWelle.setFill(Color.RED);
        txtWelle.setX(50);
        txtWelle.setY(50);

        // 2. Text für die verbleibenden Zombies erstellen
        txtZombies = new Text();
        txtZombies.setFont(Font.font("Arial", 26));
        txtZombies.setFill(Color.RED);
        txtZombies.setX(50);
        txtZombies.setY(90);

        // 3. Text für die Lebensanzeige erstellen (Rot gefärbt)
        txtLeben = new Text();
        txtLeben.setFont(Font.font("Arial", 28));
        txtLeben.setFill(Color.RED);
        txtLeben.setX(1650); // Oben rechts auf dem 1920er Bildschirm
        txtLeben.setY(50);

        // Fügt alle drei Anzeigen direkt der Spiel-Oberfläche hinzu
        getGameScene().addUINodes(txtWelle, txtZombies, txtLeben);
    }

    /**
     * Aktualisiert die Anzeigen live in jedem Frame.
     */
    public void updateUI(int welle, int zombiesAnzahl) {
        if (txtWelle != null) {
            txtWelle.setText("Welle: " + welle);
        }
        
        if (txtZombies != null) {
            txtZombies.setText("Zombies übrig: " + zombiesAnzahl);
        }

        // --- REINE HERZENANZEIGE OHNE VIERECK-FEHLER ---
        if (txtLeben != null) {
            var player = getGameWorld().getSingletonOptional(MainSettings.Type.PLAYER);
            
            if (player.isPresent() && player.get().hasComponent(HealthComponent.class)) {
                int aktuelleLeben = player.get().getComponent(HealthComponent.class).getLeben();
                
                // Wir nutzen hier das saubere Unicode-Herz \u2764, um den Fehler zu umgehen
                String herzen = "";
                for (int i = 0; i < aktuelleLeben; i++) {
                    herzen += "❤ "; 
                }
                
                // Setzt den Text komplett ohne störende Zusatzzeichen
                txtLeben.setText("Leben: " + herzen);
            }
        }
    }
}