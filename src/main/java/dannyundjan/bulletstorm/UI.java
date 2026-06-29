package dannyundjan.bulletstorm;

import com.almasb.fxgl.dsl.FXGL;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;

/**
 * UI - Benutzeroberfläche (User Interface).
 * Zeigt alle wichtigen Spiel-Informationen auf dem Bildschirm an:
 * - Aktuelle Welle
 * - Zombies im Level
 * - Leben (Herzen)
 * - Munition
 * - Nachlade-Balken
 * - XP-Balken
 * - Credits
 */
public class UI {

    // ===== UI-Elemente =====
    private Text txtWelle;               // "Welle: 1"
    private Text txtZombies;             // "Zombies im Level: 0"
    private Text txtLeben;               // "Leben: ❤❤❤"
    private Text txtMunition;            // "Munition: 6 / 6"
    private Rectangle nachladeBalkenHintergrund;  // Grauer Hintergrund für Nachladebalken
    private Rectangle nachladeBalken;             // Roter Fortschrittsbalken (Nachladen)
    private Rectangle xpHintergrund;              // Grauer Hintergrund für XP-Balken
    private Rectangle xpBalken;                   // Roter XP-Fortschrittsbalken
    private Text txtXPInfo;              // "XP: 0 / 100"
    private Text txtCredits;             // "Credits: 0"

    // ===== Größen-Konstanten =====
    private final double XP_BALKEN_BREITE = 400.0;   // Breite des XP-Balkens
    private final double XP_BALKEN_HOEHE = 30.0;     // Höhe des XP-Balkens
    private final double MUNI_BALKEN_BREITE = 150.0; // Breite des Nachladebalkens
    private final double MUNI_BALKEN_HOEHE = 10.0;   // Höhe des Nachladebalkens

    /**
     * Erstellt alle UI-Elemente und fügt sie der Spiel-Szene hinzu.
     * Wird einmalig zu Spielbeginn aufgerufen.
     */
    public void initUI() {
        // === WELLE (oben links) ===
        txtWelle = new Text("Welle: 1");
        txtWelle.setFont(Font.font("Arial", FontWeight.SEMI_BOLD, 28));
        txtWelle.setFill(Color.RED);
        txtWelle.setX(50);
        txtWelle.setY(55);

        // === ZOMBIES IM LEVEL (oben links) ===
        txtZombies = new Text("Zombies im Level: 0");
        txtZombies.setFont(Font.font("Arial", FontWeight.SEMI_BOLD, 24));
        txtZombies.setFill(Color.RED);
        txtZombies.setX(50);
        txtZombies.setY(95);

        // === LEBEN (oben rechts) ===
        txtLeben = new Text("Leben: ❤❤❤");
        txtLeben.setFont(Font.font("Arial", FontWeight.SEMI_BOLD, 24));
        txtLeben.setFill(Color.RED);
        txtLeben.setX(1600);
        txtLeben.setY(55);

        // === MUNITION (oben rechts) ===
        txtMunition = new Text("Munition: 6 / 6");
        txtMunition.setFont(Font.font("Arial", FontWeight.SEMI_BOLD, 24));
        txtMunition.setFill(Color.RED);
        txtMunition.setX(1600);
        txtMunition.setY(95);

        // === NACHLADE-BALKEN (unter der Munition) ===
        nachladeBalkenHintergrund = new Rectangle(MUNI_BALKEN_BREITE, MUNI_BALKEN_HOEHE, Color.web("#4A4A4A"));
        nachladeBalkenHintergrund.setX(1600);
        nachladeBalkenHintergrund.setY(110);
        nachladeBalkenHintergrund.setVisible(false);  // Standard: unsichtbar

        nachladeBalken = new Rectangle(0, MUNI_BALKEN_HOEHE, Color.RED);
        nachladeBalken.setX(1600);
        nachladeBalken.setY(110);
        nachladeBalken.setVisible(false);  // Standard: unsichtbar

        // === XP-BALKEN (unten in der Mitte) ===
        double balkenX = 1920 / 2.0 - (XP_BALKEN_BREITE / 2.0);  // Mittig positionieren
        double balkenY = 980;

        xpHintergrund = new Rectangle(XP_BALKEN_BREITE, XP_BALKEN_HOEHE, Color.web("#4A4A4A"));
        xpHintergrund.setX(balkenX);
        xpHintergrund.setY(balkenY);
        xpHintergrund.setArcWidth(10);   // Abgerundete Ecken
        xpHintergrund.setArcHeight(10);

        xpBalken = new Rectangle(0, XP_BALKEN_HOEHE, Color.RED);
        xpBalken.setX(balkenX);
        xpBalken.setY(balkenY);
        xpBalken.setArcWidth(10);
        xpBalken.setArcHeight(10);

        // === XP-TEXT (auf dem Balken) ===
        txtXPInfo = new Text("XP: 0 / 100");
        txtXPInfo.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        txtXPInfo.setFill(Color.WHITE);
        txtXPInfo.setX(balkenX + 130);
        txtXPInfo.setY(balkenY + 22);

        // === CREDITS (unter dem XP-Balken) ===
        txtCredits = new Text("Credits: 0");
        txtCredits.setFont(Font.font("Arial", FontWeight.SEMI_BOLD, 26));
        txtCredits.setFill(Color.RED);
        txtCredits.setX(balkenX + 135);
        txtCredits.setY(balkenY + 65);

        // === ALLE UI-ELEMENTE ZUR SZENE HINZUFÜGEN ===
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

    /**
     * Aktualisiert alle UI-Anzeigen.
     * Wird jeden Frame von der Spiel-Schleife aufgerufen.
     */
    public void updateUI(int welle, int zombies, int leben, int muni, int maxMuni,
                         boolean amNachladen, double fortschritt, int xp, int benoetigteXp, int credits) {

        if (txtWelle == null) return;  // Noch nicht initialisiert

        // === WELLE UND ZOMBIES AKTUALISIEREN ===
        txtWelle.setText("Welle: " + welle);
        txtZombies.setText("Zombies im Level: " + zombies);

        // === LEBEN AKTUALISIEREN (Herzen anzeigen) ===
        StringBuilder herzen = new StringBuilder();
        for (int i = 0; i < leben; i++) { herzen.append("\u2764"); }  // ❤ pro Leben
        txtLeben.setText("Leben: " + (herzen.length() == 0 ? "GAME OVER" : herzen.toString()));

        // === MUNITION / NACHLADEN AKTUALISIEREN ===
        if (amNachladen) {
            txtMunition.setText("Nachladen...");
            nachladeBalkenHintergrund.setVisible(true);
            nachladeBalken.setVisible(true);
            nachladeBalken.setWidth(MUNI_BALKEN_BREITE * fortschritt);  // Balkenbreite = Fortschritt in %
        } else {
            txtMunition.setText("Munition: " + muni + " / " + maxMuni);
            nachladeBalkenHintergrund.setVisible(false);
            nachladeBalken.setVisible(false);
        }

        // === XP-BALKEN AKTUALISIEREN ===
        txtXPInfo.setText("XP: " + xp + " / " + benoetigteXp);
        double prozent = Math.min((double) xp / benoetigteXp, 1.0);  // Maximal 100%
        xpBalken.setWidth(XP_BALKEN_BREITE * prozent);

        // === CREDITS AKTUALISIEREN ===
        txtCredits.setText("Credits: " + credits);
    }
}
