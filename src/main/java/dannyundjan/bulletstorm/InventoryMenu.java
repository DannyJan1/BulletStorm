package dannyundjan.bulletstorm;

import com.almasb.fxgl.dsl.FXGL;
import javafx.scene.control.Button;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.Text;

/**
 * Zeigt die aktuell aktiven Upgrades des Spielers an (Inventar).
 */
public class InventoryMenu {

    private final UpgradeSystem upgrades;
    private final CurrencyManager currency;
    private VBox invLayout;

    public InventoryMenu(UpgradeSystem upgrades, CurrencyManager currency) {
        this.upgrades = upgrades;
        this.currency = currency;
    }

    public void anzeigen() {
        FXGL.getGameController().pauseEngine();

        invLayout = new VBox(25);
        invLayout.setStyle("-fx-background-color: rgba(15, 23, 42, 0.9); -fx-padding: 40; -fx-alignment: center; -fx-border-color: #38bdf8; -fx-border-width: 3;");
        invLayout.setPrefSize(500, 400);
        invLayout.setTranslateX(1920 / 2.0 - 250);
        invLayout.setTranslateY(1080 / 2.0 - 200);

        Text titel = new Text("=== DEIN INVENTAR ===");
        titel.setFont(Font.font("Arial", 26));
        titel.setFill(Color.web("#38bdf8"));

        // Status aus dem UpgradeSystem auslesen
        Text schadenText = new Text("• Waffenschaden: Stufe " + upgrades.getWaffenSchaden());
        schadenText.setFont(Font.font(18));
        schadenText.setFill(Color.WHITE);

        String piercingStatus = upgrades.hatPiercing() ? "AKTIViert" : "Nicht freigeschaltet";
        Text piercingText = new Text("• Kugel-Durchschlag: " + piercingStatus);
        piercingText.setFont(Font.font(18));
        piercingText.setFill(upgrades.hatPiercing() ? Color.GREEN : Color.GRAY);

        Text xpInfoText = new Text("• Fortschritt: " + currency.getAktuelleXP() + " / " + currency.getBenoetigteXP() + " XP");
        xpInfoText.setFont(Font.font(16));
        xpInfoText.setFill(Color.LIGHTGRAY);

        Button schliessenBtn = new Button("Inventar Schließen (Q)");
        schliessenBtn.setFont(Font.font(14));
        schliessenBtn.setOnAction(e -> schliessen());

        invLayout.getChildren().addAll(titel, schadenText, piercingText, xpInfoText, schliessenBtn);
        FXGL.getGameScene().addUINode(invLayout);
    }

    public void schliessen() {
        if (invLayout != null) {
            FXGL.getGameScene().removeUINode(invLayout);
        }
        FXGL.getGameController().resumeEngine();
    }
}