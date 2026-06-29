package dannyundjan.bulletstorm;

// ===== JavaFX- und FXGL-Imports =====
import com.almasb.fxgl.dsl.FXGL;
import com.almasb.fxgl.scene.SubScene;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;

/**
 * INVENTORY MENU - Das Inventar-Menü.
 * Zeigt dem Spieler alle aktuellen Werte und Upgrades an.
 * Wird mit Taste "Q" geöffnet und als SubScene über das Spiel gelegt.
 */
public class InventoryMenu extends SubScene {

    private final MainSettings mainApp;  // Referenz zur Hauptklasse (zum Schließen)

    public InventoryMenu(MainSettings mainApp, UpgradeSystem upgrades, CurrencyManager currency) {
        this.mainApp = mainApp;

        // === HINTERGRUND ===
        Rectangle bg = new Rectangle(520, 490, Color.web("#2b2b2b"));
        bg.setStroke(Color.GRAY);
        bg.setStrokeWidth(5);
        bg.setArcWidth(15);
        bg.setArcHeight(15);

        // === TITEL ===
        Text titel = new Text("DEIN INVENTAR");
        titel.setFont(Font.font("Arial", FontWeight.BOLD, 22));
        titel.setFill(Color.GOLD);

        // === ANZEIGEN ===
        // Spieler-Level und Credits
        Text txtLevel = createText("Spieler Level: " + currency.getAktuellesLevel()
                + "  |  Credits: " + currency.getCredits());

        // Waffenschaden (Stufe und aktueller Wert)
        Text txtSchaden   = createText("Waffenschaden:       Stufe " + upgrades.getSchadenStufe()
                + "  (" + upgrades.getWaffenSchaden() + " Schaden)");
        // Magazingröße
        Text txtMagazin   = createText("Magazingröße:        Stufe " + upgrades.getMagazinStufe()
                + "  (" + upgrades.getMaxMagazin() + " Schuss)");
        // Nachladegeschwindigkeit
        Text txtNachladen = createText("Nachladetempo:       Stufe " + upgrades.getNachladeStufe()
                + "  (" + String.format("%.1f", upgrades.getNachladeZeit()) + "s)");
        // Maximale Leben
        Text txtLeben     = createText("Max. Herzen:         Stufe " + upgrades.getLebenStufe()
                + "  (" + upgrades.getMaxLeben() + " Herzen)");
        // Piercing-Status
        Text txtPiercing  = createText("Durchschlag:         "
                + (upgrades.hatPiercing() ? "✔ FREIGESCHALTET" : "✘ Gesperrt"));

        // Schockwelle-Status (mit Cooldown-Anzeige)
        String schockStatus;
        if (!upgrades.hatSchockwelle()) {
            schockStatus = "✘ Gesperrt";
        } else if (upgrades.istSchockwelleBereit()) {
            schockStatus = "✔ BEREIT  [Taste F]";
        } else {
            schockStatus = "⏱ COOLDOWN  (" + String.format("%.1f", upgrades.getAktuellenCooldown()) + "s)";
        }
        Text txtSchockwelle = createText("Fähigkeit Schockwelle: " + schockStatus);

        // Hilfetext
        Text txtHilfe = new Text("E = Shop  |  Q = Inventar  |  F = Schockwelle  |  ESC = Menü");
        txtHilfe.setFont(Font.font("Arial", 13));
        txtHilfe.setFill(Color.DARKGRAY);

        // === SCHLIEßEN-BUTTON ===
        Button closeBtn = new Button("Schließen  [Q]");
        closeBtn.setPrefWidth(350);
        closeBtn.setFont(Font.font(14));
        closeBtn.setOnAction(e -> schliessen());

        // === LAYOUT ===
        VBox layout = new VBox(12, titel, txtLevel, txtSchaden, txtMagazin,
                txtNachladen, txtLeben, txtPiercing, txtSchockwelle, txtHilfe, closeBtn);
        layout.setAlignment(Pos.CENTER);

        // Container zentrieren
        StackPane container = new StackPane(bg, layout);
        container.setPrefSize(1920, 1080);
        container.setAlignment(Pos.CENTER);

        getContentRoot().getChildren().add(container);

        // Taste "Q" schließt das Inventar ebenfalls
        getContentRoot().addEventFilter(KeyEvent.KEY_PRESSED, e -> {
            if (e.getCode() == KeyCode.Q) {
                schliessen();
                e.consume();
            }
        });
    }

    /**
     * Hilfsmethode: Erstellt einen Text mit einheitlichem Stil.
     */
    private Text createText(String inhalt) {
        Text t = new Text(inhalt);
        t.setFont(Font.font("Courier New", 15));
        t.setFill(Color.LIGHTGRAY);
        return t;
    }

    // ===== SubScene-Methoden zum Anzeigen/Schließen =====
    public void anzeigen()  { FXGL.getSceneService().pushSubScene(this); }
    public void schliessen() {
        FXGL.getSceneService().popSubScene();
        if (mainApp != null) mainApp.setInventoryOffen(false);
    }
}
