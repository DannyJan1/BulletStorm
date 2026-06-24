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

/**
 * Erzeugt das Game Over Menü mit Optionen für Neustart oder Hauptmenü.
 */
public class GameOverMenu {

    private StackPane menuPane;

    public GameOverMenu() {
    }

    public void anzeigen(int erreichteWelle) {
        if (menuPane != null) return;

        // 1. Spiel komplett einfrieren
        getGameController().pauseEngine();

        // 2. Abdunkelnder Hintergrund
        Rectangle hintergrund = new Rectangle(1920, 1080, Color.rgb(0, 0, 0, 0.85));

        // 3. "Game Over" Text
        Text txtGameOver = new Text("GAME OVER");
        txtGameOver.setFont(Font.font("Arial", FontWeight.BOLD, 65));
        txtGameOver.setFill(Color.RED);

        // 4. Statistik-Text
        Text txtStatistik = new Text("Du bist in Welle " + erreichteWelle + " gestorben!");
        txtStatistik.setFont(Font.font("Arial", 28));
        txtStatistik.setFill(Color.WHITE);

        // 5. Button 1: Erneut versuchen
        Button btnRestart = new Button("Erneut versuchen");
        btnRestart.setStyle("-fx-font-size: 24px; -fx-background-color: #ff0000; -fx-text-fill: white; -fx-padding: 10 20 10 20; -fx-cursor: hand; -fx-min-width: 300px;");
        
        btnRestart.setOnAction(e -> {
            weltSaeubern();
            getGameController().resumeEngine();
            getGameController().startNewGame();
        });

        // 6. Button 2: Zum Hauptmenü zurückkehren
        Button btnMainMenu = new Button("Zum Hauptmenü");
        btnMainMenu.setStyle("-fx-font-size: 24px; -fx-background-color: #444444; -fx-text-fill: white; -fx-padding: 10 20 10 20; -fx-cursor: hand; -fx-min-width: 300px;");
        
        btnMainMenu.setOnAction(e -> {
            weltSaeubern();
            // Wir machen erst resumeEngine, damit FXGL die Szene wechseln darf, und öffnen dann das Hauptmenü
            getGameController().resumeEngine(); 
            
            MainMenu hauptMenue = new MainMenu();
            hauptMenue.anzeigen();
        });

        // Layout-Box (Buttons untereinander angeordnet)
        VBox vBox = new VBox(20, txtGameOver, txtStatistik, btnRestart, btnMainMenu);
        vBox.setAlignment(Pos.CENTER);

        menuPane = new StackPane(hintergrund, vBox);
        getGameScene().addUINode(menuPane);
    }

    private void weltSaeubern() {
        getGameWorld().getEntitiesByType(MainSettings.Type.ZOMBIE).forEach(z -> z.removeFromWorld());
        getGameWorld().getEntitiesByType(MainSettings.Type.BULLET).forEach(b -> b.removeFromWorld());
        
        if (menuPane != null) {
            getGameScene().removeUINode(menuPane);
            menuPane = null;
        }
    }
}