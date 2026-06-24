package dannyundjan.bulletstorm;

import com.almasb.fxgl.dsl.FXGL;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.Text;

public class UI {

    private Text wellenText;
    private Text zombieText;
    private Text lebenText; 
    private Text munitionText;
    private Rectangle nachladeBalkenHintergrund;
    private Rectangle nachladeBalkenFuellung;
    private Rectangle xpBalkenFuellung;
    private Text creditsText;

    public void initUI() {
        // --- LINKE SEITE (Rot) ---
        wellenText = new Text();
        wellenText.setFont(Font.font("Arial", 24));
        wellenText.setFill(Color.RED);
        wellenText.setTranslateX(50);
        wellenText.setTranslateY(50);

        zombieText = new Text();
        zombieText.setFont(Font.font("Arial", 24));
        zombieText.setFill(Color.RED);
        zombieText.setTranslateX(50);
        zombieText.setTranslateY(90);

        // --- RECHTE SEITE (Rot) ---
        lebenText = new Text();
        lebenText.setFont(Font.font("Arial", 24));
        lebenText.setFill(Color.RED);
        lebenText.setTranslateX(1650); 
        lebenText.setTranslateY(50);

        munitionText = new Text();
        munitionText.setFont(Font.font("Arial", 24));
        munitionText.setFill(Color.RED);
        munitionText.setTranslateX(1650);
        munitionText.setTranslateY(90);

        // Nachladebalken-Hintergrund
        nachladeBalkenHintergrund = new Rectangle(150, 8, Color.web("#334155"));
        nachladeBalkenHintergrund.setTranslateX(1650);
        nachladeBalkenHintergrund.setTranslateY(110);
        nachladeBalkenHintergrund.setVisible(false);

        // Nachladebalken-Füllung
        nachladeBalkenFuellung = new Rectangle(0, 8, Color.YELLOW);
        nachladeBalkenFuellung.setTranslateX(1650);
        nachladeBalkenFuellung.setTranslateY(110);
        nachladeBalkenFuellung.setVisible(false);

        // --- UNTEN IN DER MITTE (XP-Balken) ---
        double balkenBreite = 600;
        double balkenHoehe = 20;
        double xPos = (1920 / 2.0) - (balkenBreite / 2.0);
        double yPos = 1000;

        Rectangle xpBalkenHintergrund = new Rectangle(balkenBreite, balkenHoehe, Color.web("#334155"));
        xpBalkenHintergrund.setTranslateX(xPos);
        xpBalkenHintergrund.setTranslateY(yPos);
        xpBalkenHintergrund.setArcWidth(10);
        xpBalkenHintergrund.setArcHeight(10);

        xpBalkenFuellung = new Rectangle(0, balkenHoehe, Color.web("#22c55e"));
        xpBalkenFuellung.setTranslateX(xPos);
        xpBalkenFuellung.setTranslateY(yPos);
        xpBalkenFuellung.setArcWidth(10);
        xpBalkenFuellung.setArcHeight(10);

        creditsText = new Text("Verfügbare Credits: 0");
        creditsText.setFont(Font.font("Arial", 20));
        creditsText.setFill(Color.RED);
        creditsText.setTranslateX(xPos);
        creditsText.setTranslateY(yPos - 10);

        FXGL.getGameScene().addUINodes(
            wellenText, zombieText, lebenText, munitionText, 
            nachladeBalkenHintergrund, nachladeBalkenFuellung,
            xpBalkenHintergrund, xpBalkenFuellung, creditsText
        );
    }

    // FIX: Die Munitionsdaten werden jetzt direkt als fertige Werte hier reingereicht!
    public void updateUI(int welle, int lebendeZombies, int leben, int aktuelleSchuesse, int maxMunition, boolean amNachladen, double nachladeFortschritt, int aktuelleXP, int benoetigteXP, int credits) {
        if (wellenText != null) wellenText.setText("Welle: " + welle);
        if (zombieText != null) zombieText.setText("Zombies übrig: " + lebendeZombies);
        
        if (lebenText != null) {
            String herzenSymbole = "";
            for (int i = 0; i < leben; i++) {
                herzenSymbole += "♥ ";
            }
            lebenText.setText("Leben: " + herzenSymbole);
        }
        
        // Munitionsanzeige setzen
        if (munitionText != null) {
            munitionText.setText("Schuss: " + aktuelleSchuesse + " / " + maxMunition);
        }
        
        // Nachladebalken ein- oder ausblenden
        if (nachladeBalkenHintergrund != null && nachladeBalkenFuellung != null) {
            if (amNachladen) {
                nachladeBalkenHintergrund.setVisible(true);
                nachladeBalkenFuellung.setVisible(true);
                nachladeBalkenFuellung.setWidth(150 * nachladeFortschritt);
            } else {
                nachladeBalkenHintergrund.setVisible(false);
                nachladeBalkenFuellung.setVisible(false);
            }
        }
        
        if (creditsText != null) creditsText.setText("Verfügbare Credits: " + credits);

        if (xpBalkenFuellung != null && benoetigteXP > 0) {
            double prozent = (double) aktuelleXP / benoetigteXP;
            if (prozent > 1.0) prozent = 1.0;
            xpBalkenFuellung.setWidth(600 * prozent);
        }
    }
}