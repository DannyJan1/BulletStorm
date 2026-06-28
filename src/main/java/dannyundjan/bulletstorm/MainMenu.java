package dannyundjan.bulletstorm;

import static com.almasb.fxgl.dsl.FXGL.*;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.scene.control.Button;
import javafx.geometry.Pos;
import java.util.List;

public class MainMenu {

    private static boolean istOffen = false;
    private StackPane menuPane;

    public static void zuruecksetzen() {
        istOffen = false;
    }

    public void anzeigen() {
        if (istOffen || menuPane != null) return;
        istOffen = true;

        getGameController().pauseEngine();

        Rectangle hintergrund = new Rectangle(1920, 1080, Color.BLACK);

        Text txtTitel = new Text("BULLETSTORM");
        txtTitel.setFont(Font.font("Arial", FontWeight.BOLD, 80));
        txtTitel.setFill(Color.ORANGE);

        Text txtUntertitel = new Text("Wave Survival");
        txtUntertitel.setFont(Font.font("Arial", 28));
        txtUntertitel.setFill(Color.GRAY);

        Text txtSteuerung = new Text("WASD = Bewegen  |  Linksklick = Schie\u00dfen  |  R = Nachladen\n"
                + "E = Shop  |  Q = Inventar  |  F = Schockwelle  |  ESC = Men\u00fc");
        txtSteuerung.setFont(Font.font("Arial", 16));
        txtSteuerung.setFill(Color.DARKGRAY);

        VBox vBox = new VBox(20);
        vBox.setAlignment(Pos.CENTER);
        vBox.getChildren().addAll(txtTitel, txtUntertitel, txtSteuerung);

        Text txtBestenlisteTitel = new Text("BESTENLISTE");
        txtBestenlisteTitel.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        txtBestenlisteTitel.setFill(Color.GOLD);

        List<Integer> eintraege = HighscoreManager.getInstance().getEintraege();
        VBox highscoreBox = new VBox(4);
        highscoreBox.setAlignment(Pos.CENTER);
        if (eintraege.isEmpty()) {
            Text leer = new Text("Noch keine Eintr\u00e4ge");
            leer.setFont(Font.font("Arial", 14));
            leer.setFill(Color.GRAY);
            highscoreBox.getChildren().add(leer);
        } else {
            for (int i = 0; i < eintraege.size(); i++) {
                Text zeile = new Text((i + 1) + ". Platz  -  Welle " + eintraege.get(i));
                zeile.setFont(Font.font("Courier New", 14));
                zeile.setFill(i == 0 ? Color.GOLD : Color.LIGHTGRAY);
                highscoreBox.getChildren().add(zeile);
            }
        }

        VBox highscoreBereich = new VBox(6, txtBestenlisteTitel, highscoreBox);
        highscoreBereich.setAlignment(Pos.CENTER);
        vBox.getChildren().add(highscoreBereich);

        boolean spielLaeuftBereits = !getGameWorld().getEntitiesByType(MainSettings.Type.ZOMBIE).isEmpty()
                || getGameWorld().getSingletonOptional(MainSettings.Type.PLAYER).isPresent();

        if (spielLaeuftBereits) {
            Button btnResume = new Button("Fortsetzen");
            btnResume.setStyle("-fx-font-size: 26px; -fx-background-color: #00cc00; -fx-text-fill: black; "
                    + "-fx-padding: 12 30 12 30; -fx-cursor: hand; -fx-min-width: 300px; -fx-font-weight: bold;");
            btnResume.setOnAction(e -> schliessen());
            vBox.getChildren().add(btnResume);
        }

        Button btnStart = new Button(spielLaeuftBereits ? "Neues Spiel" : "Spiel starten");
        btnStart.setStyle("-fx-font-size: 24px; -fx-background-color: #ffaa00; -fx-text-fill: black; "
                + "-fx-padding: 12 30 12 30; -fx-cursor: hand; -fx-min-width: 300px;");
        btnStart.setOnAction(e -> {
            getGameScene().removeUINode(menuPane);
            menuPane = null;
            istOffen = false;
            getInput().clearAll();
            getGameController().resumeEngine();
            if (spielLaeuftBereits) {
                getGameController().startNewGame();
            }
        });
        vBox.getChildren().add(btnStart);

        Button btnRegeln = new Button("Spielregeln");
        btnRegeln.setStyle("-fx-font-size: 22px; -fx-background-color: #3a3a5a; -fx-text-fill: white; "
                + "-fx-padding: 10 20 10 20; -fx-cursor: hand; -fx-min-width: 300px;");
        btnRegeln.setOnAction(e -> {
            getGameScene().removeUINode(menuPane);
            menuPane = null;
            istOffen = false;
            new SpielregelnMenu().anzeigen();
        });
        vBox.getChildren().add(btnRegeln);

        Button btnExit = new Button("Spiel beenden");
        btnExit.setStyle("-fx-font-size: 22px; -fx-background-color: #444444; -fx-text-fill: white; "
                + "-fx-padding: 10 20 10 20; -fx-cursor: hand; -fx-min-width: 300px;");
        btnExit.setOnAction(e -> getGameController().exit());
        vBox.getChildren().add(btnExit);

        menuPane = new StackPane(hintergrund, vBox);
        getGameScene().addUINode(menuPane);
    }

    private void schliessen() {
        getGameScene().removeUINode(menuPane);
        menuPane = null;
        istOffen = false;
        getInput().clearAll();
        getGameController().resumeEngine();
    }
}
