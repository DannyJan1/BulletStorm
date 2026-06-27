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

public class GameOverMenu {

    private StackPane menuPane;

    public GameOverMenu() {
    }

    public void anzeigen(int erreichteWelle) {
        if (menuPane != null) return;

        getGameController().pauseEngine();

        Rectangle hintergrund = new Rectangle(1920, 1080, Color.rgb(0, 0, 0, 0.85));

        Text txtGameOver = new Text("GAME OVER");
        txtGameOver.setFont(Font.font("Arial", FontWeight.BOLD, 65));
        txtGameOver.setFill(Color.RED);

        Text txtStatistik = new Text("Du bist in Welle " + erreichteWelle + " gestorben!");
        txtStatistik.setFont(Font.font("Arial", 28));
        txtStatistik.setFill(Color.WHITE);

        Button btnRestart = new Button("Erneut versuchen");
        btnRestart.setStyle("-fx-font-size: 24px; -fx-background-color: #ff0000; -fx-text-fill: white; -fx-padding: 10 20 10 20; -fx-cursor: hand; -fx-min-width: 300px;");
        
        btnRestart.setOnAction(e -> {
            getGameScene().removeUINode(menuPane);
            menuPane = null;
            getInput().clearAll();
            
            // BEHOBEN: Erst Pause aufheben, dann neu generieren!
            getGameController().resumeEngine();
            getGameController().startNewGame();
        });

        Button btnMainMenu = new Button("Zum Hauptmenü");
        btnMainMenu.setStyle("-fx-font-size: 24px; -fx-background-color: #444444; -fx-text-fill: white; -fx-padding: 10 20 10 20; -fx-cursor: hand; -fx-min-width: 300px;");
        
        btnMainMenu.setOnAction(e -> {
            getGameScene().removeUINode(menuPane);
            menuPane = null;
            
            // Erst Pause aufheben, dann frisch ins Hauptmenü laden
            getGameController().resumeEngine();
            getGameController().startNewGame();
            
            MainMenu.zuruecksetzen(); 
            MainMenu hauptMenue = new MainMenu();
            hauptMenue.anzeigen();
        });

        VBox vBox = new VBox(20, txtGameOver, txtStatistik, btnRestart, btnMainMenu);
        vBox.setAlignment(Pos.CENTER);

        menuPane = new StackPane(hintergrund, vBox);
        getGameScene().addUINode(menuPane);
    }
}