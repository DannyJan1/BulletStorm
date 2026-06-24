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
 * Das separate Hauptmenü für den Spielstart.
 */
public class MainMenu {

    private StackPane menuPane;

    public MainMenu() {
    }

    public void anzeigen() {
        if (menuPane != null) return;

        // 1. Erst mal das Spiel im Hintergrund pausieren
        getGameController().pauseEngine();

        // 2. Hintergrund
        Rectangle hintergrund = new Rectangle(1920, 1080, Color.rgb(20, 20, 20, 0.95));

        // 3. Spieletitel
        Text txtTitel = new Text("BULLETSTORM");
        txtTitel.setFont(Font.font("Arial", FontWeight.BOLD, 80));
        txtTitel.setFill(Color.ORANGE);

        // 4. Button: Spiel starten
        Button btnStart = new Button("Spiel starten");
        btnStart.setStyle("-fx-font-size: 26px; -fx-background-color: #ffaa00; -fx-text-fill: black; -fx-padding: 12 30 12 30; -fx-cursor: hand; -fx-min-width: 300px; -fx-font-weight: bold;");
        
        btnStart.setOnAction(e -> {
            // Menü vom Bildschirm löschen
            getGameScene().removeUINode(menuPane);
            menuPane = null;
            
            // FEHLER BEHOBEN: Wir starten nicht "startNewGame()", sondern heben 
            // einfach nur die Pause auf, da FXGL die Welt schon aufgebaut hat!
            getGameController().resumeEngine();
        });

        // 5. Button: Spiel beenden
        Button btnExit = new Button("Spiel beenden");
        btnExit.setStyle("-fx-font-size: 24px; -fx-background-color: #444444; -fx-text-fill: white; -fx-padding: 10 20 10 20; -fx-cursor: hand; -fx-min-width: 300px;");
        
        btnExit.setOnAction(e -> {
            getGameController().exit();
        });

        // Layout untereinander anordnen
        VBox vBox = new VBox(30, txtTitel, btnStart, btnExit);
        vBox.setAlignment(Pos.CENTER);

        menuPane = new StackPane(hintergrund, vBox);
        getGameScene().addUINode(menuPane);
    }
}