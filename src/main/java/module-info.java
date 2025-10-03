module org.example.gc03 {
    requires javafx.controls;
    requires javafx.fxml;

    requires org.controlsfx.controls;
    requires org.json;
    requires com.google.gson;
    requires org.fusesource.jansi;
    requires java.desktop;
    requires java.rmi;
    requires org.jline;

    opens org.example.gc03 to javafx.fxml, com.google.gson;
    exports org.example.gc03;
    exports org.example.gc03.Model.GameStates;
    opens org.example.gc03.Model.GameStates to javafx.fxml, com.google.gson;
    exports org.example.gc03.Exceptions;
    exports org.example.gc03.utils;
    opens org.example.gc03.utils to javafx.fxml, com.google.gson;
    opens org.example.gc03.Controller.GameCommands to com.google.gson;
    opens org.example.gc03.Model.Ships to com.google.gson;
    opens org.example.gc03.Model.Cards to com.google.gson;
    opens org.example.gc03.Model.Tiles to com.google.gson;
    opens org.example.gc03.Model.Boxes to com.google.gson;
    opens org.example.gc03.Model.Boards to com.google.gson;
    opens org.example.gc03.Exceptions to com.google.gson, javafx.fxml;
    exports org.example.gc03.Model;
    opens org.example.gc03.Model to com.google.gson, javafx.fxml;
    exports org.example.gc03.Controller;
    opens org.example.gc03.Controller to com.google.gson, javafx.fxml;
    exports org.example.gc03.Controller.VirtualView to java.rmi;
    exports org.example.gc03.Client.VirtualControllers to java.rmi;
    exports org.example.gc03.Model.Save;
    opens org.example.gc03.Model.Save to com.google.gson, javafx.fxml;
    exports org.example.gc03.Client to com.google.gson, javafx.fxml;
    opens org.example.gc03.Client.ClientCommands to com.google.gson, javafx.fxml;
    exports org.example.gc03.Client.ClientCommands to com.google.gson, javafx.fxml;
    exports org.example.gc03.Client.ClientModelHelpers to com.google.gson, javafx.fxml;

    exports org.example.gc03.Client.Views.GUI.Controllers;
    opens org.example.gc03.Client.Views.GUI.Controllers to javafx.fxml;
    exports org.example.gc03.Client.Views.GUI;
    opens org.example.gc03.Client.Views.GUI to javafx.fxml;
    exports org.example.gc03.Client.ClientModels to com.google.gson, javafx.fxml;
    exports org.example.gc03.Client.Views.TUI.Events to com.google.gson, javafx.fxml;

}