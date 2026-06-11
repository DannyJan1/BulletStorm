package dannyundjan.bulletstorm;

import static com.almasb.fxgl.dsl.FXGL.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.Text;

public class UI {

    private Text wellenText;
    private Text zombieText;

    public void initUI() {
        // Wellen-Anzeige
        wellenText = new Text("Welle: 1");
        wellenText.setFont(Font.font("Arial", 32)); // Extra groß zum Testen
        wellenText.setFill(Color.RED);
        
        // Zum Testen oben links platziert!
        wellenText.setX(100);
        wellenText.setY(100);

        // Zombie-Anzeige
        zombieText = new Text("Zombies übrig: 0");
        zombieText.setFont(Font.font("Arial", 32));
        zombieText.setFill(Color.RED); 
        
        zombieText.setX(100);
        zombieText.setY(150);

        // Anheften ans HUD
        getGameScene().addUINode(wellenText);
        getGameScene().addUINode(zombieText);
    }

    public void updateUI(int welle, int zombiesUebrig) {
        if (wellenText != null) {
            wellenText.setText("Welle: " + welle);
        }
        if (zombieText != null) {
            zombieText.setText("Zombies: " + zombiesUebrig);
        }
    }
}