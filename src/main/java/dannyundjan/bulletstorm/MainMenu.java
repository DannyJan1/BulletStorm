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

public class MainMenu {

    private static boolean istOffen = false;
    private StackPane menuPane;

    public MainMenu() {
    }

    public void anzeigen() {
        if (istOffen || menuPane != null) return;
        istOffen = true;

        getGameController().pauseEngine();

        Rectangle hintergrund = new Rectangle(1920, 1080, Color.BLACK);

        Text txtTitel = new Text("BULLETSTORM");
        txtTitel.setFont(Font.font("Arial", FontWeight.BOLD, 80));
        txtTitel.setFill(Color.ORANGE);

        VBox vBox = new VBox(25);
        vBox.setAlignment(Pos.CENTER);
        vBox.getChildren().add(txtTitel);

        boolean spielLaeuftBereits = !getGameWorld().getEntitiesByType(MainSettings.Type.ZOMBIE).isEmpty() 
                                   || getGameWorld().getSingletonOptional(MainSettings.Type.PLAYER).isPresent();

        if (spielLaeuftBereits) {
            Button btnResume = new Button("Fortsetzen");
            btnResume.setStyle("-fx-font-size: 26px; -fx-background-color: #00ff00; -fx-text-fill: black; -fx-padding: 12 30 12 30; -fx-cursor: hand; -fx-min-width: 300px; -fx-font-weight: bold;");
            
            btnResume.setOnAction(e -> {
                getGameScene().removeUINode(menuPane);
                menuPane = null;
                istOffen = false;
                getInput().clearAll(); 
                getGameController().resumeEngine();
            });
            vBox.getChildren().add(btnResume);
        }

        Button btnStart = new Button(spielLaeuftBereits ? "Neues Spiel" : "Spiel starten");
        btnStart.setStyle("-fx-font-size: 24px; -fx-background-color: #ffaa00; -fx-text-fill: black; -fx-padding: 12 30 12 30; -fx-cursor: hand; -fx-min-width: 300px;");
        
        btnStart.setOnAction(e -> {
            getGameScene().removeUINode(menuPane);
            menuPane = null;
            istOffen = false; 
            getInput().clearAll();
            
            if (spielLaeuftBereits) {
                // BEHOBEN: Erst die Pause aufheben, DANN das neue Spiel starten!
                getGameController().resumeEngine();
                getGameController().startNewGame();
            } else {
                getGameController().resumeEngine();
            }
        });
        vBox.getChildren().add(btnStart);

        Button btnExit = new Button("Spiel beenden");
        btnExit.setStyle("-fx-font-size: 24px; -fx-background-color: #444444; -fx-text-fill: white; -fx-padding: 10 20 10 20; -fx-cursor: hand; -fx-min-width: 300px;");
        
        btnExit.setOnAction(e -> {
            getGameController().exit();
        });
        vBox.getChildren().add(btnExit);

        menuPane = new StackPane(hintergrund, vBox);
        getGameScene().addUINode(menuPane);
    }
    
    public static void zuruecksetzen() {
        istOffen = false;
    }
}