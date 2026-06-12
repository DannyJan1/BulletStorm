module dannyundjan.bulletstorm {
    requires com.almasb.fxgl.all;
    
    opens dannyundjan.bulletstorm to com.almasb.fxgl.core;
    exports dannyundjan.bulletstorm;
}