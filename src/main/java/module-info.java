module dannyundjan.bulletstorm {
    requires javafx.controls;
    requires javafx.fxml;
    requires com.almasb.fxgl.all;

    
    opens dannyundjan.bulletstorm to javafx.fxml, com.almasb.fxgl.core;
    exports dannyundjan.bulletstorm;
}