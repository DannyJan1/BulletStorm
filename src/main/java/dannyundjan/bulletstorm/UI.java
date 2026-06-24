package dannyundjan.bulletstorm;

import static com.almasb.fxgl.dsl.FXGL.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.Text;

/**
 * Verwaltet alle Bildschirmanzeigen, inklusive Leben, Wellen und der neuen Munitionsanzeige.
 */
public class UI {

    private Text txtWelle;
    private Text txtZombies;
    private Text txtLeben;
    
    // Neue Elemente für das Magazin
    private Text txtMunition;
    private Rectangle nachladeBalkenHintergrund;
    private Rectangle nachladeBalkenFortschritt;

    public void initUI() {
        // 1. Wellen Text
        txtWelle = new Text();
        txtWelle.setFont(Font.font("Arial", 28));
        txtWelle.setFill(Color.RED);
        txtWelle.setX(50);
        txtWelle.setY(50);

        // 2. Zombie Text
        txtZombies = new Text();
        txtZombies.setFont(Font.font("Arial", 24));
        txtZombies.setFill(Color.RED);
        txtZombies.setX(50);
        txtZombies.setY(90);

        // 3. Lebensanzeige (Herzen)
        txtLeben = new Text();
        txtLeben.setFont(Font.font("Arial", 26));
        txtLeben.setFill(Color.RED);
        txtLeben.setX(1650); 
        txtLeben.setY(50);

        // 4. NEU: Munitions-Text direkt unter den Leben
        txtMunition = new Text();
        txtMunition.setFont(Font.font("Arial", 24));
        txtMunition.setFill(Color.ORANGE);
        txtMunition.setX(1650);
        txtMunition.setY(90);

        // 5. NEU: Visueller Nachlade-Balken (Rahmen)
        nachladeBalkenHintergrund = new Rectangle(150, 15, Color.rgb(50, 50, 50, 0.8));
        nachladeBalkenHintergrund.setX(1650);
        nachladeBalkenHintergrund.setY(110);
        nachladeBalkenHintergrund.setVisible(false); // Am Anfang unsichtbar

        // 6. NEU: Der innere, sich füllende Balken
        nachladeBalkenFortschritt = new Rectangle(0, 15, Color.ORANGE);
        nachladeBalkenFortschritt.setX(1650);
        nachladeBalkenFortschritt.setY(110);
        nachladeBalkenFortschritt.setVisible(false);

        // Alle Elemente auf dem Screen platzieren
        getGameScene().addUINodes(
            txtWelle, txtZombies, txtLeben, 
            txtMunition, nachladeBalkenHintergrund, nachladeBalkenFortschritt
        );
    }

    public void updateUI(int welle, int zombiesAnzahl) {
        if (txtWelle != null) txtWelle.setText("Welle: " + welle);
        if (txtZombies != null) txtZombies.setText("Zombies übrig: " + zombiesAnzahl);

        var playerOptional = getGameWorld().getSingletonOptional(MainSettings.Type.PLAYER);
        if (playerOptional.isPresent()) {
            var player = playerOptional.get();

            // Leben aktualisieren
            if (txtLeben != null && player.hasComponent(HealthComponent.class)) {
                int aktuelleLeben = player.getComponent(HealthComponent.class).getLeben();
                String herzen = "";
                for (int i = 0; i < aktuelleLeben; i++) {
                    herzen += "❤ ";
                }
                txtLeben.setText("Leben: " + herzen);
            }

            // DYNAMISCHE MUNITIONS- UND NACHLADE-ANZEIGE
            if (player.hasComponent(AttackComponent.class)) {
                AttackComponent atk = player.getComponent(AttackComponent.class);

                if (atk.istAmNachladen()) {
                    // Während des Nachladens Text ändern und Balken einblenden
                    if (txtMunition != null) txtMunition.setText("Lade nach...");
                    
                    if (nachladeBalkenHintergrund != null && nachladeBalkenFortschritt != null) {
                        nachladeBalkenHintergrund.setVisible(true);
                        nachladeBalkenFortschritt.setVisible(true);
                        
                        // Balken-Breite basierend auf dem Fortschritt (0.0 bis 1.0) berechnen
                        nachladeBalkenFortschritt.setWidth(150 * atk.getNachladeFortschritt());
                    }
                } else {
                    // Normaler Zustand: Munition anzeigen, Balken verstecken
                    if (txtMunition != null) {
                        txtMunition.setText("Munition: " + atk.getAktuelleMunition() + " / " + atk.getMaxMagazin());
                    }
                    if (nachladeBalkenHintergrund != null && nachladeBalkenFortschritt != null) {
                        nachladeBalkenHintergrund.setVisible(false);
                        nachladeBalkenFortschritt.setVisible(false);
                    }
                }
            }
        }
    }
}