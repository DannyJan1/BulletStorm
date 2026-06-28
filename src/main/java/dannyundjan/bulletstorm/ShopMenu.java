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

public class ShopMenu extends SubScene {

    private final MainSettings mainApp;
    private final CurrencyManager currency;
    private final UpgradeSystem upgrades;
    private final ShopManager shopManager;

    public ShopMenu(MainSettings mainApp, CurrencyManager currency, UpgradeSystem upgrades, ShopManager shopManager) {
        this.mainApp = mainApp;
        this.currency = currency;
        this.upgrades = upgrades;
        this.shopManager = shopManager;

        Rectangle shopHintergrund = new Rectangle(550, 520, Color.LIGHTGRAY);
        shopHintergrund.setStroke(Color.DARKGRAY);
        shopHintergrund.setStrokeWidth(5);

        // GEÄNDERT: Neutraler Titel statt "BO3 Terminal"
        Text titel = new Text("UPGRADE SHOP");
        titel.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        titel.setFill(Color.BLACK);

        VBox shopLayout = new VBox(20);
        shopLayout.setAlignment(Pos.CENTER);
        shopLayout.getChildren().add(titel);

        for (ShopManager.UpgradeTyp typ : shopManager.getAktuelleAuswahl()) {
            Button btn = erstelleUpgradeButton(typ);
            if (btn != null) shopLayout.getChildren().add(btn);
        }

        Button exitBtn = new Button("Shop verlassen");
        exitBtn.setPrefWidth(450);
        exitBtn.setFont(Font.font(16));
        exitBtn.setStyle("-fx-background-color: #ff9999;");
        exitBtn.setOnAction(e -> schliessen());
        shopLayout.getChildren().add(exitBtn);

        StackPane zentrierterContainer = new StackPane(shopHintergrund, shopLayout);
        zentrierterContainer.setPrefSize(1920, 1080);
        zentrierterContainer.setAlignment(Pos.CENTER);

        getContentRoot().getChildren().add(zentrierterContainer);
    }

    private Button erstelleUpgradeButton(ShopManager.UpgradeTyp typ) {
        Button btn = new Button();
        btn.setPrefWidth(450);
        btn.setFont(Font.font(16));
        
        int kosten = upgrades.getUpgradeKosten(typ);

        switch (typ) {
            case SCHADEN:
                btn.setText("Waffenschaden Stw. " + (upgrades.getSchadenStufe() + 1) + " [" + kosten + " Credits]");
                btn.setOnAction(e -> fuehreKaufAus(upgrades.upgradeSchaden(), kosten, typ));
                break;
            case PIERCING:
                btn.setText("Durchschlagende Schüsse [" + kosten + " Credits]");
                btn.setOnAction(e -> fuehreKaufAus(upgrades.freischaltenPiercing(), kosten, typ));
                break;
            case NACHLADEN:
                btn.setText("Nachladetempo verbessern [" + kosten + " Credits]");
                btn.setOnAction(e -> fuehreKaufAus(upgrades.verbessereNachladeGeschwindigkeit(), kosten, typ));
                break;
            case MAGAZIN:
                btn.setText("Magazingröße erweitern [" + kosten + " Credits]");
                btn.setOnAction(e -> fuehreKaufAus(upgrades.erhoeheMagazin(), kosten, typ));
                break;
            case LEBEN:
                btn.setText("Max. Leben erhöhen [" + kosten + " Credits]");
                btn.setOnAction(e -> fuehreKaufAus(upgrades.erhoeheMaxLeben(), kosten, typ));
                break;
            case SCHOCKWELLE:
                // GEÄNDERT: Name der spezifischen Fähigkeit genannt, da später mehr kommen
                btn.setText("FÄHIGKEIT: Schockwelle (Taste F) [" + kosten + " Credits]");
                btn.setOnAction(e -> fuehreKaufAus(upgrades.freischaltenSchockwelle(), kosten, typ));
                break;
        }
        return btn;
    }

    private void fuehreKaufAus(boolean upgradeErfolgreich, int kosten, ShopManager.UpgradeTyp typ) {
        if (currency.getCredits() >= kosten && upgradeErfolgreich) {
            for (int i = 0; i < kosten; i++) {
                currency.creditAusgeben();
            }

            // BUGFIX: Wenn Leben gekauft wurde, müssen wir dem Spieler das neue maximale Leben auch zuweisen!
            if (typ == ShopManager.UpgradeTyp.LEBEN && mainApp.getPlayer() != null) {
                if (mainApp.getPlayer().hasComponent(HealthComponent.class)) {
                    HealthComponent hp = mainApp.getPlayer().getComponent(HealthComponent.class);
                    
                    // +1 Leben dazuaddieren (nicht auf Maximum setzen!)
                    // Math.min stellt sicher, dass wir nie über 5 Leben kommen
                    int neuesLeben = Math.min(hp.getLeben() + 1, 5);
                    hp.setLeben(neuesLeben);
                }
            }

            shopManager.generiereNeueAuswahl();
            schliessen();
        }
    }

    public void anzeigen() { FXGL.getSceneService().pushSubScene(this); }
    public void schliessen() {
        FXGL.getSceneService().popSubScene();
        if (mainApp != null) mainApp.setShopOffen(false);
    }
}