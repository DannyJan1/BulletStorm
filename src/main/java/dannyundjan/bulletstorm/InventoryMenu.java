package dannyundjan.bulletstorm;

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

public class InventoryMenu extends SubScene {

    private final MainSettings mainApp;

    public InventoryMenu(MainSettings mainApp, UpgradeSystem upgrades, CurrencyManager currency) {
        this.mainApp = mainApp;

        Rectangle bg = new Rectangle(520, 490, Color.web("#2b2b2b"));
        bg.setStroke(Color.GRAY);
        bg.setStrokeWidth(5);
        bg.setArcWidth(15);
        bg.setArcHeight(15);

        Text titel = new Text("DEIN INVENTAR");
        titel.setFont(Font.font("Arial", FontWeight.BOLD, 22));
        titel.setFill(Color.GOLD);

        Text txtLevel = createText("Spieler Level: " + currency.getAktuellesLevel()
                + "  |  Credits: " + currency.getCredits());

        Text txtSchaden   = createText("Waffenschaden:       Stufe " + upgrades.getSchadenStufe()
                + "  (" + upgrades.getWaffenSchaden() + " Schaden)");
        Text txtMagazin   = createText("Magazingröße:        Stufe " + upgrades.getMagazinStufe()
                + "  (" + upgrades.getMaxMagazin() + " Schuss)");
        Text txtNachladen = createText("Nachladetempo:       Stufe " + upgrades.getNachladeStufe()
                + "  (" + String.format("%.1f", upgrades.getNachladeZeit()) + "s)");
        Text txtLeben     = createText("Max. Herzen:         Stufe " + upgrades.getLebenStufe()
                + "  (" + upgrades.getMaxLeben() + " Herzen)");
        Text txtPiercing  = createText("Durchschlag:         "
                + (upgrades.hatPiercing() ? "✔ FREIGESCHALTET" : "✘ Gesperrt"));

        String schockStatus;
        if (!upgrades.hatSchockwelle()) {
            schockStatus = "✘ Gesperrt";
        } else if (upgrades.istSchockwelleBereit()) {
            schockStatus = "✔ BEREIT  [Taste F]";
        } else {
            schockStatus = "⏱ COOLDOWN  (" + String.format("%.1f", upgrades.getAktuellenCooldown()) + "s)";
        }
        Text txtSchockwelle = createText("Fähigkeit Schockwelle: " + schockStatus);

        Text txtHilfe = new Text("E = Shop  |  Q = Inventar  |  F = Schockwelle  |  ESC = Menü");
        txtHilfe.setFont(Font.font("Arial", 13));
        txtHilfe.setFill(Color.DARKGRAY);

        Button closeBtn = new Button("Schließen  [Q]");
        closeBtn.setPrefWidth(350);
        closeBtn.setFont(Font.font(14));
        closeBtn.setOnAction(e -> schliessen());

        VBox layout = new VBox(12, titel, txtLevel, txtSchaden, txtMagazin,
                txtNachladen, txtLeben, txtPiercing, txtSchockwelle, txtHilfe, closeBtn);
        layout.setAlignment(Pos.CENTER);

        StackPane container = new StackPane(bg, layout);
        container.setPrefSize(1920, 1080);
        container.setAlignment(Pos.CENTER);

        getContentRoot().getChildren().add(container);

        getContentRoot().addEventFilter(KeyEvent.KEY_PRESSED, e -> {
            if (e.getCode() == KeyCode.Q) {
                schliessen();
                e.consume();
            }
        });
    }

    private Text createText(String inhalt) {
        Text t = new Text(inhalt);
        t.setFont(Font.font("Courier New", 15));
        t.setFill(Color.LIGHTGRAY);
        return t;
    }

    public void anzeigen()  { FXGL.getSceneService().pushSubScene(this); }
    public void schliessen() {
        FXGL.getSceneService().popSubScene();
        if (mainApp != null) mainApp.setInventoryOffen(false);
    }
}