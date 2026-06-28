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

public class HighscoreMenu extends SubScene {

    public HighscoreMenu() {
        Rectangle bg = new Rectangle(500, 520, Color.web("#1a1a2e"));
        bg.setStroke(Color.GOLD);
        bg.setStrokeWidth(4);
        bg.setArcWidth(15);
        bg.setArcHeight(15);

        Text titel = new Text("BESTENLISTE");
        titel.setFont(Font.font("Arial", FontWeight.BOLD, 26));
        titel.setFill(Color.GOLD);

        VBox listLayout = new VBox(8);
        listLayout.setAlignment(Pos.CENTER);

        java.util.List<Integer> eintraege = HighscoreManager.getInstance().getEintraege();
        if (eintraege.isEmpty()) {
            Text leer = new Text("Noch keine Eintr\u00e4ge");
            leer.setFont(Font.font("Arial", 16));
            leer.setFill(Color.GRAY);
            listLayout.getChildren().add(leer);
        } else {
            for (int i = 0; i < eintraege.size(); i++) {
                int welle = eintraege.get(i);
                Text zeile = new Text((i + 1) + ". Platz  -  Welle " + welle);
                zeile.setFont(Font.font("Courier New", 16));
                zeile.setFill(i == 0 ? Color.GOLD : Color.LIGHTGRAY);
                listLayout.getChildren().add(zeile);
            }
        }

        Button closeBtn = new Button("Schlie\u00dfen  [ESC]");
        closeBtn.setPrefWidth(250);
        closeBtn.setFont(Font.font(14));
        closeBtn.setOnAction(e -> schliessen());

        VBox layout = new VBox(20, titel, listLayout, closeBtn);
        layout.setAlignment(Pos.CENTER);

        StackPane container = new StackPane(bg, layout);
        container.setPrefSize(1920, 1080);
        container.setAlignment(Pos.CENTER);

        getContentRoot().getChildren().add(container);

        getContentRoot().addEventFilter(KeyEvent.KEY_PRESSED, e -> {
            if (e.getCode() == KeyCode.ESCAPE) {
                schliessen();
                e.consume();
            }
        });
    }

    public void anzeigen()  { FXGL.getSceneService().pushSubScene(this); }
    public void schliessen() { FXGL.getSceneService().popSubScene(); }
}
