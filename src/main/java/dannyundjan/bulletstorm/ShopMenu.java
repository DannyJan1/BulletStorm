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

        getContentRoot().addEventFilter(KeyEvent.KEY_PRESSED, e -> {
            if (e.getCode() == KeyCode.E) {
                schliessen();
                e.consume();
            }
        });
    }

    private Button erstelleUpgradeButton(ShopManager.UpgradeTyp typ) {
        Button btn = new Button();
        btn.setPrefWidth(450);
        btn.setFont(Font.font(16));
        
        int kosten = upgrades.getUpgradeKosten(typ);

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

    private void fuehreKaufAus(ShopManager.UpgradeTyp typ, int kosten) {
        if (currency.getCredits() < kosten) return;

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
        if (!upgradeErfolgreich) return;

        currency.creditsAusgeben(kosten);

        if (typ == ShopManager.UpgradeTyp.LEBEN && mainApp.getPlayer() != null
                && mainApp.getPlayer().hasComponent(HealthComponent.class)) {
            HealthComponent hp = mainApp.getPlayer().getComponent(HealthComponent.class);
            hp.setLeben(Math.min(hp.getLeben() + 1, upgrades.getMaxLeben()));
        }

        shopManager.generiereNeueAuswahl();
        schliessen();
    }

    public void anzeigen() { FXGL.getSceneService().pushSubScene(this); }
    public void schliessen() {
        FXGL.getSceneService().popSubScene();
        if (mainApp != null) mainApp.setShopOffen(false);
    }
}