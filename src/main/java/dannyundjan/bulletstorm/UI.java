package dannyundjan.bulletstorm;

import com.almasb.fxgl.dsl.FXGL;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;

public class UI {

    // Links oben
    private Text txtWelle;
    private Text txtZombies;

    // Rechts oben
    private Text txtLeben;
    private Text txtMunition;
    private Rectangle nachladeBalkenHintergrund;
    private Rectangle nachladeBalken;

    // Mitte unten
    private Rectangle xpHintergrund;
    private Rectangle xpBalken;
    private Text txtXPInfo;
    private Text txtCredits;

    private final double BALKEN_BREITE = 400.0;
    private final double BALKEN_HOEHE = 30.0;
    
    // Maße für den neuen Nachlade-Balken rechts oben
    private final double MUNI_BALKEN_BREITE = 150.0;
    private final double MUNI_BALKEN_HOEHE = 10.0;

    public void initUI() {
        // --- LINKS OBEN ---
        txtWelle = new Text("Welle: 1");
        txtWelle.setFont(Font.font("Arial", FontWeight.SEMI_BOLD, 28));
        txtWelle.setFill(Color.RED);
        txtWelle.setX(50);
        txtWelle.setY(55);

        txtZombies = new Text("Zombies im Level: 0");
        txtZombies.setFont(Font.font("Arial", FontWeight.SEMI_BOLD, 24));
        txtZombies.setFill(Color.RED);
        txtZombies.setX(50);
        txtZombies.setY(95);

        // --- RECHTS OBEN ---
        txtLeben = new Text("Leben: ❤❤❤");
        txtLeben.setFont(Font.font("Arial", FontWeight.SEMI_BOLD, 24));
        txtLeben.setFill(Color.RED);
        txtLeben.setX(1600);
        txtLeben.setY(55);

        txtMunition = new Text("Munition: 6 / 6");
        txtMunition.setFont(Font.font("Arial", FontWeight.SEMI_BOLD, 24));
        txtMunition.setFill(Color.RED);
        txtMunition.setX(1600);
        txtMunition.setY(95);

        // Neuer grafischer Nachladebalken (wird unter dem Munitionstext platziert)
        nachladeBalkenHintergrund = new Rectangle(MUNI_BALKEN_BREITE, MUNI_BALKEN_HOEHE, Color.web("#4A4A4A"));
        nachladeBalkenHintergrund.setX(1600);
        nachladeBalkenHintergrund.setY(110);
        nachladeBalkenHintergrund.setVisible(false); // Standardmäßig unsichtbar

        nachladeBalken = new Rectangle(0, MUNI_BALKEN_HOEHE, Color.RED);
        nachladeBalken.setX(1600);
        nachladeBalken.setY(110);
        nachladeBalken.setVisible(false);

        // --- MITTE UNTEN ---
        double balkenX = 1920 / 2.0 - (BALKEN_BREITE / 2.0);
        double balkenY = 980;

        xpHintergrund = new Rectangle(BALKEN_BREITE, BALKEN_HOEHE, Color.web("#4A4A4A"));
        xpHintergrund.setX(balkenX);
        xpHintergrund.setY(balkenY);
        xpHintergrund.setArcWidth(10);
        xpHintergrund.setArcHeight(10);

        xpBalken = new Rectangle(0, BALKEN_HOEHE, Color.RED);
        xpBalken.setX(balkenX);
        xpBalken.setY(balkenY);
        xpBalken.setArcWidth(10);
        xpBalken.setArcHeight(10);

        txtXPInfo = new Text("XP: 0 / 100");
        txtXPInfo.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        txtXPInfo.setFill(Color.WHITE);
        txtXPInfo.setX(balkenX + 130);
        txtXPInfo.setY(balkenY + 22);

        txtCredits = new Text("Credits: 0");
        txtCredits.setFont(Font.font("Arial", FontWeight.SEMI_BOLD, 26));
        txtCredits.setFill(Color.RED);
        txtCredits.setX(balkenX + 135);
        txtCredits.setY(balkenY + 65);

        // Hinzufügen zur Szene
        FXGL.getGameScene().addUINode(txtWelle);
        FXGL.getGameScene().addUINode(txtZombies);
        FXGL.getGameScene().addUINode(txtLeben);
        FXGL.getGameScene().addUINode(txtMunition);
        FXGL.getGameScene().addUINode(nachladeBalkenHintergrund);
        FXGL.getGameScene().addUINode(nachladeBalken);
        FXGL.getGameScene().addUINode(xpHintergrund);
        FXGL.getGameScene().addUINode(xpBalken);
        FXGL.getGameScene().addUINode(txtXPInfo);
        FXGL.getGameScene().addUINode(txtCredits);
    }

    public void updateUI(int welle, int zombies, int leben, int muni, int maxMuni, 
                         boolean amNachladen, double fortschritt, int xp, int benoetigteXp, int credits) {
        
        if (txtWelle != null) txtWelle.setText("Welle: " + welle);
        if (txtZombies != null) txtZombies.setText("Zombies im Level: " + zombies);

        if (txtLeben != null) {
            StringBuilder herzen = new StringBuilder();
            for (int i = 0; i < leben; i++) { herzen.append("❤"); }
            txtLeben.setText("Leben: " + (herzen.length() == 0 ? "GAME OVER" : herzen.toString()));
        }

        // Munition und Nachlade-Balken Steuerung
        if (txtMunition != null && nachladeBalken != null && nachladeBalkenHintergrund != null) {
            if (amNachladen) {
                txtMunition.setText("Nachladen...");
                nachladeBalkenHintergrund.setVisible(true);
                nachladeBalken.setVisible(true);
                nachladeBalken.setWidth(MUNI_BALKEN_BREITE * fortschritt); // Füllt sich basierend auf der Zeit
            } else {
                txtMunition.setText("Munition: " + muni + " / " + maxMuni);
                nachladeBalkenHintergrund.setVisible(false);
                nachladeBalken.setVisible(false);
            }
        }

        if (txtXPInfo != null && xpBalken != null && benoetigteXp > 0) {
            txtXPInfo.setText("XP: " + xp + " / " + benoetigteXp);
            double prozent = (double) xp / benoetigteXp;
            if (prozent > 1.0) prozent = 1.0;
            xpBalken.setWidth(BALKEN_BREITE * prozent);
        }

        if (txtCredits != null) txtCredits.setText("Credits: " + credits);
    }
}