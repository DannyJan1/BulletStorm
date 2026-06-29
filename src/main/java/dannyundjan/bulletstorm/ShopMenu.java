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
 * SHOP MENU - Das Shop-Menü.
 * Hier kann der Spieler seine Credits für Upgrades ausgeben.
 * Wird mit Taste "E" geöffnet und als SubScene über das Spiel gelegt.
 */
public class ShopMenu extends SubScene {

    private final MainSettings mainApp;       // Referenz zur Hauptklasse
    private final CurrencyManager currency;   // Zugriff auf Credits
    private final UpgradeSystem upgrades;     // Zugriff auf Upgrade-Daten
    private final ShopManager shopManager;    // Zugriff auf die aktuelle Shop-Auswahl

    public ShopMenu(MainSettings mainApp, CurrencyManager currency, UpgradeSystem upgrades, ShopManager shopManager) {
        this.mainApp = mainApp;
        this.currency = currency;
        this.upgrades = upgrades;
        this.shopManager = shopManager;

        // === HINTERGRUND des Shop-Fensters ===
        Rectangle shopHintergrund = new Rectangle(550, 520, Color.LIGHTGRAY);
        shopHintergrund.setStroke(Color.DARKGRAY);
        shopHintergrund.setStrokeWidth(5);

        // === TITEL ===
        Text titel = new Text("UPGRADE SHOP");
        titel.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        titel.setFill(Color.BLACK);

        // === LAYOUT (vertikale Anordnung) ===
        VBox shopLayout = new VBox(20);
        shopLayout.setAlignment(Pos.CENTER);
        shopLayout.getChildren().add(titel);

        // Für jedes Upgrade in der aktuellen Auswahl einen Button erstellen
        for (ShopManager.UpgradeTyp typ : shopManager.getAktuelleAuswahl()) {
            Button btn = erstelleUpgradeButton(typ);
            if (btn != null) shopLayout.getChildren().add(btn);
        }

        // === SCHLIEßEN-BUTTON ===
        Button exitBtn = new Button("Shop verlassen");
        exitBtn.setPrefWidth(450);
        exitBtn.setFont(Font.font(16));
        exitBtn.setStyle("-fx-background-color: #ff9999;");
        exitBtn.setOnAction(e -> schliessen());
        shopLayout.getChildren().add(exitBtn);

        // Container zentrieren
        StackPane zentrierterContainer = new StackPane(shopHintergrund, shopLayout);
        zentrierterContainer.setPrefSize(1920, 1080);
        zentrierterContainer.setAlignment(Pos.CENTER);

        getContentRoot().getChildren().add(zentrierterContainer);

        // Taste "E" schließt den Shop ebenfalls
        getContentRoot().addEventFilter(KeyEvent.KEY_PRESSED, e -> {
            if (e.getCode() == KeyCode.E) {
                schliessen();
                e.consume();
            }
        });
    }

    /**
     * Erstellt einen Button für ein bestimmtes Upgrade.
     * Der Button-Text zeigt den Upgrade-Namen und die Kosten.
     */
    private Button erstelleUpgradeButton(ShopManager.UpgradeTyp typ) {
        Button btn = new Button();
        btn.setPrefWidth(450);
        btn.setFont(Font.font(16));

        int kosten = upgrades.getUpgradeKosten(typ);  // Kosten für dieses Upgrade

        // Button-Text je nach Upgrade-Typ
        switch (typ) {
            case SCHADEN:
                btn.setText("Waffenschaden Stw. " + (upgrades.getSchadenStufe() + 1) + " [" + kosten + " Credits]");
                btn.setOnAction(e -> fuehreKaufAus(typ, kosten));
                break;
            case PIERCING:
                btn.setText("Durchschlagende Schüsse [" + kosten + " Credits]");
                btn.setOnAction(e -> fuehreKaufAus(typ, kosten));
                break;
            case NACHLADEN:
                btn.setText("Nachladetempo verbessern [" + kosten + " Credits]");
                btn.setOnAction(e -> fuehreKaufAus(typ, kosten));
                break;
            case MAGAZIN:
                btn.setText("Magazingröße erweitern [" + kosten + " Credits]");
                btn.setOnAction(e -> fuehreKaufAus(typ, kosten));
                break;
            case LEBEN:
                btn.setText("Max. Leben erhöhen [" + kosten + " Credits]");
                btn.setOnAction(e -> fuehreKaufAus(typ, kosten));
                break;
            case SCHOCKWELLE:
                btn.setText("FÄHIGKEIT: Schockwelle (Taste F) [" + kosten + " Credits]");
                btn.setOnAction(e -> fuehreKaufAus(typ, kosten));
                break;
        }
        return btn;
    }

    /**
     * Führt den Kauf eines Upgrades aus.
     * - Prüft, ob genug Credits vorhanden sind
     * - Führt das Upgrade aus
     * - Zieht die Credits ab
     * - Schließt den Shop (damit neue Auswahl generiert wird)
     */
    private void fuehreKaufAus(ShopManager.UpgradeTyp typ, int kosten) {
        if (currency.getCredits() < kosten) return;  // Nicht genug Geld

        // Upgrade ausführen (je nach Typ unterschiedliche Methode)
        boolean upgradeErfolgreich;
        switch (typ) {
            case SCHADEN:    upgradeErfolgreich = upgrades.upgradeSchaden(); break;
            case PIERCING:   upgradeErfolgreich = upgrades.freischaltenPiercing(); break;
            case NACHLADEN:  upgradeErfolgreich = upgrades.verbessereNachladeGeschwindigkeit(); break;
            case MAGAZIN:    upgradeErfolgreich = upgrades.erhoeheMagazin(); break;
            case LEBEN:      upgradeErfolgreich = upgrades.erhoeheMaxLeben(); break;
            case SCHOCKWELLE: upgradeErfolgreich = upgrades.freischaltenSchockwelle(); break;
            default:         upgradeErfolgreich = false;
        }
        if (!upgradeErfolgreich) return;  // Upgrade fehlgeschlagen (z.B. schon max.)

        currency.creditsAusgeben(kosten);  // Credits abziehen

        // Wenn Leben gekauft wurde: Spieler sofort ein Leben mehr geben
        if (typ == ShopManager.UpgradeTyp.LEBEN && mainApp.getPlayer() != null
                && mainApp.getPlayer().hasComponent(HealthComponent.class)) {
            HealthComponent hp = mainApp.getPlayer().getComponent(HealthComponent.class);
            hp.setLeben(Math.min(hp.getLeben() + 1, upgrades.getMaxLeben()));
        }

        shopManager.generiereNeueAuswahl();  // Neue Shop-Auswahl generieren
        schliessen();                         // Shop schließen
    }

    // ===== SubScene-Methoden zum Anzeigen/Schließen =====
    public void anzeigen() { FXGL.getSceneService().pushSubScene(this); }
    public void schliessen() {
        FXGL.getSceneService().popSubScene();
        if (mainApp != null) mainApp.setShopOffen(false);
    }
}
