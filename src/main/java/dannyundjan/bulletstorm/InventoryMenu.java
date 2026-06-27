package dannyundjan.bulletstorm;

import com.almasb.fxgl.dsl.FXGL;
import com.almasb.fxgl.scene.SubScene;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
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

        Rectangle bg = new Rectangle(500, 450, Color.web("#2b2b2b"));
        bg.setStroke(Color.GRAY);
        bg.setStrokeWidth(5);

        Text titel = new Text("DEIN INVENTAR");
        titel.setFont(Font.font("Arial", FontWeight.BOLD, 22));
        titel.setFill(Color.WHITE);

        VBox layout = new VBox(15);
        layout.setAlignment(Pos.CENTER);
        layout.getChildren().add(titel);

        Text txtSchaden = createText("Waffenschaden: Stufe " + upgrades.getSchadenStufe());
        Text txtMagazin = createText("Magazingröße: Stufe " + upgrades.getMagazinStufe() + " (" + upgrades.getMaxMagazin() + " Schuss)");
        Text txtNachladen = createText("Nachladetempo: Stufe " + upgrades.getNachladeStufe() + " (" + upgrades.getNachladeZeit() + "s)");
        Text txtLeben = createText("Max. Herzen: Stufe " + upgrades.getLebenStufe() + " (" + upgrades.getMaxLeben() + " Herzen)");
        Text txtPiercing = createText("Durchschlagende Schüsse: " + (upgrades.hatPiercing() ? "FREIGESCHALTET" : "Gesperrt"));
        
        // GEÄNDERT: Namentlich als "Fähigkeit: Schockwelle" deklariert, damit Platz für andere ist
        String schockStatus = "Gesperrt";
        if (upgrades.hatSchockwelle()) {
            schockStatus = upgrades.istSchockwelleBereit() ? "BEREIT (Taste F)" : "COOLDOWN (" + String.format("%.1fs", upgrades.getAktuellenCooldown()) + ")";
        }
        Text txtSchockwelle = createText("Fähigkeit Schockwelle: " + schockStatus);

        layout.getChildren().addAll(txtSchaden, txtMagazin, txtNachladen, txtLeben, txtPiercing, txtSchockwelle);

        Button closeBtn = new Button("Schließen");
        closeBtn.setPrefWidth(350);
        closeBtn.setOnAction(e -> schliessen());
        layout.getChildren().add(closeBtn);

        StackPane container = new StackPane(bg, layout);
        container.setPrefSize(1920, 1080);
        container.setAlignment(Pos.CENTER);

        getContentRoot().getChildren().add(container);
    }

    private Text createText(String inhalt) {
        Text t = new Text(inhalt);
        t.setFont(Font.font("Arial", 16));
        t.setFill(Color.LIGHTGRAY);
        return t;
    }

    public void anzeigen() { FXGL.getSceneService().pushSubScene(this); }
    public void schliessen() {
        FXGL.getSceneService().popSubScene();
        if (mainApp != null) mainApp.setInventoryOffen(false);
    }
}