package dannyundjan.bulletstorm;

import javafx.animation.AnimationTimer;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.Pane;
import javafx.scene.shape.Circle;
import java.util.HashSet;
import java.util.Set;

public class PrimaryController {

    @FXML private Pane gamePane;
    @FXML private Circle playerNode;
    @FXML private Label scoreLabel;

    private Player player;
    private final Set<KeyCode> pressedKeys = new HashSet<>();

    @FXML
    public void initialize() {
        // Spieler startet in der Mitte des Fensters
        player = new Player(400, 300);

        // Event-Filter einrichten, sobald das Spielfeld aktiv geladen ist
        gamePane.sceneProperty().addListener((observable, oldScene, newScene) -> {
            if (newScene != null) {
                newScene.setOnKeyPressed(e -> pressedKeys.add(e.getCode()));
                newScene.setOnKeyReleased(e -> pressedKeys.remove(e.getCode()));
            }
        });

        // Spielschleife (GameLoop) starten
        AnimationTimer gameLoop = new AnimationTimer() {
            @Override
            public void handle(long now) {
                updateGame();
            }
        };
        gameLoop.start();
    }

    private void updateGame() {
        double dx = 0;
        double dy = 0;

        if (pressedKeys.contains(KeyCode.W)) dy = -1;
        if (pressedKeys.contains(KeyCode.S)) dy = 1;
        if (pressedKeys.contains(KeyCode.A)) dx = -1;
        if (pressedKeys.contains(KeyCode.D)) dx = 1;

        // Diagonalbewegung normalisieren
        if (dx != 0 && dy != 0) {
            dx *= 0.7071;
            dy *= 0.7071;
        }

        // Logik updaten
        player.move(dx, dy);

        // Grafik anpassen
        playerNode.setCenterX(player.getX());
        playerNode.setCenterY(player.getY());
        
        // UI updaten
        scoreLabel.setText("Score: " + player.getScore());
    }
}