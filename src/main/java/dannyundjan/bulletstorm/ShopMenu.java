package dannyundjan.bulletstorm;

import com.almasb.fxgl.dsl.FXGL;
import javafx.scene.control.Button;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ShopMenu {

    private final MainSettings mainApp;
    private final CurrencyManager currency;
    private final UpgradeSystem upgrades;
    private VBox shopLayout;

    public ShopMenu(MainSettings mainApp, CurrencyManager currency, UpgradeSystem upgrades) {
        this.mainApp = mainApp;
        this.currency = currency;
        this.upgrades = upgrades;
    }

    public void anzeigen() {
        FXGL.getGameController().pauseEngine();

        shopLayout = new VBox(20);
        shopLayout.setStyle("-fx-background-color: rgba(0, 0, 0, 0.9); -fx-padding: 50; -fx-alignment: center; -fx-border-color: red; -fx-border-width: 2;");
        shopLayout.setPrefSize(600, 500);
        shopLayout.setTranslateX(1920 / 2.0 - 300);
        shopLayout.setTranslateY(1080 / 2.0 - 250);

        Text titel = new Text("WÄHLE EIN UPGRADE (" + currency.getCredits() + " Credits)");
        titel.setFont(Font.font("Arial", 28));
        titel.setFill(Color.RED);
        shopLayout.getChildren().add(titel);

        if (currency.getCredits() <= 0) {
            Text fehler = new Text("Keine Credits! Geh Zombies jagen!");
            fehler.setFill(Color.RED);
            shopLayout.getChildren().add(fehler);
            
            Button schliessenBtn = new Button("Zurück zum Spiel (E)");
            schliessenBtn.setOnAction(e -> schliessen());
            shopLayout.getChildren().add(schliessenBtn);
        } else {
            List<String> pool = new ArrayList<>();
            pool.add("SCHADEN");
            pool.add("PIERCING");
            pool.add("LEBEN");
            Collections.shuffle(pool);

            for (int i = 0; i < Math.min(3, pool.size()); i++) {
                String upgradeTyp = pool.get(i);
                Button btn = new Button();
                btn.setPrefWidth(350);
                btn.setFont(Font.font(16));

                if (upgradeTyp.equals("SCHADEN")) {
                    btn.setText("Waffenschaden erhöhen (Stufe " + (upgrades.getWaffenSchaden() + 1) + ")");
                    btn.setOnAction(e -> {
                        // FIX: Erst prüfen, dann abziehen, dann schießen! Verhindert Spamming!
                        if (currency.getCredits() > 0 && upgrades.upgradeSchaden()) { 
                            currency.creditAusgeben(); 
                        }
                        schliessen();
                    });
                } else if (upgradeTyp.equals("PIERCING")) {
                    if (upgrades.hatPiercing()) {
                        btn.setText("Piercing (Bereits Aktiv)");
                        btn.setDisable(true);
                    } else {
                        btn.setText("Durchschlagende Schüsse freischalten");
                        btn.setOnAction(e -> {
                            if (currency.getCredits() > 0) {
                                upgrades.freischaltenPiercing();
                                currency.creditAusgeben();
                            }
                            schliessen();
                        });
                    }
                } else if (upgradeTyp.equals("LEBEN")) {
                    btn.setText("Heilen (+1 Lebenspunkt)");
                    btn.setOnAction(e -> {
                        if (currency.getCredits() > 0 && mainApp.getPlayer() != null && mainApp.getPlayer().hasComponent(HealthComponent.class)) {
                            HealthComponent hp = mainApp.getPlayer().getComponent(HealthComponent.class);
                            hp.setLeben(hp.getLeben() + 1);
                            currency.creditAusgeben();
                        }
                        schliessen();
                    });
                }
                shopLayout.getChildren().add(btn);
            }

            // Komfort-Button zum Schließen ohne Kauf
            Button abbrechenBtn = new Button("Nichts kaufen & Zurück (E)");
            abbrechenBtn.setOnAction(e -> schliessen());
            shopLayout.getChildren().add(abbrechenBtn);
        }

        FXGL.getGameScene().addUINode(shopLayout);
    }

    public void schliessen() {
        if (shopLayout != null) {
            FXGL.getGameScene().removeUINode(shopLayout);
        }
        mainApp.setShopOffen(false); // Sagt der MainSettings, dass der Shop zu ist
        FXGL.getGameController().resumeEngine();
    }
}