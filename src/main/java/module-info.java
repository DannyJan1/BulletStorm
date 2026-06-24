module dannyundjan.bulletstorm {
    requires javafx.controls;
    requires javafx.fxml;
    requires com.almasb.fxgl.all;

    // Das hier erlaubt FXGL den Zugriff auf deine Klassen beim Spielstart
    opens dannyundjan.bulletstorm to javafx.fxml, com.almasb.fxgl.all;
    
    exports dannyundjan.bulletstorm;
}